package com.example.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

val SURAH_DATA: List<SurahInfo> = listOf(
    SurahInfo(1, "Al-Fatihah", 7, "Juz 1"),
    SurahInfo(2, "Al-Baqarah", 286, "Juz 1, 2, 3"),
    SurahInfo(3, "Ali 'Imran", 200, "Juz 3, 4"),
    SurahInfo(4, "An-Nisa'", 176, "Juz 4, 5, 6"),
    SurahInfo(5, "Al-Ma'idah", 120, "Juz 6, 7"),
    SurahInfo(6, "Al-An'am", 165, "Juz 7, 8"),
    SurahInfo(7, "Al-A'raf", 206, "Juz 8, 9"),
    SurahInfo(8, "Al-Anfal", 75, "Juz 9, 10"),
    SurahInfo(9, "At-Taubah", 129, "Juz 10, 11"),
    SurahInfo(10, "Yunus", 109, "Juz 11"),
    SurahInfo(11, "Hud", 123, "Juz 11, 12"),
    SurahInfo(12, "Yusuf", 111, "Juz 12, 13"),
    SurahInfo(13, "Ar-Ra'd", 43, "Juz 13"),
    SurahInfo(14, "Ibrahim", 52, "Juz 13"),
    SurahInfo(15, "Al-Hijr", 99, "Juz 14"),
    SurahInfo(16, "An-Nahl", 128, "Juz 14"),
    SurahInfo(17, "Al-Isra'", 111, "Juz 15"),
    SurahInfo(18, "Al-Kahf", 110, "Juz 15, 16"),
    SurahInfo(19, "Maryam", 98, "Juz 16"),
    SurahInfo(20, "Thaha", 135, "Juz 16"),
    SurahInfo(21, "Al-Anbiya'", 112, "Juz 17"),
    SurahInfo(22, "Al-Hajj", 78, "Juz 17"),
    SurahInfo(23, "Al-Mu'minun", 118, "Juz 18"),
    SurahInfo(24, "An-Nur", 64, "Juz 18"),
    SurahInfo(25, "Al-Furqan", 77, "Juz 18, 19"),
    SurahInfo(26, "Asy-Syu'ara'", 227, "Juz 19"),
    SurahInfo(27, "An-Naml", 93, "Juz 19, 20"),
    SurahInfo(28, "Al-Qasas", 88, "Juz 20"),
    SurahInfo(29, "Al-'Ankabut", 69, "Juz 20, 21"),
    SurahInfo(30, "Ar-Rum", 60, "Juz 21"),
    SurahInfo(31, "Luqman", 34, "Juz 21"),
    SurahInfo(32, "As-Sajdah", 30, "Juz 21"),
    SurahInfo(33, "Al-Ahzab", 73, "Juz 21, 22"),
    SurahInfo(34, "Saba'", 54, "Juz 22"),
    SurahInfo(35, "Fatir", 45, "Juz 22"),
    SurahInfo(36, "Yasin", 83, "Juz 22, 23"),
    SurahInfo(37, "As-Saffat", 182, "Juz 23"),
    SurahInfo(38, "Sad", 88, "Juz 23"),
    SurahInfo(39, "Az-Zumar", 75, "Juz 23, 24"),
    SurahInfo(40, "Ghafir", 85, "Juz 24"),
    SurahInfo(41, "Fussilat", 54, "Juz 24, 25"),
    SurahInfo(42, "Asy-Syura", 53, "Juz 25"),
    SurahInfo(43, "Az-Zukhruf", 89, "Juz 25"),
    SurahInfo(44, "Ad-Dukhan", 59, "Juz 25"),
    SurahInfo(45, "Al-Jasiyah", 37, "Juz 25"),
    SurahInfo(46, "Al-Ahqaf", 35, "Juz 26"),
    SurahInfo(47, "Muhammad", 38, "Juz 26"),
    SurahInfo(48, "Al-Fath", 29, "Juz 26"),
    SurahInfo(49, "Al-Hujurat", 18, "Juz 26"),
    SurahInfo(50, "Qaf", 45, "Juz 26"),
    SurahInfo(51, "Az-Zariyat", 60, "Juz 26, 27"),
    SurahInfo(52, "At-Tur", 49, "Juz 27"),
    SurahInfo(53, "An-Najm", 62, "Juz 27"),
    SurahInfo(54, "Al-Qamar", 55, "Juz 27"),
    SurahInfo(55, "Ar-Rahman", 78, "Juz 27"),
    SurahInfo(56, "Al-Waqi'ah", 96, "Juz 27"),
    SurahInfo(57, "Al-Hadid", 29, "Juz 27"),
    SurahInfo(58, "Al-Mujadilah", 22, "Juz 28"),
    SurahInfo(59, "Al-Hasyr", 24, "Juz 28"),
    SurahInfo(60, "Al-Mumtahanah", 13, "Juz 28"),
    SurahInfo(61, "As-Saff", 14, "Juz 28"),
    SurahInfo(62, "Al-Jumu'ah", 11, "Juz 28"),
    SurahInfo(63, "Al-Munafiqun", 11, "Juz 28"),
    SurahInfo(64, "At-Taghabun", 18, "Juz 28"),
    SurahInfo(65, "At-Talaq", 12, "Juz 28"),
    SurahInfo(66, "At-Tahrim", 12, "Juz 28"),
    SurahInfo(67, "Al-Mulk", 30, "Juz 29"),
    SurahInfo(68, "Al-Qalam", 52, "Juz 29"),
    SurahInfo(69, "Al-Haqqah", 52, "Juz 29"),
    SurahInfo(70, "Al-Ma'arij", 44, "Juz 29"),
    SurahInfo(71, "Nuh", 28, "Juz 29"),
    SurahInfo(72, "Al-Jinn", 28, "Juz 29"),
    SurahInfo(73, "Al-Muzzammil", 20, "Juz 29"),
    SurahInfo(74, "Al-Muddassir", 56, "Juz 29"),
    SurahInfo(75, "Al-Qiyamah", 40, "Juz 29"),
    SurahInfo(76, "Al-Insan", 31, "Juz 29"),
    SurahInfo(77, "Al-Mursalat", 50, "Juz 29"),
    SurahInfo(78, "An-Naba'", 40, "Juz 30"),
    SurahInfo(79, "An-Nazi'at", 46, "Juz 30"),
    SurahInfo(80, "'Abasa", 42, "Juz 30"),
    SurahInfo(81, "At-Takwir", 29, "Juz 30"),
    SurahInfo(82, "Al-Infitar", 19, "Juz 30"),
    SurahInfo(83, "Al-Mutaffifin", 36, "Juz 30"),
    SurahInfo(84, "Al-Insyiqaq", 25, "Juz 30"),
    SurahInfo(85, "Al-Buruj", 22, "Juz 30"),
    SurahInfo(86, "At-Tariq", 17, "Juz 30"),
    SurahInfo(87, "Al-A'la", 19, "Juz 30"),
    SurahInfo(88, "Al-Ghasyiyah", 26, "Juz 30"),
    SurahInfo(89, "Al-Fajr", 30, "Juz 30"),
    SurahInfo(90, "Al-Balad", 20, "Juz 30"),
    SurahInfo(91, "Asy-Syams", 15, "Juz 30"),
    SurahInfo(92, "Al-Lail", 21, "Juz 30"),
    SurahInfo(93, "Ad-Duha", 11, "Juz 30"),
    SurahInfo(94, "Al-Insyirah", 8, "Juz 30"),
    SurahInfo(95, "At-Tin", 8, "Juz 30"),
    SurahInfo(96, "Al-'Alaq", 19, "Juz 30"),
    SurahInfo(97, "Al-Qadr", 5, "Juz 30"),
    SurahInfo(98, "Al-Bayyinah", 8, "Juz 30"),
    SurahInfo(99, "Az-Zalzalah", 8, "Juz 30"),
    SurahInfo(100, "Al-'Adiyat", 11, "Juz 30"),
    SurahInfo(101, "Al-Qari'ah", 11, "Juz 30"),
    SurahInfo(102, "At-Takasur", 8, "Juz 30"),
    SurahInfo(103, "Al-'Asr", 3, "Juz 30"),
    SurahInfo(104, "Al-Humazah", 9, "Juz 30"),
    SurahInfo(105, "Al-Fil", 5, "Juz 30"),
    SurahInfo(106, "Quraisy", 4, "Juz 30"),
    SurahInfo(107, "Al-Ma'un", 7, "Juz 30"),
    SurahInfo(108, "Al-Kausar", 3, "Juz 30"),
    SurahInfo(109, "Al-Kafirun", 6, "Juz 30"),
    SurahInfo(110, "An-Nasr", 3, "Juz 30"),
    SurahInfo(111, "Al-Lahab", 5, "Juz 30"),
    SurahInfo(112, "Al-Ikhlas", 4, "Juz 30"),
    SurahInfo(113, "Al-Falaq", 5, "Juz 30"),
    SurahInfo(114, "An-Nas", 6, "Juz 30")
)

val HAFALAN_SURAH_ORDER: List<SurahInfo> = SURAH_DATA.reversed()
val TILAWAH_SURAH_ORDER: List<SurahInfo> = SURAH_DATA.filter { it.n >= 2 } + SURAH_DATA.first()
val TOTAL_AYAT_QURAN: Int = SURAH_DATA.sumOf { it.a }

fun getSurahByName(name: String): SurahInfo? = SURAH_DATA.find { it.s == name }

fun normalizeClassName(cls: String?): String {
    if (cls.isNullOrBlank()) return FIXED_CLASSES[0]
    if (cls in FIXED_CLASSES) return cls
    return if (cls.lowercase().contains("iqro")) FIXED_CLASSES[0] else FIXED_CLASSES[1]
}

fun getAyatCount(ayatStr: String?): Int {
    if (ayatStr.isNullOrBlank()) return 0
    val parts = ayatStr.split("-").mapNotNull { it.trim().toIntOrNull() }
    if (parts.size == 2 && parts[1] >= parts[0]) {
        return parts[1] - parts[0] + 1
    }
    return if (ayatStr.trim().toIntOrNull() != null) 1 else 0
}

fun getMeetingsPerWeek(student: Student?): Int {
    val sched = student?.scheduleTime ?: "sore"
    return if (sched == "maghrib") 3 else 2
}

fun getPeriodRange(dateStr: String, period: String): Pair<String, String> {
    val d = runCatching { LocalDate.parse(dateStr) }.getOrElse { LocalDate.now() }
    return when (period) {
        "mingguan" -> {
            val monday = d.with(DayOfWeek.MONDAY)
            val sunday = monday.plusDays(6)
            monday.toString() to sunday.toString()
        }
        "bulanan" -> {
            val ym = YearMonth.from(d)
            ym.atDay(1).toString() to ym.atEndOfMonth().toString()
        }
        else -> dateStr to dateStr
    }
}

fun getZiyadahMetricInRange(
    sessions: List<SessionRecord>,
    studentId: String,
    startStr: String,
    endStr: String,
    unit: String = "ayat"
): Int {
    return sessions
        .filter { it.studentId == studentId && it.date in startStr..endStr }
        .sumOf { ses ->
            ses.activities.filter { it.type == "ziyadah" }.sumOf { act ->
                if (unit == "baris" && act.details.baris > 0) {
                    act.details.baris
                } else {
                    getAyatCount(act.details.ayat)
                }
            }
        }
}

fun getMurajaahSurahCountForActivity(act: ActivityRecord): Int {
    if (act.type != "murajaah" || act.details.surah.isBlank()) return 0
    val fromSurah = getSurahByName(act.details.surah)
    val toName = act.details.toSurah.trim()
    if (toName.isNotBlank() && toName != act.details.surah) {
        val toSurah = getSurahByName(toName)
        if (fromSurah != null && toSurah != null) {
            return abs(fromSurah.n - toSurah.n) + 1
        }
    }
    return 1
}

fun getMurajaahSurahCountInRange(
    sessions: List<SessionRecord>,
    studentId: String,
    startStr: String,
    endStr: String
): Int {
    return sessions
        .filter { it.studentId == studentId && it.date in startStr..endStr }
        .sumOf { ses ->
            ses.activities.sumOf { act -> getMurajaahSurahCountForActivity(act) }
        }
}

fun getStudentTargetEvaluation(
    student: Student?,
    sessions: List<SessionRecord>,
    dateStr: String = LocalDate.now().toString()
): StudentTargetEvaluation? {
    if (student == null) return null
    val perMeetingTarget = max(0, student.dailyTarget)
    val unit = if (student.targetUnit == "baris") "baris" else "ayat"
    val murajaahPerMeeting = max(0, student.murajaahTarget)
    val meetingsPerWeek = getMeetingsPerWeek(student)

    val weeklyTarget = perMeetingTarget * meetingsPerWeek
    val monthlyTarget = weeklyTarget * 4

    val (dayStart, dayEnd) = getPeriodRange(dateStr, "harian")
    val (weekStart, weekEnd) = getPeriodRange(dateStr, "mingguan")
    val (monthStart, monthEnd) = getPeriodRange(dateStr, "bulanan")

    val dailyAchieved = getZiyadahMetricInRange(sessions, student.id, dayStart, dayEnd, unit)
    val weeklyAchieved = getZiyadahMetricInRange(sessions, student.id, weekStart, weekEnd, unit)
    val monthlyAchieved = getZiyadahMetricInRange(sessions, student.id, monthStart, monthEnd, unit)

    val murDaily = getMurajaahSurahCountInRange(sessions, student.id, dayStart, dayEnd)
    val murWeekly = getMurajaahSurahCountInRange(sessions, student.id, weekStart, weekEnd)
    val murWeeklyTarget = murajaahPerMeeting * meetingsPerWeek

    fun eval(achieved: Int, target: Int) = MetricEvaluation(
        target = target,
        achieved = achieved,
        percent = if (target > 0) min(100, ((achieved.toFloat() / target) * 100f).roundToInt()) else 0,
        met = target > 0 && achieved >= target
    )

    return StudentTargetEvaluation(
        unit = unit,
        unitLabel = unit,
        meetingsPerWeek = meetingsPerWeek,
        scheduleTime = student.scheduleTime,
        daily = eval(dailyAchieved, perMeetingTarget),
        weekly = eval(weeklyAchieved, weeklyTarget),
        monthly = eval(monthlyAchieved, monthlyTarget),
        murajaah = MurajaahEvaluation(
            target = murajaahPerMeeting,
            achieved = murDaily,
            percent = if (murajaahPerMeeting > 0) min(100, ((murDaily.toFloat() / murajaahPerMeeting) * 100f).roundToInt()) else 0,
            met = murajaahPerMeeting > 0 && murDaily >= murajaahPerMeeting,
            weeklyTarget = murWeeklyTarget,
            weeklyAchieved = murWeekly,
            weeklyMet = murWeeklyTarget > 0 && murWeekly >= murWeeklyTarget
        )
    )
}

fun getSurahProgressForStudent(
    studentId: String,
    sessions: List<SessionRecord>
): List<SurahProgressItem> {
    val maxAyatBySurah = mutableMapOf<String, Int>()
    for (ses in sessions) {
        if (ses.studentId != studentId) continue
        for (act in ses.activities) {
            if (act.type != "ziyadah" || act.details.surah.isBlank()) continue
            val parts = act.details.ayat.split("-").mapNotNull { it.trim().toIntOrNull() }
            val endAyat = when {
                parts.size >= 2 -> parts[1]
                parts.size == 1 -> parts[0]
                else -> 0
            }
            if (endAyat <= 0) continue
            val prev = maxAyatBySurah[act.details.surah] ?: 0
            if (endAyat > prev) maxAyatBySurah[act.details.surah] = endAyat
        }
    }
    return HAFALAN_SURAH_ORDER.map { sur ->
        val maxAyat = min(maxAyatBySurah[sur.s] ?: 0, sur.a)
        val pct = ((maxAyat.toFloat() / sur.a) * 100f).roundToInt()
        val status = when {
            maxAyat >= sur.a -> "selesai"
            maxAyat > 0 -> "proses"
            else -> "belum"
        }
        SurahProgressItem(sur, maxAyat, pct, status)
    }
}

fun getOverallQuranProgress(studentId: String, sessions: List<SessionRecord>): OverallQuranProgress {
    val list = getSurahProgressForStudent(studentId, sessions)
    val totalMemorized = list.sumOf { it.maxAyat }
    val selesaiCount = list.count { it.status == "selesai" }
    val pct = ((totalMemorized.toFloat() / TOTAL_AYAT_QURAN) * 100f).roundToInt()
    return OverallQuranProgress(totalMemorized, selesaiCount, pct, list.size)
}

fun computeSurahRangeTotal(fromSurah: String, fromAyat: Int, toSurah: String, toAyat: Int): Int {
    val from = getSurahByName(fromSurah) ?: return 0
    val to = getSurahByName(toSurah) ?: return 0
    if (from.n == to.n) return max(0, toAyat - fromAyat + 1)
    var total = from.a - fromAyat + 1
    if (from.n > to.n) {
        for (x in SURAH_DATA) if (x.n < from.n && x.n > to.n) total += x.a
    } else {
        for (x in SURAH_DATA) if (x.n > from.n && x.n < to.n) total += x.a
    }
    total += toAyat
    return max(0, total)
}

fun computeSurahRangeAchieved(
    studentId: String,
    sessions: List<SessionRecord>,
    fromSurah: String,
    fromAyat: Int,
    toSurah: String,
    toAyat: Int
): Int {
    val from = getSurahByName(fromSurah) ?: return 0
    val to = getSurahByName(toSurah) ?: return 0
    val lo = min(from.n, to.n)
    val hi = max(from.n, to.n)
    val progress = getSurahProgressForStudent(studentId, sessions)
    var achieved = 0
    for (item in progress) {
        val n = item.surah.n
        if (n < lo || n > hi) continue
        val lowBound = if (n == from.n) fromAyat else 1
        val highBound = if (n == to.n) toAyat else item.surah.a
        val relevantMax = min(item.maxAyat, highBound)
        achieved += max(0, relevantMax - lowBound + 1)
    }
    return achieved
}

fun getHafalanTargetInfo(student: Student?, sessions: List<SessionRecord>): HafalanTargetProgress? {
    val t = student?.hafalanTarget ?: return null
    if (t.fromSurah.isBlank() || t.toSurah.isBlank()) return null
    val total = computeSurahRangeTotal(t.fromSurah, t.fromAyat, t.toSurah, t.toAyat)
    val achieved = min(total, computeSurahRangeAchieved(student.id, sessions, t.fromSurah, t.fromAyat, t.toSurah, t.toAyat))
    val pct = if (total > 0) ((achieved.toFloat() / total) * 100f).roundToInt() else 0
    return HafalanTargetProgress(t, total, achieved, pct)
}

fun getAvgProgress(student: Student?): Int {
    val p = student?.progress ?: return 0
    val vals = listOf(p.tahsin, p.murajaah, p.ziyadah, p.tilawah, p.materi)
    return (vals.sum().toFloat() / vals.size).roundToInt()
}

fun getSessionsForStudent(studentId: String, sessions: List<SessionRecord>): List<SessionRecord> {
    return sessions.filter { it.studentId == studentId }.sortedByDescending { it.date }
}

data class ActivityWithDate(val activity: ActivityRecord, val date: String)

fun getActivitiesForStudent(
    studentId: String,
    sessions: List<SessionRecord>,
    type: String? = null
): List<ActivityWithDate> {
    return getSessionsForStudent(studentId, sessions).flatMap { ses ->
        ses.activities.filter { type == null || it.type == type }.map { ActivityWithDate(it, ses.date) }
    }
}

fun getStudentBadges(student: Student, sessions: List<SessionRecord>): List<ComputedBadge> {
    val badges = mutableListOf<ComputedBadge>()
    val surahProgress = getSurahProgressForStudent(student.id, sessions)
    val juzGroups = mutableMapOf<Int, MutableList<SurahProgressItem>>()
    for (item in surahProgress) {
        val firstJuz = item.surah.j.replace("Juz", "").split(",")[0].trim().toIntOrNull() ?: continue
        juzGroups.getOrPut(firstJuz) { mutableListOf() }.add(item)
    }
    for ((juzNum, items) in juzGroups) {
        if (items.all { it.status == "selesai" }) {
            badges.add(ComputedBadge("🏅", "Hafidz Cilik Juz $juzNum"))
        }
    }
    val tahsinActs = getActivitiesForStudent(student.id, sessions, "tahsin").take(3)
    if (tahsinActs.size == 3 && tahsinActs.all { it.activity.rating >= 4 }) {
        badges.add(ComputedBadge("⭐", "Bintang Tahsin"))
    }
    for (b in student.badges) {
        if (b.label.isNotBlank()) badges.add(ComputedBadge("🎖️", b.label))
    }
    return badges
}

fun getActivityLabel(type: String): String = when (type) {
    "tahsin" -> "Tahsin"
    "murajaah" -> "Murajaah"
    "ziyadah" -> "Ziyadah"
    "tilawah" -> "Tilawah"
    "materi" -> "Materi"
    else -> type
}

fun getActivityDetail(a: ActivityRecord): String {
    val d = a.details
    return when (a.type) {
        "tahsin" -> if (a.subType == "iqra") {
            "Iqra' ${d.iqraLevel.ifBlank { "?" }} hal ${d.pages.ifBlank { "-" }}"
        } else {
            "Talaqqi ${d.surah.ifBlank { "-" }} ayat ${d.ayat.ifBlank { "-" }}"
        }
        "tilawah" -> {
            val parts = listOfNotNull(
                d.surah.takeIf { it.isNotBlank() }?.let { "$it ayat ${d.ayat.ifBlank { "-" }}" },
                d.juz.takeIf { it.isNotBlank() && it != "-" }?.let { "Juz $it" },
                d.halaman.takeIf { it.isNotBlank() && it != "-" }?.let { "hal $it" }
            )
            parts.joinToString(" · ").ifBlank { "-" }
        }
        "murajaah" -> {
            val stLabel = MURAJAAH_STATUS_LABELS[d.status]?.let { " ($it)" } ?: ""
            if (d.toSurah.isNotBlank() && d.toSurah != d.surah) {
                val cnt = getMurajaahSurahCountForActivity(a)
                "${d.surah} – ${d.toSurah} ($cnt surah)$stLabel"
            } else {
                val ayatPart = if (d.ayat.isNotBlank()) " ayat ${d.ayat}" else ""
                "${d.surah.ifBlank { "-" }}$ayatPart$stLabel"
            }
        }
        "ziyadah" -> {
            val pr = PREDIKAT_SHORT[d.predikat]?.let { " — $it" } ?: ""
            val barisInfo = if (d.baris > 0) " (${d.baris} baris)" else ""
            val audio = if (d.audioUrl.isNotBlank()) " 🎙️" else ""
            "${d.surah.ifBlank { "-" }} ayat ${d.ayat.ifBlank { "-" }}$barisInfo$pr$audio"
        }
        "materi" -> {
            val sub = if (a.subType == "fiqih") "Fiqih" else "Tajwid"
            "$sub - ${d.title.ifBlank { "-" }}"
        }
        else -> "-"
    }
}

fun getRatingLabel(r: Int): String = when (r) {
    5 -> "Sangat Baik"
    4 -> "Baik"
    3 -> "Cukup"
    2 -> "Perlu Bimbingan"
    1 -> "Belum Menguasai"
    else -> "-"
}

fun getStudentStartDate(student: Student?, sessions: List<SessionRecord>): String? {
    if (student == null) return null
    if (student.joinDate.isNotBlank()) return student.joinDate
    return sessions.filter { it.studentId == student.id }.mapNotNull { it.date.takeIf { d -> d.isNotBlank() } }.minOrNull()
}

fun getDayAttendanceStatus(
    student: Student?,
    sessions: List<SessionRecord>,
    dateStr: String,
    todayStr: String = LocalDate.now().toString()
): DayAttendanceStatus {
    val ses = sessions.find { it.studentId == student?.id && it.date == dateStr }
    if (ses != null && ses.attendanceStatus.isNotBlank()) {
        return DayAttendanceStatus(ses.attendanceStatus, auto = false)
    }
    if (ses != null && ses.activities.isNotEmpty()) {
        return DayAttendanceStatus("hadir", auto = false)
    }
    val sched = JADWAL_PENGAJIAN[student?.scheduleTime ?: "sore"] ?: JADWAL_PENGAJIAN.getValue("sore")
    val parsed = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return DayAttendanceStatus("-")
    if (parsed.dayOfWeek.value !in sched.daysOfWeekIso) {
        return DayAttendanceStatus("libur", auto = false)
    }
    val start = getStudentStartDate(student, sessions)
    if (start == null || dateStr < start) {
        return DayAttendanceStatus("-", auto = false)
    }
    if (dateStr < todayStr) {
        return DayAttendanceStatus("alpa", auto = true)
    }
    return DayAttendanceStatus(if (dateStr == todayStr) "belum" else "jadwal", auto = false)
}

fun getAttendanceRecapRange(
    student: Student?,
    sessions: List<SessionRecord>,
    from: String,
    to: String,
    todayStr: String = LocalDate.now().toString()
): AttendanceRecap {
    var hadir = 0
    var izin = 0
    var sakit = 0
    var alpa = 0
    val start = getStudentStartDate(student, sessions)
    if (start != null) {
        val aStr = if (from > start) from else start
        val bStr = if (to < todayStr) to else todayStr
        val aDate = runCatching { LocalDate.parse(aStr) }.getOrNull()
        val bDate = runCatching { LocalDate.parse(bStr) }.getOrNull()
        if (aDate != null && bDate != null && !aDate.isAfter(bDate)) {
            var cur: LocalDate = aDate
            while (!cur.isAfter(bDate)) {
                when (getDayAttendanceStatus(student, sessions, cur.toString(), todayStr).status) {
                    "hadir" -> hadir++
                    "izin" -> izin++
                    "sakit" -> sakit++
                    "alpa" -> alpa++
                }
                cur = cur.plusDays(1)
            }
        }
    }
    val total = hadir + izin + sakit + alpa
    val pct = if (total > 0) ((hadir.toFloat() / total) * 100f).roundToInt() else 0
    return AttendanceRecap(hadir, izin, sakit, alpa, total, pct)
}

fun getAttendanceRecapAllTime(student: Student?, sessions: List<SessionRecord>): AttendanceRecap {
    return getAttendanceRecapRange(student, sessions, "0000-01-01", "9999-12-31")
}

private val DAYS_ID = mapOf(
    DayOfWeek.SUNDAY to "Minggu",
    DayOfWeek.MONDAY to "Senin",
    DayOfWeek.TUESDAY to "Selasa",
    DayOfWeek.WEDNESDAY to "Rabu",
    DayOfWeek.THURSDAY to "Kamis",
    DayOfWeek.FRIDAY to "Jumat",
    DayOfWeek.SATURDAY to "Sabtu"
)
private val MONTHS_SHORT_ID = listOf("", "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
private val MONTHS_LONG_ID = listOf("", "Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")

fun formatDateIndo(dateStr: String?): String {
    if (dateStr.isNullOrBlank()) return "-"
    val d = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return dateStr
    return "${DAYS_ID[d.dayOfWeek]}, ${d.dayOfMonth} ${MONTHS_SHORT_ID[d.monthValue]} ${d.year}"
}

fun formatMonthLabelIndo(monthKey: String?): String {
    if (monthKey.isNullOrBlank()) return "-"
    val parts = monthKey.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: return monthKey
    val m = parts.getOrNull(1)?.toIntOrNull() ?: return monthKey
    if (m !in 1..12) return monthKey
    return "${MONTHS_LONG_ID[m]} $y"
}

fun formatPhoneForWhatsApp(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return when {
        digits.startsWith("0") -> "62" + digits.drop(1)
        digits.startsWith("8") -> "62$digits"
        else -> digits
    }
}

fun formatWhatsAppReport(
    student: Student?,
    sessions: List<SessionRecord>,
    period: String
): String {
    if (student == null) return ""
    val today = LocalDate.now()
    val todayStr = today.toString()
    val (from, label) = when (period) {
        "mingguan" -> {
            val monday = today.with(DayOfWeek.MONDAY).toString()
            monday to "Pekan ini (${formatDateIndo(monday)} – ${formatDateIndo(todayStr)})"
        }
        "bulanan" -> {
            val first = today.withDayOfMonth(1).toString()
            first to "Bulan ${MONTHS_LONG_ID[today.monthValue]} ${today.year}"
        }
        else -> todayStr to "Hari ini, ${formatDateIndo(todayStr)}"
    }
    val rc = getAttendanceRecapRange(student, sessions, from, todayStr, todayStr)
    val ses = sessions
        .filter { it.studentId == student.id && it.date in from..todayStr && it.activities.isNotEmpty() }
        .sortedBy { it.date }
    val lines = mutableListOf(
        "*LAPORAN PENCAPAIAN MENGAJI – DARUTTAHSIN*",
        "Assalamu'alaikum Bapak/Ibu, berikut laporan ananda *${student.name}*",
        "📅 $label",
        "",
        "*Kehadiran*",
        "✅ Hadir ${rc.hadir} | 📝 Izin ${rc.izin} | 🤒 Sakit ${rc.sakit} | ❌ Alfa ${rc.alpa}",
        "",
        "*Pencapaian*"
    )
    if (ses.isEmpty()) {
        val statusMsg = if (period == "harian") {
            when (getDayAttendanceStatus(student, sessions, todayStr, todayStr).status) {
                "alpa" -> "❌ Tidak hadir / belum ada input pencapaian."
                "libur" -> "Hari ini bukan jadwal mengaji."
                else -> "Belum ada input pencapaian hari ini."
            }
        } else {
            "Belum ada input pencapaian pada periode ini."
        }
        lines.add(statusMsg)
    } else {
        for (x in ses) {
            lines.add("_${formatDateIndo(x.date)}_")
            for (a in x.activities) {
                lines.add("• ${getActivityLabel(a.type)}: ${getActivityDetail(a)} (Nilai ${a.rating}/5)")
                if (a.notes.isNotBlank()) lines.add("   Catatan: ${a.notes}")
            }
        }
    }
    val ev = getStudentTargetEvaluation(student, sessions, todayStr)
    if (ev != null) {
        val b = when (period) {
            "mingguan" -> ev.weekly
            "bulanan" -> ev.monthly
            else -> ev.daily
        }
        lines.add("")
        lines.add("🎯 Target $period: ${b.achieved}/${b.target} ${ev.unitLabel} ${if (b.met) "(Tercapai ✅)" else "(Proses)"}")
    }
    val q = getOverallQuranProgress(student.id, sessions)
    lines.add("📖 Total hafalan: ${q.totalMemorized} ayat (${q.percent}% dari Al-Qur'an)")
    lines.add("")
    lines.add("Mohon bimbingan ananda mengaji di rumah. Jazakumullahu khairan 🙏")
    lines.add("— Ustadz Daruttahsin")
    return lines.joinToString("\n")
}

fun generateLocalAiInsight(
    student: Student?,
    sessions: List<SessionRecord>,
    period: String,
    mode: String
): String {
    if (student == null) return "Data santri belum tersedia."
    val todayStr = LocalDate.now().toString()
    val (startStr, endStr) = getPeriodRange(todayStr, period)
    val periodSessions = getSessionsForStudent(student.id, sessions).filter { it.date in startStr..endStr }
    val acts = periodSessions.flatMap { it.activities }
    val avgRating = if (acts.isNotEmpty()) {
        ((acts.sumOf { it.rating }.toFloat() / acts.size) * 10f).roundToInt() / 10f
    } else {
        student.latestRating.toFloat()
    }
    val ev = getStudentTargetEvaluation(student, sessions, todayStr)
    val q = getOverallQuranProgress(student.id, sessions)
    val recap = getAttendanceRecapAllTime(student, sessions)
    val periodLabel = when (period) {
        "harian" -> "Hari Ini"
        "bulanan" -> "Bulan Ini"
        else -> "Pekan Ini"
    }
    val zPeriod = when (period) {
        "harian" -> ev?.daily
        "bulanan" -> ev?.monthly
        else -> ev?.weekly
    }

    return when (mode) {
        "saran_ustadz" -> buildString {
            appendLine("📋 SARAN BIMBINGAN USTADZ — ${student.name} ($periodLabel)")
            appendLine("• Kelas: ${student.studentClass}")
            appendLine("• Rata-rata Nilai: $avgRating/5 (${getRatingLabel(avgRating.roundToInt())})")
            if (ev != null && zPeriod != null) {
                appendLine("• Pencapaian Ziyadah: ${zPeriod.achieved}/${zPeriod.target} ${ev.unitLabel} (${zPeriod.percent}%)")
                appendLine("• Murajaah Pekan Ini: ${ev.murajaah.weeklyAchieved}/${ev.murajaah.weeklyTarget} surah")
            }
            appendLine()
            appendLine("Rekomendasi Tindak Lanjut:")
            if (avgRating < 3.5f) {
                appendLine("1. Fokuskan 10 menit awal sesi untuk talaqqi dan perbaikan makhraj/kelancaran sebelum menambah hafalan baru.")
            } else {
                appendLine("1. Kelancaran sudah baik, pertahankan target ${student.dailyTarget} ${student.targetUnit}/pertemuan dan naikkan kualitas tajwid.")
            }
            if (zPeriod != null && !zPeriod.met) {
                appendLine("2. Pecah setoran menjadi porsi kecil di awal pertemuan agar akumulasi target $periodLabel segera terpenuhi.")
            } else {
                appendLine("2. Target $periodLabel telah tercapai. Berikan penguatan murajaah untuk surah sebelumnya.")
            }
            if (recap.alpa > 0) {
                appendLine("3. Tercatat ${recap.alpa} hari tidak hadir (alfa). Konfirmasi kendala kehadiran dengan wali santri.")
            }
        }
        "wa" -> formatWhatsAppReport(student, sessions, period)
        else -> buildString {
            appendLine("✨ RINGKASAN EVALUASI SANTRI — ${student.name}")
            appendLine("Periode: $periodLabel | Kelas: ${student.studentClass}")
            appendLine()
            appendLine("1. Capaian Hafalan & Target:")
            appendLine("   • Hafalan saat ini: ${student.currentHafalan}")
            appendLine("   • Total Ziyadah: ${student.totalZiyadah} ayat (${q.selesaiCount}/${q.totalSurah} surah selesai, ${q.percent}% Al-Qur'an)")
            if (ev != null && zPeriod != null) {
                appendLine("   • Target $periodLabel: ${zPeriod.achieved}/${zPeriod.target} ${ev.unitLabel} — ${if (zPeriod.met) "Tercapai ✅" else "Dalam Proses"}")
            }
            appendLine()
            appendLine("2. Kualitas Bacaan & Kehadiran:")
            appendLine("   • Jumlah aktivitas periode ini: ${acts.size} aktivitas (Rata-rata nilai: $avgRating/5)")
            appendLine("   • Kehadiran: Hadir ${recap.hadir}, Izin ${recap.izin}, Sakit ${recap.sakit}, Alfa ${recap.alpa} (${recap.pct}%)")
            appendLine()
            appendLine("3. Catatan Pembinaan:")
            val latestNote = acts.firstOrNull { it.notes.isNotBlank() }?.notes
            if (!latestNote.isNullOrBlank()) {
                appendLine("   \"$latestNote\"")
            } else {
                appendLine("   Ananda mengikuti pembelajaran dengan tertib. Tetap istiqamah murajaah di rumah.")
            }
        }
    }.trim()
}

fun buildStudentContextForOpenRouter(
    student: Student,
    sessions: List<SessionRecord>,
    period: String
): String {
    val todayStr = LocalDate.now().toString()
    val (startStr, endStr) = getPeriodRange(todayStr, period)
    val filtered = getSessionsForStudent(student.id, sessions).filter { it.date in startStr..endStr }
    val targetSessions = if (filtered.isNotEmpty()) filtered else getSessionsForStudent(student.id, sessions).take(8)
    val att = getAttendanceRecapAllTime(student, sessions)
    val q = getOverallQuranProgress(student.id, sessions)
    val ev = getStudentTargetEvaluation(student, sessions, todayStr)
    val actLines = targetSessions.joinToString("\n") { ses ->
        val list = ses.activities.joinToString("; ") { a ->
            "${getActivityLabel(a.type)}: ${getActivityDetail(a)} (Nilai ${a.rating}/5${if (a.notes.isNotBlank()) ", Catatan: ${a.notes}" else ""})"
        }
        "- ${ses.date} [${ses.attendanceStatus.ifBlank { "hadir" }}]: ${list.ifBlank { "Hadir saja" }}"
    }
    return """
        Nama Santri: ${student.name}
        Kelas: ${student.studentClass}
        Jadwal Pengajian: ${JADWAL_PENGAJIAN[student.scheduleTime]?.label ?: student.scheduleTime}
        Target Hafalan Per Pertemuan: ${student.dailyTarget} ${student.targetUnit} (Pekanan: ${ev?.weekly?.target ?: 0}, Bulanan: ${ev?.monthly?.target ?: 0})
        Target Murajaah Per Pertemuan: ${student.murajaahTarget} surah
        Hafalan Terakhir: ${student.currentHafalan}
        Total Ayat Ziyadah: ${student.totalZiyadah} ayat (${q.selesaiCount} surah selesai, ${q.percent}% Al-Qur'an)
        Target Hari Ini: ${ev?.daily?.achieved ?: 0}/${ev?.daily?.target ?: 0} ${ev?.unitLabel ?: "ayat"}
        Kehadiran: Hadir ${att.hadir}, Izin ${att.izin}, Sakit ${att.sakit}, Alfa ${att.alpa}
        Riwayat Aktivitas ($period):
        ${actLines.ifBlank { "Belum ada catatan sesi pada periode ini." }}
    """.trimIndent()
}
