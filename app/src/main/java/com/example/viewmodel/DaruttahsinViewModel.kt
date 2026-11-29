package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DaruttahsinRepository
import com.example.model.ActivityDetails
import com.example.model.ActivityRecord
import com.example.model.AiSettings
import com.example.model.Announcement
import com.example.model.AppDataBundle
import com.example.model.AppTab
import com.example.model.ChatMessage
import com.example.model.FIXED_CLASSES
import com.example.model.HafalanTarget
import com.example.model.PaymentRecord
import com.example.model.PaymentReminder
import com.example.model.Progress
import com.example.model.SessionRecord
import com.example.model.Student
import com.example.model.StudyReminder
import com.example.model.Targets
import com.example.model.UserAccount
import com.example.model.UserSession
import com.example.model.buildStudentContextForOpenRouter
import com.example.model.formatDateIndo
import com.example.model.generateLocalAiInsight
import com.example.model.getActivityDetail
import com.example.model.getActivityLabel
import com.example.model.getAyatCount
import com.example.model.getDayAttendanceStatus
import com.example.model.getMurajaahSurahCountForActivity
import com.example.model.normalizeClassName
import com.example.notifications.StudyReminderScheduler
import com.example.service.BackgroundServiceController
import com.example.service.BackgroundServiceStatus
import com.example.service.PowerMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.math.min

data class ZiyadahRowDraft(
    val surah: String = "",
    val ayatFrom: Int = 1,
    val ayatTo: Int = 1,
    val baris: String = "",
    val predikat: String = "mumtaz",
    val rating: Int? = null,
    val notes: String = ""
)

data class MurajaahRowDraft(
    val surah: String = "",
    val toSurah: String = "",
    val ayatFrom: Int = 1,
    val ayatTo: Int = 1,
    val status: String = "lancar",
    val rating: Int? = null,
    val notes: String = ""
)

fun defaultRatingForPredikat(predikat: String): Int = when (predikat) {
    "mumtaz" -> 5
    "jayyid_jiddan" -> 4
    "jayyid" -> 3
    "maqbul" -> 2
    "perlu_diulang" -> 1
    else -> 4
}

fun defaultRatingForMurajaahStatus(status: String): Int = when (status) {
    "lancar" -> 5
    "tersendat" -> 3
    "perlu_diulang" -> 2
    else -> 4
}

data class ToastBanner(
    val message: String,
    val isError: Boolean = false
)

class DaruttahsinViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = DaruttahsinRepository(application)

    val bundle: StateFlow<AppDataBundle> = repo.bundleFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DaruttahsinRepository.defaultBundle())

    private val _isSyncing = MutableStateFlow(true)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _currentUser = MutableStateFlow<UserSession?>(null)
    val currentUser: StateFlow<UserSession?> = _currentUser.asStateFlow()

    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _selectedStudentId = MutableStateFlow("ahmad")
    val selectedStudentId: StateFlow<String> = _selectedStudentId.asStateFlow()

    private val _classFilter = MutableStateFlow("all")
    val classFilter: StateFlow<String> = _classFilter.asStateFlow()

    private val _authError = MutableStateFlow("")
    val authError: StateFlow<String> = _authError.asStateFlow()

    private val _toast = MutableStateFlow<ToastBanner?>(null)
    val toast: StateFlow<ToastBanner?> = _toast.asStateFlow()

    private val _aiOutput = MutableStateFlow("")
    val aiOutput: StateFlow<String> = _aiOutput.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _aiSelectedStudentId = MutableStateFlow("ahmad")
    val aiSelectedStudentId: StateFlow<String> = _aiSelectedStudentId.asStateFlow()

    private val _aiSelectedPeriod = MutableStateFlow("mingguan")
    val aiSelectedPeriod: StateFlow<String> = _aiSelectedPeriod.asStateFlow()

    private val _dailyReportPreview = MutableStateFlow("")
    val dailyReportPreview: StateFlow<String> = _dailyReportPreview.asStateFlow()

    val bgServiceStatus: StateFlow<BackgroundServiceStatus> = BackgroundServiceController.statusFlow

    init {
        viewModelScope.launch {
            _isSyncing.value = true
            repo.initializeAndSync()
            _isSyncing.value = false
            val curBundle = repo.getCurrentBundle()
            val savedUsername = repo.getRememberedUsername()
            if (!savedUsername.isNullOrBlank()) {
                val acc = curBundle.users[savedUsername]
                if (acc != null) {
                    val stuId = acc.studentId.ifBlank { curBundle.students.keys.firstOrNull().orEmpty() }
                    _currentUser.value = UserSession(
                        username = savedUsername,
                        role = acc.role,
                        studentId = stuId,
                        name = acc.name.ifBlank { savedUsername }
                    )
                    if (stuId.isNotBlank()) _selectedStudentId.value = stuId
                } else {
                    repo.setRememberedUsername(null)
                }
            }
            val firstId = curBundle.students.keys.firstOrNull().orEmpty()
            if (firstId.isNotBlank() && !curBundle.students.containsKey(_selectedStudentId.value)) {
                _selectedStudentId.value = firstId
            }
            if (firstId.isNotBlank() && !curBundle.students.containsKey(_aiSelectedStudentId.value)) {
                _aiSelectedStudentId.value = firstId
            }
            StudyReminderScheduler.scheduleReminders(getApplication(), curBundle.studyReminders)
            BackgroundServiceController.startIfEnabled(getApplication())
        }
    }

    fun showToast(message: String, isError: Boolean = false) {
        _toast.value = ToastBanner(message, isError)
    }

    fun clearToast() {
        _toast.value = null
    }

    fun selectTab(tab: AppTab) {
        val user = _currentUser.value ?: return
        _currentTab.value = if (tab.adminOnly && user.role != "admin") AppTab.DASHBOARD else tab
    }

    fun selectStudent(studentId: String) {
        _selectedStudentId.value = studentId
    }

    fun setClassFilter(filter: String) {
        _classFilter.value = filter
    }

    fun clearAuthError() {
        _authError.value = ""
    }

    fun login(usernameRaw: String, passwordRaw: String, remember: Boolean) {
        val uname = usernameRaw.trim()
        val pass = passwordRaw.trim()
        val cur = bundle.value
        val user = cur.users[uname]
        if (user != null && user.password == pass) {
            val defaultStuId = user.studentId.ifBlank { cur.students.keys.firstOrNull().orEmpty() }
            _currentUser.value = UserSession(
                username = uname,
                role = user.role,
                studentId = defaultStuId,
                name = user.name.ifBlank { uname }
            )
            if (user.role == "murid" && defaultStuId.isNotBlank()) {
                _selectedStudentId.value = defaultStuId
            }
            repo.setRememberedUsername(if (remember) uname else null)
            _currentTab.value = AppTab.DASHBOARD
            _authError.value = ""
        } else {
            _authError.value = "Username atau password salah."
        }
    }

    fun registerWali(
        isNewStudent: Boolean,
        newStudentName: String,
        newStudentClass: String,
        existingStudentId: String,
        parentWa: String,
        usernameRaw: String,
        passwordRaw: String
    ) {
        val username = usernameRaw.trim().lowercase().replace(Regex("[^a-z0-9_]"), "")
        val password = passwordRaw.trim()
        val cur = bundle.value
        if (username.length < 3) {
            _authError.value = "Username minimal 3 karakter (huruf/angka)."
            return
        }
        if (cur.users.containsKey(username)) {
            _authError.value = "Username sudah digunakan, silakan pilih username lain."
            return
        }
        if (password.length < 4) {
            _authError.value = "Password minimal 4 karakter."
            return
        }

        val targetStuId: String
        var newStu: Student? = null
        if (isNewStudent) {
            val trimmedName = newStudentName.trim()
            if (trimmedName.isBlank()) {
                _authError.value = "Nama lengkap santri wajib diisi."
                return
            }
            val safeId = trimmedName.lowercase().replace(Regex("[^a-z0-9]"), "_") + "_" +
                UUID.randomUUID().toString().take(4)
            targetStuId = safeId
            newStu = Student(
                id = safeId,
                name = trimmedName,
                studentClass = normalizeClassName(newStudentClass),
                parentWa = parentWa.trim(),
                dailyTarget = 5,
                murajaahTarget = 1,
                joinDate = LocalDate.now().toString()
            )
        } else {
            if (existingStudentId.isBlank() || !cur.students.containsKey(existingStudentId)) {
                _authError.value = "Pilih santri terlebih dahulu."
                return
            }
            targetStuId = existingStudentId
        }

        viewModelScope.launch {
            val stuName = newStu?.name ?: cur.students[targetStuId]?.name ?: username
            val waliName = "Wali $stuName"
            repo.updateBundle(pushData = true, pushUsers = true) { b ->
                val nextStudents = b.students.toMutableMap()
                if (newStu != null) {
                    nextStudents[targetStuId] = newStu
                } else if (parentWa.isNotBlank()) {
                    nextStudents[targetStuId]?.let { existing ->
                        nextStudents[targetStuId] = existing.copy(parentWa = parentWa.trim())
                    }
                }
                val nextUsers = b.users.toMutableMap()
                nextUsers[username] = UserAccount(
                    username = username,
                    password = password,
                    role = "murid",
                    studentId = targetStuId,
                    name = waliName
                )
                b.copy(students = nextStudents, users = nextUsers)
            }
            repo.setRememberedUsername(username)
            _currentUser.value = UserSession(username, "murid", targetStuId, waliName)
            _selectedStudentId.value = targetStuId
            _currentTab.value = AppTab.DASHBOARD
            _authError.value = ""
            showToast("Selamat datang! Akun untuk $stuName berhasil dibuat.")
        }
    }

    fun logout() {
        _currentUser.value = null
        repo.setRememberedUsername(null)
        _currentTab.value = AppTab.DASHBOARD
    }

    fun saveStudent(
        existingId: String?,
        name: String,
        studentClass: String,
        scheduleTime: String,
        targetUnit: String,
        dailyTarget: Int,
        murajaahTarget: Int,
        parentWa: String,
        hafalanTarget: HafalanTarget?
    ) {
        if (name.isBlank()) {
            showToast("Nama santri wajib diisi.", isError = true)
            return
        }
        viewModelScope.launch {
            val id = existingId ?: (name.trim().lowercase().replace(Regex("[^a-z0-9]"), "_") + "_" + UUID.randomUUID().toString().take(4))
            repo.updateBundle(pushData = true) { b ->
                val prev = b.students[id]
                val next = (prev ?: Student(id = id, joinDate = LocalDate.now().toString())).copy(
                    id = id,
                    name = name.trim(),
                    studentClass = normalizeClassName(studentClass),
                    scheduleTime = scheduleTime,
                    targetUnit = targetUnit,
                    dailyTarget = dailyTarget.coerceAtLeast(0),
                    murajaahTarget = murajaahTarget.coerceAtLeast(0),
                    parentWa = parentWa.trim(),
                    hafalanTarget = hafalanTarget?.takeIf { it.fromSurah.isNotBlank() && it.toSurah.isNotBlank() },
                    targets = (prev?.targets ?: Targets()).copy(
                        ziyadah = "$dailyTarget $targetUnit/pertemuan",
                        murajaah = "$murajaahTarget surah/pertemuan"
                    )
                )
                b.copy(students = b.students + (id to next))
            }
            showToast(if (existingId == null) "Santri baru ditambahkan." else "Data santri diperbarui.")
        }
    }

    fun deleteStudent(studentId: String) {
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                val nextStudents = b.students.toMutableMap().apply { remove(studentId) }
                val nextSessions = b.sessions.filterNot { it.studentId == studentId }
                b.copy(students = nextStudents, sessions = nextSessions)
            }
            if (_selectedStudentId.value == studentId) {
                _selectedStudentId.value = bundle.value.students.keys.firstOrNull().orEmpty()
            }
            showToast("Santri berhasil dihapus.")
        }
    }

    fun saveBulkTargets(updates: Map<String, Triple<String, String, Pair<Int, Int>>>) {
        // updates: studentId -> Triple(scheduleTime, targetUnit, dailyTarget to murajaahTarget)
        viewModelScope.launch {
            var singleSavedMsg: String? = null
            repo.updateBundle(pushData = true) { b ->
                val next = b.students.toMutableMap()
                updates.forEach { (id, info) ->
                    val s = next[id] ?: return@forEach
                    val (sched, unit, counts) = info
                    val cleanUnit = if (unit == "baris") "baris" else "ayat"
                    next[id] = s.copy(
                        scheduleTime = sched,
                        targetUnit = cleanUnit,
                        dailyTarget = counts.first.coerceAtLeast(0),
                        murajaahTarget = counts.second.coerceAtLeast(0),
                        targets = s.targets.copy(
                            ziyadah = "${counts.first} $cleanUnit/pertemuan",
                            murajaah = "${counts.second} surah/pertemuan"
                        )
                    )
                    if (updates.size == 1) {
                        val unitCap = if (cleanUnit == "baris") "Baris" else "Ayat"
                        singleSavedMsg = "Target ${s.name} tersimpan (${counts.first} $unitCap/pertemuan)."
                    }
                }
                b.copy(students = next)
            }
            showToast(singleSavedMsg ?: "Semua target hafalan & murajaah siswa berhasil disimpan!")
        }
    }

    fun submitLearningActivities(
        batchMode: Boolean,
        singleStudentId: String,
        batchTargetGroup: String, // "all" or "class:<cls>"
        dateStr: String,
        ziyadahRows: List<ZiyadahRowDraft>,
        audioUrl: String,
        murajaahRows: List<MurajaahRowDraft>,
        tilawahSurah: String,
        tilawahAyatFrom: Int,
        tilawahAyatTo: Int,
        tilawahJuz: String,
        tilawahHalaman: String,
        tilawahRating: Int?,
        tilawahNotes: String,
        tahsinSubType: String,
        iqraLevel: String,
        iqraPages: String,
        talaqqiSurah: String,
        talaqqiAyatFrom: Int,
        talaqqiAyatTo: Int,
        tahsinRating: Int?,
        tahsinNotes: String,
        materiSubType: String,
        materiTitle: String,
        materiRating: Int?,
        materiNotes: String
    ) {
        if (ziyadahRows.any { it.surah.isBlank() && (it.baris.isNotBlank() || it.notes.isNotBlank()) }) {
            showToast("Pilih Surah Ziyadah terlebih dahulu agar Ziyadah tercatat.", isError = true)
            return
        }

        val activities = mutableListOf<ActivityRecord>()

        ziyadahRows.forEachIndexed { idx, row ->
            if (row.surah.isNotBlank()) {
                val effectiveRating = row.rating ?: defaultRatingForPredikat(row.predikat)
                val range = "${minOf(row.ayatFrom, row.ayatTo)}-${maxOf(row.ayatFrom, row.ayatTo)}"
                activities.add(
                    ActivityRecord(
                        type = "ziyadah",
                        rating = effectiveRating,
                        notes = row.notes.trim(),
                        details = ActivityDetails(
                            surah = row.surah,
                            ayat = range,
                            baris = row.baris.toIntOrNull() ?: 0,
                            predikat = row.predikat,
                            audioUrl = if (idx == 0 && !batchMode) audioUrl else ""
                        )
                    )
                )
            }
        }

        murajaahRows.forEach { row ->
            if (row.surah.isNotBlank()) {
                val effectiveRating = row.rating ?: defaultRatingForMurajaahStatus(row.status)
                val cleanToSurah = row.toSurah.trim().takeIf { it.isNotBlank() && it != row.surah }.orEmpty()
                val range = if (cleanToSurah.isNotBlank()) {
                    ""
                } else {
                    "${minOf(row.ayatFrom, row.ayatTo)}-${maxOf(row.ayatFrom, row.ayatTo)}"
                }
                activities.add(
                    ActivityRecord(
                        type = "murajaah",
                        rating = effectiveRating,
                        notes = row.notes.trim(),
                        details = ActivityDetails(
                            surah = row.surah,
                            toSurah = cleanToSurah,
                            ayat = range,
                            status = row.status
                        )
                    )
                )
            }
        }

        if (tilawahRating != null && (tilawahSurah.isNotBlank() || tilawahHalaman.isNotBlank() || tilawahJuz.isNotBlank())) {
            val range = if (tilawahSurah.isNotBlank()) "${minOf(tilawahAyatFrom, tilawahAyatTo)}-${maxOf(tilawahAyatFrom, tilawahAyatTo)}" else ""
            activities.add(
                ActivityRecord(
                    type = "tilawah",
                    rating = tilawahRating,
                    notes = tilawahNotes.trim(),
                    details = ActivityDetails(
                        surah = tilawahSurah,
                        ayat = range,
                        juz = tilawahJuz,
                        halaman = tilawahHalaman.trim()
                    )
                )
            )
        }

        if (tahsinRating != null) {
            if (tahsinSubType == "iqra" && (iqraLevel.isNotBlank() || iqraPages.isNotBlank())) {
                activities.add(
                    ActivityRecord(
                        type = "tahsin",
                        subType = "iqra",
                        rating = tahsinRating,
                        notes = tahsinNotes.trim(),
                        details = ActivityDetails(iqraLevel = iqraLevel.trim(), pages = iqraPages.trim())
                    )
                )
            } else if (tahsinSubType == "talaqqi" && talaqqiSurah.isNotBlank()) {
                val range = "${minOf(talaqqiAyatFrom, talaqqiAyatTo)}-${maxOf(talaqqiAyatFrom, talaqqiAyatTo)}"
                activities.add(
                    ActivityRecord(
                        type = "tahsin",
                        subType = "talaqqi",
                        rating = tahsinRating,
                        notes = tahsinNotes.trim(),
                        details = ActivityDetails(surah = talaqqiSurah, ayat = range)
                    )
                )
            }
        }

        if (materiRating != null && materiTitle.isNotBlank()) {
            activities.add(
                ActivityRecord(
                    type = "materi",
                    subType = materiSubType,
                    rating = materiRating,
                    notes = materiNotes.trim(),
                    details = ActivityDetails(title = materiTitle.trim())
                )
            )
        }

        if (activities.isEmpty()) {
            showToast("Isi minimal satu bagian kegiatan beserta penilaiannya.", isError = true)
            return
        }

        val curStudents = bundle.value.students
        val targetIds = if (!batchMode) {
            if (singleStudentId.isBlank() || !curStudents.containsKey(singleStudentId)) {
                showToast("Pilih santri terlebih dahulu.", isError = true)
                return
            }
            listOf(singleStudentId)
        } else {
            when {
                batchTargetGroup == "all" -> curStudents.keys.toList()
                batchTargetGroup.startsWith("class:") -> {
                    val cls = batchTargetGroup.removePrefix("class:")
                    curStudents.values.filter { it.studentClass == cls }.map { it.id }
                }
                else -> curStudents.keys.toList()
            }
        }

        if (targetIds.isEmpty()) {
            showToast("Tidak ada santri target pada kelas tersebut.", isError = true)
            return
        }

        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                val nextSessions = b.sessions.toMutableList()
                val nextStudents = b.students.toMutableMap()

                targetIds.forEach { sid ->
                    val existingIdx = nextSessions.indexOfFirst { it.studentId == sid && it.date == dateStr }
                    if (existingIdx >= 0) {
                        val existing = nextSessions[existingIdx]
                        nextSessions[existingIdx] = existing.copy(
                            attendanceStatus = existing.attendanceStatus.ifBlank { "hadir" },
                            activities = existing.activities + activities
                        )
                    } else {
                        nextSessions.add(
                            SessionRecord(
                                id = UUID.randomUUID().toString().take(12),
                                studentId = sid,
                                date = dateStr,
                                attendanceStatus = "hadir",
                                activities = activities
                            )
                        )
                    }

                    val stu = nextStudents[sid] ?: return@forEach
                    val addedZiyadahAyat = activities.filter { it.type == "ziyadah" }.sumOf { getAyatCount(it.details.ayat) }
                    val latestZ = activities.lastOrNull { it.type == "ziyadah" }
                    val latestT = activities.lastOrNull { it.type == "tahsin" }
                    val latestHafalan = when {
                        latestZ != null -> "${latestZ.details.surah} ${latestZ.details.ayat}"
                        latestT != null -> getActivityDetail(latestT)
                        else -> stu.currentHafalan
                    }
                    val latestRating = activities.lastOrNull()?.rating ?: stu.latestRating

                    val p = stu.progress
                    val newP = Progress(
                        tahsin = if (activities.any { it.type == "tahsin" }) min(100, p.tahsin + 5) else p.tahsin,
                        murajaah = if (activities.any { it.type == "murajaah" }) min(100, p.murajaah + 5) else p.murajaah,
                        ziyadah = if (activities.any { it.type == "ziyadah" }) min(100, p.ziyadah + 5) else p.ziyadah,
                        tilawah = if (activities.any { it.type == "tilawah" }) min(100, p.tilawah + 5) else p.tilawah,
                        materi = if (activities.any { it.type == "materi" }) min(100, p.materi + 5) else p.materi
                    )
                    val stuSessions = nextSessions.filter { it.studentId == sid }
                    val hadirCount = stuSessions.count { it.attendanceStatus == "hadir" || it.activities.isNotEmpty() }
                    val attCount = stuSessions.count { it.attendanceStatus.isNotBlank() || it.activities.isNotEmpty() }.coerceAtLeast(hadirCount)

                    nextStudents[sid] = stu.copy(
                        totalZiyadah = stu.totalZiyadah + addedZiyadahAyat,
                        currentHafalan = latestHafalan,
                        latestRating = latestRating,
                        progress = newP,
                        attendance = "$hadirCount/$attCount"
                    )
                }

                b.copy(students = nextStudents, sessions = nextSessions)
            }
            _selectedStudentId.value = targetIds.first()
            buildDailyReportPreview(targetIds.first(), dateStr)
            val savedLabels = activities.map { getActivityLabel(it.type) }.distinct().joinToString(", ")
            val totalMurSurah = activities.filter { it.type == "murajaah" }.sumOf { getMurajaahSurahCountForActivity(it) }
            val murNote = if (totalMurSurah > 1) " ($totalMurSurah surah murajaah)" else ""
            showToast(
                if (batchMode) "Tersimpan ($savedLabels)$murNote & Hadir untuk ${targetIds.size} santri!"
                else "Tersimpan ($savedLabels)$murNote & presensi Hadir berhasil disimpan!"
            )
        }
    }

    fun buildDailyReportPreview(studentId: String, dateStr: String = LocalDate.now().toString()) {
        val b = bundle.value
        val s = b.students[studentId] ?: return
        val ses = b.sessions.find { it.studentId == studentId && it.date == dateStr }
        if (ses == null || ses.activities.isEmpty()) {
            _dailyReportPreview.value = "Belum ada aktivitas tercatat untuk ${s.name} pada ${formatDateIndo(dateStr)}."
            return
        }
        val lines = ses.activities.map { a ->
            "• ${getActivityLabel(a.type)}: ${getActivityDetail(a)} (Nilai ${a.rating}/5)" +
                if (a.notes.isNotBlank()) "\n  Catatan: ${a.notes}" else ""
        }
        _dailyReportPreview.value = "Assalamu'alaikum Wali ${s.name},\nLaporan Mengaji (${formatDateIndo(dateStr)}):\n" +
            lines.joinToString("\n") + "\n\nHafalan saat ini: ${s.currentHafalan}"
    }

    fun savePresensi(dateStr: String, entries: Map<String, Triple<String, String, String>>) {
        // entries: studentId -> Triple(status, checkIn, checkOut)
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                val nextSessions = b.sessions.toMutableList()
                val nextStudents = b.students.toMutableMap()
                entries.forEach { (sid, dataTriple) ->
                    val (status, ci, co) = dataTriple
                    val idx = nextSessions.indexOfFirst { it.studentId == sid && it.date == dateStr }
                    if (idx >= 0) {
                        nextSessions[idx] = nextSessions[idx].copy(
                            attendanceStatus = status,
                            checkIn = ci,
                            checkOut = co
                        )
                    } else if (status.isNotBlank() || ci.isNotBlank() || co.isNotBlank()) {
                        nextSessions.add(
                            SessionRecord(
                                id = UUID.randomUUID().toString().take(12),
                                studentId = sid,
                                date = dateStr,
                                attendanceStatus = status,
                                checkIn = ci,
                                checkOut = co
                            )
                        )
                    }
                    nextStudents[sid]?.let { stu ->
                        val allSes = nextSessions.filter { it.studentId == sid }
                        val hadir = allSes.count { getDayAttendanceStatus(stu, allSes, it.date).status == "hadir" }
                        val total = allSes.count { it.attendanceStatus.isNotBlank() || it.activities.isNotEmpty() }.coerceAtLeast(hadir)
                        nextStudents[sid] = stu.copy(attendance = "$hadir/$total")
                    }
                }
                b.copy(students = nextStudents, sessions = nextSessions)
            }
            showToast("Presensi tersimpan!")
        }
    }

    fun saveAiSettings(apiKey: String, model: String) {
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                b.copy(aiSettings = AiSettings(apiKey = apiKey.trim(), model = model))
            }
            showToast("Konfigurasi AI tersimpan!")
            runAiRequest(_aiSelectedStudentId.value, _aiSelectedPeriod.value, "rekap")
        }
    }

    fun runAiRequest(studentId: String, period: String, mode: String, customPrompt: String = "") {
        _aiSelectedStudentId.value = studentId
        _aiSelectedPeriod.value = period
        val b = bundle.value
        val s = b.students[studentId] ?: return
        val apiKey = b.aiSettings.apiKey.trim()
        if (apiKey.isBlank()) {
            _aiOutput.value = generateLocalAiInsight(s, b.sessions, period, if (mode == "custom") "rekap" else mode)
            return
        }
        viewModelScope.launch {
            _aiLoading.value = true
            val contextText = buildStudentContextForOpenRouter(s, b.sessions, period)
            val instruction = when (mode) {
                "saran_ustadz" -> "Berikan analisis mendalam dan 3 saran bimbingan praktis untuk Ustadz terkait santri ini dalam bahasa Indonesia."
                "wa" -> "Susun pesan laporan WhatsApp yang santun, hangat, dan informatif untuk orang tua santri dalam bahasa Indonesia."
                "custom" -> customPrompt.ifBlank { "Berikan ringkasan evaluasi santri ini." }
                else -> "Buat rekap evaluasi pencapaian belajar santri yang jelas, terstruktur, dan memotivasi."
            }
            val result = repo.remoteSync.callOpenRouterAi(
                apiKey = apiKey,
                model = b.aiSettings.model,
                systemPrompt = "Anda adalah Asisten Pendidikan Tahfizh Al-Qur'an Daruttahsin yang santun, teliti, dan komunikatif.",
                userPrompt = "$instruction\n\nData Santri:\n$contextText"
            )
            _aiLoading.value = false
            _aiOutput.value = if (result.isSuccess) {
                result.getOrThrow()
            } else {
                val err = result.exceptionOrNull()?.message ?: "Gagal terhubung"
                showToast("OpenRouter gagal ($err), beralih ke analisis lokal.", isError = true)
                generateLocalAiInsight(s, b.sessions, period, if (mode == "custom") "rekap" else mode)
            }
        }
    }

    fun addAnnouncement(message: String, imageDataUrl: String) {
        if (message.isBlank()) {
            showToast("Keterangan kegiatan wajib diisi.", isError = true)
            return
        }
        val author = _currentUser.value?.name ?: "Ustadz"
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                val item = Announcement(
                    id = UUID.randomUUID().toString().take(12),
                    date = LocalDate.now().toString(),
                    author = author,
                    message = message.trim(),
                    imageUrl = imageDataUrl
                )
                b.copy(announcements = listOf(item) + b.announcements)
            }
            showToast("Pengumuman berhasil dikirim ke wali murid!")
        }
    }

    fun deleteAnnouncement(id: String) {
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                b.copy(announcements = b.announcements.filterNot { it.id == id })
            }
            showToast("Pengumuman dihapus.")
        }
    }

    fun sendChatMessage(category: String, message: String) {
        val text = message.trim()
        if (text.isBlank()) return
        val user = _currentUser.value ?: return
        val isAdmin = user.role == "admin"
        val stu = if (!isAdmin && user.studentId.isNotBlank()) bundle.value.students[user.studentId] else null
        val now = LocalDateTime.now()
        val timeLabel = now.format(DateTimeFormatter.ofPattern("dd MMM HH:mm"))
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                val msg = ChatMessage(
                    id = UUID.randomUUID().toString().take(12),
                    role = user.role,
                    senderName = if (isAdmin) "Ustadz (Admin)" else user.name.ifBlank { user.username },
                    studentName = stu?.name ?: "",
                    category = category,
                    message = text,
                    date = now.toLocalDate().toString(),
                    timeLabel = timeLabel,
                    timestamp = now.toString()
                )
                b.copy(chats = b.chats + msg)
            }
        }
    }

    fun createPaymentReminder(
        title: String,
        month: String,
        dueDate: String,
        nominal: String,
        target: String,
        message: String
    ) {
        if (title.isBlank() || month.isBlank()) {
            showToast("Judul dan bulan tagihan wajib diisi.", isError = true)
            return
        }
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                val rem = PaymentReminder(
                    id = "rem_${System.currentTimeMillis().toString(36)}",
                    title = title.trim(),
                    month = month,
                    dueDate = dueDate,
                    nominal = nominal.trim(),
                    target = target,
                    message = message.trim(),
                    active = true,
                    createdAt = LocalDateTime.now().toString()
                )
                b.copy(reminders = listOf(rem) + b.reminders)
            }
            showToast("Pengingat dibuat. Wali murid akan melihatnya di dashboard.")
        }
    }

    fun togglePaymentReminder(id: String) {
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                b.copy(reminders = b.reminders.map { if (it.id == id) it.copy(active = !it.active) else it })
            }
        }
    }

    fun deletePaymentReminder(id: String) {
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                b.copy(reminders = b.reminders.filterNot { it.id == id })
            }
            showToast("Pengingat dihapus.")
        }
    }

    fun saveAdminPayments(monthKey: String, updates: Map<String, PaymentRecord>) {
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                val next = b.students.toMutableMap()
                updates.forEach { (sid, record) ->
                    val stu = next[sid] ?: return@forEach
                    val pays = stu.payments.toMutableMap()
                    pays[monthKey] = record
                    next[sid] = stu.copy(payments = pays)
                }
                b.copy(students = next)
            }
            showToast("Data administrasi bulan $monthKey tersimpan!")
        }
    }

    fun uploadMuridPaymentProof(studentId: String, monthKey: String, nominal: String, proofUrl: String) {
        if (nominal.isBlank()) {
            showToast("Nominal transfer wajib diisi.", isError = true)
            return
        }
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                val stu = b.students[studentId] ?: return@updateBundle b
                val existing = stu.payments[monthKey] ?: PaymentRecord()
                val nextProof = proofUrl.ifBlank { existing.proofUrl }
                val updatedRecord = PaymentRecord(
                    status = "menunggu",
                    nominal = nominal.trim(),
                    proofUrl = nextProof,
                    uploadedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                )
                val pays = stu.payments.toMutableMap().apply { put(monthKey, updatedRecord) }
                b.copy(students = b.students + (studentId to stu.copy(payments = pays)))
            }
            showToast("Bukti pembayaran dikirim! Menunggu verifikasi Ustadz.")
        }
    }

    fun saveStudyReminders(reminders: List<StudyReminder>) {
        if (reminders.any { it.time.isBlank() || it.types.isEmpty() || it.daysOfWeekIso.isEmpty() }) {
            showToast("Lengkapi jam, jenis kegiatan, dan hari pada setiap pengingat.", isError = true)
            return
        }
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                b.copy(studyReminders = reminders)
            }
            StudyReminderScheduler.scheduleReminders(getApplication(), reminders)
            showToast("Pengingat mengaji tersimpan!")
        }
    }

    fun updateStudentPhone(studentId: String, phone: String) {
        viewModelScope.launch {
            repo.updateBundle(pushData = true) { b ->
                val stu = b.students[studentId] ?: return@updateBundle b
                b.copy(students = b.students + (studentId to stu.copy(parentWa = phone.trim())))
            }
        }
    }

    fun saveSelfPhoto(dataUrl: String?) {
        val uname = _currentUser.value?.username ?: return
        viewModelScope.launch {
            repo.saveUserPhoto(uname, dataUrl)
            showToast(if (dataUrl == null) "Foto dihapus." else "Foto akun tersimpan.")
        }
    }

    fun changeSelfPassword(oldPass: String, newPass: String, confirmPass: String): String? {
        val uname = _currentUser.value?.username ?: return "Sesi tidak valid."
        val acc = bundle.value.users[uname] ?: return "Akun tidak ditemukan."
        if (oldPass != acc.password) return "Sandi lama salah."
        if (newPass.length < 4) return "Sandi baru minimal 4 karakter."
        if (newPass != confirmPass) return "Konfirmasi sandi tidak cocok."
        viewModelScope.launch {
            repo.updateBundle(pushData = false, pushUsers = true) { b ->
                val nextUsers = b.users.toMutableMap()
                nextUsers[uname] = acc.copy(password = newPass)
                b.copy(users = nextUsers)
            }
            showToast("Sandi berhasil diubah.")
        }
        return null
    }

    fun saveUserAccount(
        editingUsername: String?,
        usernameInput: String,
        name: String,
        role: String,
        studentId: String,
        password: String,
        photoDataUrl: String?
    ): String? {
        val uname = (editingUsername ?: usernameInput.trim().lowercase().replace(Regex("[^a-z0-9_]"), ""))
        if (uname.length < 3) return "Username minimal 3 karakter."
        val cur = bundle.value
        if (editingUsername == null && cur.users.containsKey(uname)) return "Username sudah terdaftar."
        if (password.length < 4) return "Password minimal 4 karakter."
        viewModelScope.launch {
            repo.updateBundle(pushData = false, pushUsers = true) { b ->
                val nextUsers = b.users.toMutableMap()
                nextUsers[uname] = UserAccount(
                    username = uname,
                    password = password,
                    role = role,
                    studentId = if (role == "murid") studentId else "",
                    name = name.ifBlank { uname }
                )
                val nextPhotos = b.userPhotos.toMutableMap()
                if (photoDataUrl.isNullOrBlank()) nextPhotos.remove(uname) else nextPhotos[uname] = photoDataUrl
                b.copy(users = nextUsers, userPhotos = nextPhotos)
            }
            repo.remoteSync.pushUserPhotoToRtdb(uname, photoDataUrl)
            showToast("Akun $uname tersimpan.")
        }
        return null
    }

    fun deleteUserAccount(username: String) {
        if (username == _currentUser.value?.username) {
            showToast("Tidak bisa menghapus akun yang sedang aktif.", isError = true)
            return
        }
        viewModelScope.launch {
            repo.updateBundle(pushData = false, pushUsers = true) { b ->
                val nextUsers = b.users.toMutableMap().apply { remove(username) }
                val nextPhotos = b.userPhotos.toMutableMap().apply { remove(username) }
                b.copy(users = nextUsers, userPhotos = nextPhotos)
            }
            repo.remoteSync.pushUserPhotoToRtdb(username, null)
            showToast("Akun $username dihapus.")
        }
    }

    fun currentMonthKey(): String = YearMonth.now().toString()

    fun toggleBackgroundService(enabled: Boolean) {
        BackgroundServiceController.setServiceEnabled(getApplication(), enabled)
        showToast(
            if (enabled) "Layanan latar belakang diaktifkan."
            else "Layanan latar belakang dimatikan secara manual."
        )
    }

    fun toggleAutoStartOnBoot(enabled: Boolean) {
        BackgroundServiceController.setAutoStartOnBoot(getApplication(), enabled)
        showToast(
            if (enabled) "Auto-start setelah reboot diaktifkan."
            else "Auto-start setelah reboot dimatikan."
        )
    }

    fun setBackgroundPowerMode(mode: PowerMode) {
        BackgroundServiceController.setPowerMode(getApplication(), mode)
        showToast("Mode penghematan daya diubah ke ${mode.label}.")
    }

    fun triggerManualBackgroundSync() {
        viewModelScope.launch {
            val summary = BackgroundServiceController.runDataProcessingCycle(getApplication())
            showToast("Pemrosesan selesai: $summary")
        }
    }

    fun refreshBackgroundServiceStatus() {
        BackgroundServiceController.refreshStatus(getApplication())
    }
}
