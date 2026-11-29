package com.example.model

import kotlinx.serialization.Serializable

val FIXED_CLASSES = listOf(
    "Iqro (Perbaikan Bacaan)",
    "Al-Qur'an (Ziyadah & Tahsin)"
)

data class ScheduleInfo(
    val id: String,
    val label: String,
    val shortLabel: String,
    val daysOfWeekIso: List<Int>, // 1=Mon .. 7=Sun (java.time DayOfWeek.value)
    val meetingsPerWeek: Int,
    val defaultTime: String
)

val JADWAL_PENGAJIAN = mapOf(
    "sore" to ScheduleInfo(
        id = "sore",
        label = "Waktu Sore (Senin & Selasa, 16.00 – 17.30)",
        shortLabel = "Sore (16.00–17.30)",
        daysOfWeekIso = listOf(1, 2),
        meetingsPerWeek = 2,
        defaultTime = "16:00"
    ),
    "maghrib" to ScheduleInfo(
        id = "maghrib",
        label = "Waktu Maghrib (Senin, Selasa & Rabu, Ba'da Maghrib – Isya)",
        shortLabel = "Maghrib (Ba'da Maghrib–Isya)",
        daysOfWeekIso = listOf(1, 2, 3),
        meetingsPerWeek = 3,
        defaultTime = "18:15"
    )
)

data class OpenRouterModelOption(val id: String, val label: String)

val OPENROUTER_MODELS = listOf(
    OpenRouterModelOption("google/gemini-2.0-flash-exp:free", "Google Gemini 2.0 Flash (Gratis)"),
    OpenRouterModelOption("meta-llama/llama-3.3-70b-instruct:free", "Meta Llama 3.3 70B (Gratis)"),
    OpenRouterModelOption("qwen/qwen-2.5-72b-instruct:free", "Qwen 2.5 72B (Gratis)"),
    OpenRouterModelOption("deepseek/deepseek-chat:free", "DeepSeek V3 (Gratis)"),
    OpenRouterModelOption("openai/gpt-4o-mini", "OpenAI GPT-4o Mini")
)

val PREDIKAT_LABELS = linkedMapOf(
    "mumtaz" to "Mumtaz (Sempurna)",
    "jayyid_jiddan" to "Jayyid Jiddan (Sangat Baik)",
    "jayyid" to "Jayyid (Baik)",
    "maqbul" to "Maqbul (Cukup)",
    "perlu_diulang" to "Perlu Diulang"
)

val PREDIKAT_SHORT = mapOf(
    "mumtaz" to "Mumtaz",
    "jayyid_jiddan" to "Jayyid Jiddan",
    "jayyid" to "Jayyid",
    "maqbul" to "Maqbul",
    "perlu_diulang" to "Perlu Diulang"
)

val MURAJAAH_STATUS_LABELS = linkedMapOf(
    "lancar" to "Lancar",
    "tersendat" to "Tersendat",
    "perlu_diulang" to "Perlu Diulang Lagi"
)

@Serializable
data class Targets(
    val tahsin: String = "",
    val murajaah: String = "",
    val ziyadah: String = "",
    val materi: String = ""
)

@Serializable
data class Progress(
    val tahsin: Int = 0,
    val murajaah: Int = 0,
    val ziyadah: Int = 0,
    val tilawah: Int = 0,
    val materi: Int = 0
)

@Serializable
data class HafalanTarget(
    val fromSurah: String = "",
    val fromAyat: Int = 1,
    val toSurah: String = "",
    val toAyat: Int = 1
)

@Serializable
data class PaymentRecord(
    val status: String = "belum", // "belum" | "menunggu" | "lunas"
    val nominal: String = "",
    val proofUrl: String = "",
    val uploadedAt: String = ""
)

@Serializable
data class StudentBadgeRecord(
    val label: String = ""
)

@Serializable
data class Student(
    val id: String = "",
    val name: String = "",
    val studentClass: String = FIXED_CLASSES[0],
    val scheduleTime: String = "sore",
    val targetUnit: String = "ayat",
    val dailyTarget: Int = 5,
    val murajaahTarget: Int = 1,
    val targetPeriod: String = "harian",
    val targets: Targets = Targets(),
    val progress: Progress = Progress(),
    val currentHafalan: String = "-",
    val attendance: String = "0/0",
    val latestRating: Int = 3,
    val totalZiyadah: Int = 0,
    val badges: List<StudentBadgeRecord> = emptyList(),
    val payments: Map<String, PaymentRecord> = emptyMap(),
    val parentWa: String = "",
    val hafalanTarget: HafalanTarget? = null,
    val joinDate: String = ""
)

@Serializable
data class ActivityDetails(
    val surah: String = "",
    val toSurah: String = "",
    val ayat: String = "",
    val baris: Int = 0,
    val predikat: String = "",
    val audioUrl: String = "",
    val status: String = "",
    val juz: String = "",
    val halaman: String = "",
    val iqraLevel: String = "",
    val pages: String = "",
    val title: String = ""
)

@Serializable
data class ActivityRecord(
    val type: String = "ziyadah", // ziyadah | murajaah | tilawah | tahsin | materi
    val subType: String = "", // iqra | talaqqi | fiqih | tajwid
    val rating: Int = 3,
    val notes: String = "",
    val details: ActivityDetails = ActivityDetails()
)

@Serializable
data class SessionRecord(
    val id: String = "",
    val studentId: String = "",
    val date: String = "",
    val attendanceStatus: String = "", // hadir | izin | sakit | alpa | ""
    val checkIn: String = "",
    val checkOut: String = "",
    val activities: List<ActivityRecord> = emptyList()
)

@Serializable
data class Announcement(
    val id: String = "",
    val date: String = "",
    val author: String = "Ustadz",
    val message: String = "",
    val imageUrl: String = ""
)

@Serializable
data class PaymentReminder(
    val id: String = "",
    val title: String = "Pengingat Pembayaran SPP / Infaq",
    val month: String = "",
    val dueDate: String = "",
    val nominal: String = "",
    val message: String = "",
    val target: String = "all", // "all" | studentId
    val active: Boolean = true,
    val createdAt: String = ""
)

@Serializable
data class StudyReminder(
    val id: String = "",
    val time: String = "16:00",
    val enabled: Boolean = true,
    val types: List<String> = listOf("ziyadah", "tilawah", "murajaah"),
    val daysOfWeekIso: List<Int> = listOf(4, 5, 6, 7), // Thu..Sun (ISO 4..7)
    val msg: String = ""
)

@Serializable
data class ChatMessage(
    val id: String = "",
    val role: String = "murid",
    val senderName: String = "",
    val studentName: String = "",
    val category: String = "Chat / Tanya",
    val message: String = "",
    val date: String = "",
    val timeLabel: String = "",
    val timestamp: String = ""
)

@Serializable
data class AiSettings(
    val apiKey: String = "",
    val model: String = "google/gemini-2.0-flash-exp:free"
)

@Serializable
data class UserAccount(
    val username: String = "",
    val password: String = "",
    val role: String = "murid", // "admin" | "murid"
    val studentId: String = "",
    val name: String = ""
)

@Serializable
data class AppDataBundle(
    val students: Map<String, Student> = emptyMap(),
    val sessions: List<SessionRecord> = emptyList(),
    val announcements: List<Announcement> = emptyList(),
    val reminders: List<PaymentReminder> = emptyList(),
    val studyReminders: List<StudyReminder> = emptyList(),
    val chats: List<ChatMessage> = emptyList(),
    val aiSettings: AiSettings = AiSettings(),
    val users: Map<String, UserAccount> = emptyMap(),
    val userPhotos: Map<String, String> = emptyMap()
)

data class UserSession(
    val username: String,
    val role: String,
    val studentId: String,
    val name: String
)

data class MetricEvaluation(
    val target: Int,
    val achieved: Int,
    val percent: Int,
    val met: Boolean
)

data class MurajaahEvaluation(
    val target: Int,
    val achieved: Int,
    val percent: Int,
    val met: Boolean,
    val weeklyTarget: Int,
    val weeklyAchieved: Int,
    val weeklyMet: Boolean
)

data class StudentTargetEvaluation(
    val unit: String,
    val unitLabel: String,
    val meetingsPerWeek: Int,
    val scheduleTime: String,
    val daily: MetricEvaluation,
    val weekly: MetricEvaluation,
    val monthly: MetricEvaluation,
    val murajaah: MurajaahEvaluation
)

data class SurahInfo(
    val n: Int,
    val s: String,
    val a: Int,
    val j: String
)

data class SurahProgressItem(
    val surah: SurahInfo,
    val maxAyat: Int,
    val percent: Int,
    val status: String // selesai | proses | belum
)

data class OverallQuranProgress(
    val totalMemorized: Int,
    val selesaiCount: Int,
    val percent: Int,
    val totalSurah: Int
)

data class HafalanTargetProgress(
    val target: HafalanTarget,
    val total: Int,
    val achieved: Int,
    val percent: Int
)

data class AttendanceRecap(
    val hadir: Int,
    val izin: Int,
    val sakit: Int,
    val alpa: Int,
    val total: Int,
    val pct: Int
)

data class DayAttendanceStatus(
    val status: String, // hadir | alpa | izin | sakit | libur | belum | jadwal | -
    val auto: Boolean = false
)

data class ComputedBadge(
    val icon: String,
    val label: String
)

enum class AppTab(
    val route: String,
    val title: String,
    val adminOnly: Boolean = false
) {
    DASHBOARD("dashboard", "Dashboard"),
    SANTRI("santri", "Santri & Target", adminOnly = true),
    INPUT("input", "Input Pembelajaran", adminOnly = true),
    PRESENSI("presensi", "Presensi", adminOnly = true),
    AI("ai", "Asisten AI", adminOnly = true),
    LEADERBOARD("leaderboard", "Papan Peringkat"),
    REKAP("rekap", "Rekap Siswa", adminOnly = true),
    PENGUMUMAN("pengumuman", "Galeri & Info"),
    CHAT("chat", "Chat & Masukan"),
    ADMINISTRASI("administrasi", "Administrasi"),
    LAPORAN("laporan", "Laporan Bulanan", adminOnly = true),
    BELAJAR("belajar", "Panel Belajar"),
    PENGINGAT("pengingat", "Pengingat Mengaji"),
    KALENDER("kalender", "Kalender Kehadiran"),
    WA("wa", "Laporan WhatsApp", adminOnly = true),
    PANDUAN("panduan", "Panduan"),
    AKUN("akun", "Akun & Pengaturan")
}
