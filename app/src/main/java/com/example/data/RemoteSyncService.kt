package com.example.data

import com.example.model.ActivityDetails
import com.example.model.ActivityRecord
import com.example.model.AiSettings
import com.example.model.Announcement
import com.example.model.AppDataBundle
import com.example.model.ChatMessage
import com.example.model.FIXED_CLASSES
import com.example.model.HafalanTarget
import com.example.model.PaymentRecord
import com.example.model.PaymentReminder
import com.example.model.Progress
import com.example.model.SessionRecord
import com.example.model.Student
import com.example.model.StudentBadgeRecord
import com.example.model.StudyReminder
import com.example.model.Targets
import com.example.model.UserAccount
import com.example.model.normalizeClassName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class RemoteSyncService {

    companion object {
        private const val RTDB_BASE = "https://daruttahsin-default-rtdb.asia-southeast1.firebasedatabase.app"
        private const val OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun fetchFromRtdb(): Result<AppDataBundle> = withContext(Dispatchers.IO) {
        runCatching {
            val dataJson = getString("$RTDB_BASE/data.json")
            val usersJson = getString("$RTDB_BASE/users.json")
            val photosJson = getString("$RTDB_BASE/userPhotos.json")

            val dataObj = if (!dataJson.isNullOrBlank() && dataJson != "null") JSONObject(dataJson) else JSONObject()
            val usersObj = if (!usersJson.isNullOrBlank() && usersJson != "null") JSONObject(usersJson) else JSONObject()
            val photosObj = if (!photosJson.isNullOrBlank() && photosJson != "null") JSONObject(photosJson) else JSONObject()

            val students = parseStudents(dataObj.optJSONObject("students"))
            val sessions = parseSessions(dataObj.opt("sessions"))
            val announcements = parseAnnouncements(dataObj.opt("announcements"))
            val reminders = parsePaymentReminders(dataObj.opt("reminders"))
            val studyReminders = parseStudyReminders(dataObj.opt("studyReminders"))
            val chats = parseChats(dataObj.opt("chats"))
            val aiObj = dataObj.optJSONObject("aiSettings")
            val aiSettings = AiSettings(
                apiKey = aiObj?.optString("apiKey", "") ?: "",
                model = aiObj?.optString("model", "google/gemini-2.0-flash-exp:free")?.ifBlank { "google/gemini-2.0-flash-exp:free" }
                    ?: "google/gemini-2.0-flash-exp:free"
            )
            val users = parseUsers(usersObj)
            val userPhotos = mutableMapOf<String, String>()
            photosObj.keys().forEach { k ->
                val v = photosObj.optString(k, "")
                if (v.isNotBlank() && v != "null") userPhotos[k] = v
            }

            if (students.isEmpty() && users.isEmpty()) {
                error("Remote RTDB is empty")
            }

            AppDataBundle(
                students = students,
                sessions = sessions,
                announcements = announcements,
                reminders = reminders,
                studyReminders = studyReminders,
                chats = chats,
                aiSettings = aiSettings,
                users = users,
                userPhotos = userPhotos
            )
        }
    }

    suspend fun pushDataToRtdb(bundle: AppDataBundle): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("students", serializeStudents(bundle.students))
                put("sessions", serializeSessions(bundle.sessions))
                put("classes", JSONArray(FIXED_CLASSES))
                put("announcements", serializeAnnouncements(bundle.announcements))
                put("reminders", serializePaymentReminders(bundle.reminders))
                put("studyReminders", serializeStudyReminders(bundle.studyReminders))
                put("chats", serializeChats(bundle.chats))
                put("aiSettings", JSONObject().apply {
                    put("apiKey", bundle.aiSettings.apiKey)
                    put("model", bundle.aiSettings.model)
                })
            }
            putString("$RTDB_BASE/data.json", payload.toString())
        }
    }

    suspend fun pushUsersToRtdb(users: Map<String, UserAccount>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val obj = JSONObject()
            users.forEach { (uname, acc) ->
                obj.put(uname, JSONObject().apply {
                    put("password", acc.password)
                    put("role", acc.role)
                    if (acc.studentId.isNotBlank()) put("studentId", acc.studentId)
                    put("name", acc.name)
                })
            }
            putString("$RTDB_BASE/users.json", obj.toString())
        }
    }

    suspend fun pushUserPhotoToRtdb(username: String, dataUrl: String?): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "$RTDB_BASE/userPhotos/$username.json"
            if (dataUrl.isNullOrBlank()) {
                val req = Request.Builder().url(url).delete().build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                }
            } else {
                putString(url, JSONObject.quote(dataUrl))
            }
        }
    }

    suspend fun callOpenRouterAi(
        apiKey: String,
        model: String,
        systemPrompt: String,
        userPrompt: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bodyJson = JSONObject().apply {
                put("model", model.ifBlank { "google/gemini-2.0-flash-exp:free" })
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemPrompt)
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", userPrompt)
                    })
                })
                put("temperature", 0.65)
            }
            val request = Request.Builder()
                .url(OPENROUTER_URL)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .addHeader("HTTP-Referer", "https://daruttahsin.app")
                .addHeader("X-Title", "Daruttahsin Tahfizh")
                .post(bodyJson.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(request).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val errMsg = runCatching {
                        JSONObject(raw).optJSONObject("error")?.optString("message")
                    }.getOrNull()
                    error(errMsg?.ifBlank { "HTTP ${resp.code}" } ?: "HTTP ${resp.code}")
                }
                val parsed = JSONObject(raw)
                val content = parsed.optJSONArray("choices")
                    ?.optJSONObject(0)
                    ?.optJSONObject("message")
                    ?.optString("content", "")
                    .orEmpty()
                content.ifBlank { error("Respons AI kosong.") }
            }
        }
    }

    private fun getString(url: String): String? {
        val req = Request.Builder().url(url).get().build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            return resp.body?.string()
        }
    }

    private fun putString(url: String, jsonBody: String) {
        val req = Request.Builder().url(url).put(jsonBody.toRequestBody(jsonMedia)).build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
        }
    }

    private fun toListObjects(any: Any?): List<JSONObject> {
        val out = mutableListOf<JSONObject>()
        when (any) {
            is JSONArray -> {
                for (i in 0 until any.length()) {
                    val obj = any.optJSONObject(i)
                    if (obj != null) out.add(obj)
                }
            }
            is JSONObject -> {
                val keys = any.keys()
                while (keys.hasNext()) {
                    val obj = any.optJSONObject(keys.next())
                    if (obj != null) out.add(obj)
                }
            }
        }
        return out
    }

    private fun parseStudents(obj: JSONObject?): Map<String, Student> {
        if (obj == null) return emptyMap()
        val map = linkedMapOf<String, Student>()
        obj.keys().forEach { id ->
            val s = obj.optJSONObject(id) ?: return@forEach
            val tgt = s.optJSONObject("targets")
            val prg = s.optJSONObject("progress")
            val htObj = s.optJSONObject("hafalanTarget")
            val payObj = s.optJSONObject("payments")
            val payments = mutableMapOf<String, PaymentRecord>()
            payObj?.keys()?.forEach { mk ->
                val p = payObj.optJSONObject(mk) ?: return@forEach
                payments[mk] = PaymentRecord(
                    status = p.optString("status", "belum"),
                    nominal = p.optString("nominal", ""),
                    proofUrl = p.optString("proofUrl", ""),
                    uploadedAt = p.optString("uploadedAt", "")
                )
            }
            val badges = toListObjects(s.opt("badges")).map {
                StudentBadgeRecord(label = it.optString("label", ""))
            }
            val rawName = s.optString("name", id.replaceFirstChar { it.uppercase() })
            map[id] = Student(
                id = s.optString("id", id).ifBlank { id },
                name = rawName,
                studentClass = normalizeClassName(s.optString("class", "")),
                scheduleTime = s.optString("scheduleTime", "sore").ifBlank { "sore" },
                targetUnit = s.optString("targetUnit", "ayat").ifBlank { "ayat" },
                dailyTarget = s.optInt("dailyTarget", 5),
                murajaahTarget = s.optInt("murajaahTarget", 1),
                targetPeriod = s.optString("targetPeriod", "harian"),
                targets = Targets(
                    tahsin = tgt?.optString("tahsin", "") ?: "",
                    murajaah = tgt?.optString("murajaah", "") ?: "",
                    ziyadah = tgt?.optString("ziyadah", "") ?: "",
                    materi = tgt?.optString("materi", "") ?: ""
                ),
                progress = Progress(
                    tahsin = prg?.optInt("tahsin", 0) ?: 0,
                    murajaah = prg?.optInt("murajaah", 0) ?: 0,
                    ziyadah = prg?.optInt("ziyadah", 0) ?: 0,
                    tilawah = prg?.optInt("tilawah", 0) ?: 0,
                    materi = prg?.optInt("materi", 0) ?: 0
                ),
                currentHafalan = s.optString("currentHafalan", "-").ifBlank { "-" },
                attendance = s.optString("attendance", "0/0").ifBlank { "0/0" },
                latestRating = s.optInt("latestRating", 3),
                totalZiyadah = s.optInt("totalZiyadah", 0),
                badges = badges,
                payments = payments,
                parentWa = s.optString("parentWa", ""),
                hafalanTarget = htObj?.let {
                    HafalanTarget(
                        fromSurah = it.optString("fromSurah", ""),
                        fromAyat = it.optInt("fromAyat", 1),
                        toSurah = it.optString("toSurah", ""),
                        toAyat = it.optInt("toAyat", 1)
                    )
                },
                joinDate = s.optString("joinDate", "")
            )
        }
        return map
    }

    private fun parseSessions(any: Any?): List<SessionRecord> {
        return toListObjects(any).map { o ->
            val acts = toListObjects(o.opt("activities")).map { a ->
                val d = a.optJSONObject("details") ?: JSONObject()
                ActivityRecord(
                    type = a.optString("type", "ziyadah"),
                    subType = a.optString("subType", ""),
                    rating = a.optInt("rating", 3),
                    notes = a.optString("notes", ""),
                    details = ActivityDetails(
                        surah = d.optString("surah", ""),
                        toSurah = d.optString("toSurah", ""),
                        ayat = d.optString("ayat", ""),
                        baris = d.optInt("baris", 0),
                        predikat = d.optString("predikat", ""),
                        audioUrl = d.optString("audioUrl", ""),
                        status = d.optString("status", ""),
                        juz = d.optString("juz", ""),
                        halaman = d.optString("halaman", ""),
                        iqraLevel = d.optString("iqraLevel", ""),
                        pages = d.optString("pages", ""),
                        title = d.optString("title", "")
                    )
                )
            }
            SessionRecord(
                id = o.optString("id", ""),
                studentId = o.optString("studentId", ""),
                date = o.optString("date", ""),
                attendanceStatus = o.optString("attendanceStatus", ""),
                checkIn = o.optString("checkIn", ""),
                checkOut = o.optString("checkOut", ""),
                activities = acts
            )
        }
    }

    private fun parseAnnouncements(any: Any?): List<Announcement> {
        return toListObjects(any).map { o ->
            Announcement(
                id = o.optString("id", ""),
                date = o.optString("date", ""),
                author = o.optString("author", "Ustadz"),
                message = o.optString("message", ""),
                imageUrl = o.optString("imageUrl", "")
            )
        }
    }

    private fun parsePaymentReminders(any: Any?): List<PaymentReminder> {
        return toListObjects(any).map { o ->
            PaymentReminder(
                id = o.optString("id", ""),
                title = o.optString("title", "Pengingat Pembayaran"),
                month = o.optString("month", ""),
                dueDate = o.optString("dueDate", ""),
                nominal = o.optString("nominal", ""),
                message = o.optString("message", ""),
                target = o.optString("target", "all"),
                active = o.optBoolean("active", true),
                createdAt = o.optString("createdAt", "")
            )
        }
    }

    private fun parseStudyReminders(any: Any?): List<StudyReminder> {
        return toListObjects(any).map { o ->
            val typesArr = o.optJSONArray("types")
            val types = mutableListOf<String>()
            if (typesArr != null) {
                for (i in 0 until typesArr.length()) types.add(typesArr.optString(i))
            }
            val daysArr = o.optJSONArray("days")
            val daysIso = mutableListOf<Int>()
            if (daysArr != null) {
                for (i in 0 until daysArr.length()) {
                    val jsDay = daysArr.optInt(i, -1) // JS 0=Sun..6=Sat -> ISO 1=Mon..7=Sun
                    if (jsDay in 0..6) daysIso.add(if (jsDay == 0) 7 else jsDay)
                }
            }
            StudyReminder(
                id = o.optString("id", ""),
                time = o.optString("time", "16:00"),
                enabled = o.optBoolean("enabled", true),
                types = types.ifEmpty { listOf("ziyadah", "tilawah", "murajaah") },
                daysOfWeekIso = daysIso.ifEmpty { listOf(4, 5, 6, 7) },
                msg = o.optString("msg", "")
            )
        }
    }

    private fun parseChats(any: Any?): List<ChatMessage> {
        return toListObjects(any).map { o ->
            ChatMessage(
                id = o.optString("id", ""),
                role = o.optString("role", "murid"),
                senderName = o.optString("senderName", ""),
                studentName = o.optString("studentName", ""),
                category = o.optString("category", ""),
                message = o.optString("message", ""),
                date = o.optString("date", ""),
                timeLabel = o.optString("timeLabel", ""),
                timestamp = o.optString("timestamp", "")
            )
        }
    }

    private fun parseUsers(obj: JSONObject): Map<String, UserAccount> {
        val map = linkedMapOf<String, UserAccount>()
        obj.keys().forEach { uname ->
            val u = obj.optJSONObject(uname) ?: return@forEach
            map[uname] = UserAccount(
                username = uname,
                password = u.optString("password", ""),
                role = u.optString("role", "murid"),
                studentId = u.optString("studentId", ""),
                name = u.optString("name", uname)
            )
        }
        return map
    }

    private fun serializeStudents(students: Map<String, Student>): JSONObject {
        val obj = JSONObject()
        students.forEach { (id, s) ->
            obj.put(id, JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("class", s.studentClass)
                put("scheduleTime", s.scheduleTime)
                put("targetUnit", s.targetUnit)
                put("dailyTarget", s.dailyTarget)
                put("murajaahTarget", s.murajaahTarget)
                put("targetPeriod", s.targetPeriod)
                put("targets", JSONObject().apply {
                    put("tahsin", s.targets.tahsin)
                    put("murajaah", s.targets.murajaah)
                    put("ziyadah", s.targets.ziyadah)
                    put("materi", s.targets.materi)
                })
                put("progress", JSONObject().apply {
                    put("tahsin", s.progress.tahsin)
                    put("murajaah", s.progress.murajaah)
                    put("ziyadah", s.progress.ziyadah)
                    put("tilawah", s.progress.tilawah)
                    put("materi", s.progress.materi)
                })
                put("currentHafalan", s.currentHafalan)
                put("attendance", s.attendance)
                put("latestRating", s.latestRating)
                put("totalZiyadah", s.totalZiyadah)
                put("parentWa", s.parentWa)
                if (s.joinDate.isNotBlank()) put("joinDate", s.joinDate)
                if (s.hafalanTarget != null) {
                    put("hafalanTarget", JSONObject().apply {
                        put("fromSurah", s.hafalanTarget.fromSurah)
                        put("fromAyat", s.hafalanTarget.fromAyat)
                        put("toSurah", s.hafalanTarget.toSurah)
                        put("toAyat", s.hafalanTarget.toAyat)
                    })
                }
                val payObj = JSONObject()
                s.payments.forEach { (mk, p) ->
                    payObj.put(mk, JSONObject().apply {
                        put("status", p.status)
                        put("nominal", p.nominal)
                        if (p.proofUrl.isNotBlank()) put("proofUrl", p.proofUrl)
                        if (p.uploadedAt.isNotBlank()) put("uploadedAt", p.uploadedAt)
                    })
                }
                put("payments", payObj)
                val badgeArr = JSONArray()
                s.badges.forEach { b -> badgeArr.put(JSONObject().apply { put("label", b.label) }) }
                put("badges", badgeArr)
            })
        }
        return obj
    }

    private fun serializeSessions(sessions: List<SessionRecord>): JSONArray {
        return JSONArray().apply {
            sessions.forEach { ses ->
                put(JSONObject().apply {
                    put("id", ses.id)
                    put("studentId", ses.studentId)
                    put("date", ses.date)
                    if (ses.attendanceStatus.isNotBlank()) put("attendanceStatus", ses.attendanceStatus)
                    if (ses.checkIn.isNotBlank()) put("checkIn", ses.checkIn)
                    if (ses.checkOut.isNotBlank()) put("checkOut", ses.checkOut)
                    put("activities", JSONArray().apply {
                        ses.activities.forEach { a ->
                            put(JSONObject().apply {
                                put("type", a.type)
                                if (a.subType.isNotBlank()) put("subType", a.subType)
                                put("rating", a.rating)
                                if (a.notes.isNotBlank()) put("notes", a.notes)
                                put("details", JSONObject().apply {
                                    if (a.details.surah.isNotBlank()) put("surah", a.details.surah)
                                    if (a.details.toSurah.isNotBlank()) put("toSurah", a.details.toSurah)
                                    if (a.details.ayat.isNotBlank()) put("ayat", a.details.ayat)
                                    if (a.details.baris > 0) put("baris", a.details.baris)
                                    if (a.details.predikat.isNotBlank()) put("predikat", a.details.predikat)
                                    if (a.details.audioUrl.isNotBlank()) put("audioUrl", a.details.audioUrl)
                                    if (a.details.status.isNotBlank()) put("status", a.details.status)
                                    if (a.details.juz.isNotBlank()) put("juz", a.details.juz)
                                    if (a.details.halaman.isNotBlank()) put("halaman", a.details.halaman)
                                    if (a.details.iqraLevel.isNotBlank()) put("iqraLevel", a.details.iqraLevel)
                                    if (a.details.pages.isNotBlank()) put("pages", a.details.pages)
                                    if (a.details.title.isNotBlank()) put("title", a.details.title)
                                })
                            })
                        }
                    })
                })
            }
        }
    }

    private fun serializeAnnouncements(list: List<Announcement>): JSONArray = JSONArray().apply {
        list.forEach { a ->
            put(JSONObject().apply {
                put("id", a.id)
                put("date", a.date)
                put("author", a.author)
                put("message", a.message)
                if (a.imageUrl.isNotBlank()) put("imageUrl", a.imageUrl)
            })
        }
    }

    private fun serializePaymentReminders(list: List<PaymentReminder>): JSONArray = JSONArray().apply {
        list.forEach { r ->
            put(JSONObject().apply {
                put("id", r.id)
                put("title", r.title)
                put("month", r.month)
                put("dueDate", r.dueDate)
                put("nominal", r.nominal)
                put("message", r.message)
                put("target", r.target)
                put("active", r.active)
                put("createdAt", r.createdAt)
            })
        }
    }

    private fun serializeStudyReminders(list: List<StudyReminder>): JSONArray = JSONArray().apply {
        list.forEach { r ->
            put(JSONObject().apply {
                put("id", r.id)
                put("time", r.time)
                put("enabled", r.enabled)
                put("msg", r.msg)
                put("types", JSONArray(r.types))
                put("days", JSONArray(r.daysOfWeekIso.map { if (it == 7) 0 else it }))
            })
        }
    }

    private fun serializeChats(list: List<ChatMessage>): JSONArray = JSONArray().apply {
        list.forEach { c ->
            put(JSONObject().apply {
                put("id", c.id)
                put("role", c.role)
                put("senderName", c.senderName)
                put("studentName", c.studentName)
                put("category", c.category)
                put("message", c.message)
                put("date", c.date)
                put("timeLabel", c.timeLabel)
                put("timestamp", c.timestamp)
            })
        }
    }
}
