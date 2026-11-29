package com.example.ui

import android.icu.util.IslamicCalendar
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppDataBundle
import com.example.model.AppTab
import com.example.model.FIXED_CLASSES
import com.example.model.JADWAL_PENGAJIAN
import com.example.model.Student
import com.example.model.UserSession
import com.example.model.formatDateIndo
import com.example.model.formatMonthLabelIndo
import com.example.model.getActivityDetail
import com.example.model.getActivityLabel
import com.example.model.getAttendanceRecapAllTime
import com.example.model.getAvgProgress
import com.example.model.getHafalanTargetInfo
import com.example.model.getOverallQuranProgress
import com.example.model.getSessionsForStudent
import com.example.model.getStudentBadges
import com.example.model.getStudentTargetEvaluation
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.BrandColors
import com.example.ui.theme.IbmPlexMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Locale

private val HERO_BANNER_RES = listOf(
    R.drawable.banner_1,
    R.drawable.banner_2,
    R.drawable.banner_3,
    R.drawable.banner_4,
    R.drawable.banner_5,
    R.drawable.banner_6
)

private val HIJRI_MONTHS_ID = listOf(
    "Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir",
    "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban",
    "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
)

@Composable
fun HeroWelcomeCard(
    user: UserSession,
    student: Student?
) {
    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            now = ZonedDateTime.now()
        }
    }

    val greeting = when (now.hour) {
        in 0..10 -> "Selamat pagi"
        in 11..14 -> "Selamat siang"
        in 15..17 -> "Selamat sore"
        else -> "Selamat malam"
    }
    val who = if (user.role == "admin") "Ustadz" else (student?.let { "Wali ${it.name}" } ?: user.name)
    val sub = if (user.role == "admin") {
        "Semoga hari ini penuh keberkahan dalam membimbing santri."
    } else {
        "Mari pantau perkembangan bacaan dan hafalan ananda hari ini."
    }
    val offsetHours = now.offset.totalSeconds / 3600
    val zoneLabel = when (offsetHours) {
        7 -> "WIB"
        8 -> "WITA"
        9 -> "WIT"
        else -> "GMT${if (offsetHours >= 0) "+" else ""}$offsetHours"
    }
    val clockStr = String.format(Locale.US, "%02d:%02d:%02d %s", now.hour, now.minute, now.second, zoneLabel)
    val masehiStr = formatDateIndo(now.toLocalDate().toString())
    val hijriStr = remember(now.toLocalDate()) {
        runCatching {
            val cal = IslamicCalendar().apply {
                calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
            }
            val d = cal.get(IslamicCalendar.DAY_OF_MONTH)
            val m = HIJRI_MONTHS_ID.getOrElse(cal.get(IslamicCalendar.MONTH)) { "" }
            val y = cal.get(IslamicCalendar.YEAR)
            "$d $m $y H"
        }.getOrDefault("")
    }

    val pagerState = rememberPagerState(pageCount = { HERO_BANNER_RES.size })
    LaunchedEffect(pagerState) {
        while (true) {
            delay(6000L)
            val next = (pagerState.currentPage + 1) % HERO_BANNER_RES.size
            pagerState.animateScrollToPage(next)
        }
    }

    DaruttahsinCard {
        Text(
            text = "السلام عليكم ورحمة الله وبركاته",
            fontFamily = AmiriFontFamily,
            fontSize = 18.sp,
            color = BrandColors.Primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "$greeting, selamat datang $who!",
            style = MaterialTheme.typography.headlineSmall,
            color = BrandColors.Ink
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = sub,
            style = MaterialTheme.typography.bodyMedium,
            color = BrandColors.InkSoft
        )
        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = BrandColors.PrimarySoft.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(masehiStr, style = MaterialTheme.typography.bodySmall, color = BrandColors.Ink)
                    if (hijriStr.isNotBlank()) {
                        Text(hijriStr, style = MaterialTheme.typography.labelSmall, color = BrandColors.Gold)
                    }
                }
                Text(
                    text = clockStr,
                    fontFamily = IbmPlexMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = BrandColors.PrimaryDeep
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                Image(
                    painter = painterResource(HERO_BANNER_RES[page]),
                    contentDescription = "Banner penyemangat Daruttahsin ${page + 1}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(HERO_BANNER_RES.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .size(width = if (active) 18.dp else 7.dp, height = 7.dp)
                            .clip(CircleShape)
                            .background(if (active) Color.White else Color.White.copy(alpha = 0.45f))
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    user: UserSession,
    bundle: AppDataBundle,
    classFilter: String,
    onSetClassFilter: (String) -> Unit,
    onOpenStudentRekap: (String) -> Unit
) {
    val allStudents = remember(bundle.students) { bundle.students.values.toList() }
    val filteredStudents = remember(allStudents, classFilter) {
        if (classFilter == "all") allStudents else allStudents.filter { it.studentClass == classFilter }
    }
    val totalActivities = remember(bundle.sessions) { bundle.sessions.sumOf { it.activities.size } }
    val avgProgressAll = remember(allStudents) {
        if (allStudents.isEmpty()) 0 else allStudents.sumOf { getAvgProgress(it) } / allStudents.size
    }
    val todayStr = remember { LocalDate.now().toString() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HeroWelcomeCard(user = user, student = null)
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMiniCard("${allStudents.size}", "Total Santri", Modifier.weight(1f))
                StatMiniCard("${bundle.sessions.size}", "Total Sesi", Modifier.weight(1f))
                StatMiniCard("$totalActivities", "Aktivitas", Modifier.weight(1f))
                StatMiniCard("$avgProgressAll%", "Rata-rata", Modifier.weight(1f), valueColor = BrandColors.Gold)
            }
        }
        item {
            DaruttahsinCard {
                CardHeaderRow(title = "Ringkasan Santri", subtitle = "Ketuk santri untuk melihat rekap lengkap")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val options = listOf("all" to "Semua Kelas") + FIXED_CLASSES.map { it to it }
                    options.forEach { (key, label) ->
                        FilterChip(
                            selected = classFilter == key,
                            onClick = { onSetClassFilter(key) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandColors.PrimarySoft,
                                selectedLabelColor = BrandColors.PrimaryDeep
                            ),
                            modifier = Modifier.testTag("dash_filter_$key")
                        )
                    }
                }
            }
        }
        if (filteredStudents.isEmpty()) {
            item {
                DaruttahsinCard {
                    Text(
                        "Belum ada santri di kelas ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandColors.InkSoft
                    )
                }
            }
        } else {
            items(filteredStudents, key = { it.id }) { s ->
                val ev = getStudentTargetEvaluation(s, bundle.sessions, todayStr)
                val avg = getAvgProgress(s)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenStudentRekap(s.id) }
                        .testTag("admin_dash_student_${s.id}"),
                    shape = RoundedCornerShape(20.dp),
                    color = BrandColors.Surface,
                    border = BorderStroke(1.dp, BrandColors.Border)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = s.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BrandColors.Ink
                                )
                                StatusRatingBadge(s.latestRating)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${s.studentClass} · ${s.currentHafalan}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandColors.InkSoft
                            )
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SchedulePill(s.scheduleTime)
                                if (ev != null) {
                                    TagPill(
                                        text = "Hari: ${ev.daily.achieved}/${ev.daily.target} ${ev.unitLabel}",
                                        bg = if (ev.daily.met) BrandColors.PrimarySoft else BrandColors.SurfaceAlt,
                                        fg = if (ev.daily.met) BrandColors.Primary else BrandColors.InkSoft
                                    )
                                    TagPill(
                                        text = "Pekan: ${ev.weekly.achieved}/${ev.weekly.target} ${ev.unitLabel}",
                                        bg = if (ev.weekly.met) BrandColors.PrimarySoft else BrandColors.SurfaceAlt,
                                        fg = if (ev.weekly.met) BrandColors.Primary else BrandColors.InkSoft
                                    )
                                    TagPill(
                                        text = "Murajaah: ${ev.murajaah.achieved}/${ev.murajaah.target} surah",
                                        bg = BrandColors.GoldSoft,
                                        fg = BrandColors.Gold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        ProgressRing(percent = avg, size = 62.dp, strokeWidth = 6.dp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuridDashboardScreen(
    user: UserSession,
    bundle: AppDataBundle,
    onNavigateTab: (AppTab) -> Unit
) {
    val stuId = user.studentId.ifBlank { bundle.students.keys.firstOrNull().orEmpty() }
    val student = bundle.students[stuId]
    var previewAnnouncement by remember { mutableStateOf<Pair<String, String>?>(null) }
    var historyExpanded by remember { mutableStateOf(false) }

    if (student == null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { HeroWelcomeCard(user = user, student = null) }
            item {
                DaruttahsinCard {
                    Text("Data ananda belum tertaut", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Silakan hubungi Ustadz atau daftar ulang.", color = BrandColors.InkSoft)
                }
            }
        }
        return
    }

    val today = remember { LocalDate.now() }
    val todayStr = remember { today.toString() }
    val avg = getAvgProgress(student)
    val quranProg = getOverallQuranProgress(student.id, bundle.sessions)
    val badges = getStudentBadges(student, bundle.sessions)
    val attendanceRecap = getAttendanceRecapAllTime(student, bundle.sessions)
    val hafalanTarget = getHafalanTargetInfo(student, bundle.sessions)
    val ev = getStudentTargetEvaluation(student, bundle.sessions, todayStr)
    val allSessions = remember(bundle.sessions, student.id) { getSessionsForStudent(student.id, bundle.sessions) }
    val sortedAll = remember(bundle.students) {
        bundle.students.values.sortedByDescending { it.totalZiyadah }
    }
    val myRank = sortedAll.indexOfFirst { it.id == student.id } + 1

    val activeReminders = remember(bundle.reminders, student) {
        bundle.reminders.filter { r ->
            r.active && (r.target == "all" || r.target == student.id) &&
                (student.payments[r.month]?.status ?: "belum") != "lunas"
        }.sortedBy { it.dueDate.ifBlank { "9999" } }
    }

    val latestAnnouncements = remember(bundle.announcements) {
        bundle.announcements.sortedByDescending { it.date }.take(2)
    }
    val latestPhotoPost = remember(bundle.announcements) {
        bundle.announcements.sortedByDescending { it.date }.firstOrNull { it.imageUrl.isNotBlank() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { HeroWelcomeCard(user = user, student = student) }

        // Payment Reminder cards
        items(activeReminders, key = { it.id }) { rem ->
            val st = student.payments[rem.month]?.status ?: "belum"
            val isWait = st == "menunggu"
            val daysLeft = rem.dueDate.takeIf { it.isNotBlank() }?.let {
                runCatching { ChronoUnit.DAYS.between(today, LocalDate.parse(it)).toInt() }.getOrNull()
            }
            val bg = when {
                isWait -> BrandColors.InfoSoft
                daysLeft != null && daysLeft <= 0 -> BrandColors.DangerSoft
                else -> BrandColors.GoldSoft
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = bg,
                border = BorderStroke(1.dp, BrandColors.Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${if (isWait) "⏳" else "💳"} ${rem.title}",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandColors.Ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isWait) {
                            "Bukti pembayaran sudah diterima dan sedang menunggu verifikasi Ustadz. Jazakumullah khairan."
                        } else {
                            rem.message
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandColors.InkSoft
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("📅 Periode: ${formatMonthLabelIndo(rem.month)}", style = MaterialTheme.typography.bodySmall)
                        if (rem.nominal.isNotBlank()) Text("💰 ${rem.nominal}", style = MaterialTheme.typography.bodySmall)
                        if (rem.dueDate.isNotBlank()) {
                            val dueTxt = when {
                                daysLeft == null -> ""
                                daysLeft < 0 -> " (terlambat ${-daysLeft} hari)"
                                daysLeft == 0 -> " (jatuh tempo HARI INI)"
                                else -> " ($daysLeft hari lagi)"
                            }
                            Text("⏰ Jatuh tempo: ${formatDateIndo(rem.dueDate)}$dueTxt", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (!isWait) {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onNavigateTab(AppTab.ADMINISTRASI) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Primary),
                            shape = RoundedCornerShape(100.dp),
                            modifier = Modifier.testTag("reminder_pay_button_${rem.id}")
                        ) {
                            Text("Bayar / Upload Bukti")
                        }
                    }
                }
            }
        }

        // Main Achievement Card
        item {
            DaruttahsinCard {
                CardHeaderRow(
                    title = "🌟 Pencapaian Ananda: ${student.name}",
                    trailing = { StatusRatingBadge(student.latestRating) }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ProgressRing(percent = avg, size = 90.dp, strokeWidth = 9.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = student.currentHafalan,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = BrandColors.Ink
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Kelas ${student.studentClass} · Kehadiran ${student.attendance}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.InkSoft
                        )
                        Spacer(Modifier.height(8.dp))
                        SchedulePill(student.scheduleTime)
                    }
                }
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TagPill(
                        text = "Total ${student.totalZiyadah} Ayat Ziyadah",
                        bg = BrandColors.PrimarySoft,
                        fg = BrandColors.Primary
                    )
                    OutlinedButton(
                        onClick = { onNavigateTab(AppTab.LEADERBOARD) },
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.testTag("murid_go_leaderboard_button")
                    ) {
                        Text("🏆 Peringkat #$myRank dari ${sortedAll.size} Santri")
                    }
                }

                if (ev != null) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "🎯 Evaluasi Target Hafalan & Murajaah Ananda",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandColors.Ink
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TargetMiniRow("Hafalan Hari Ini", "${ev.daily.achieved} / ${ev.daily.target} ${ev.unitLabel}", ev.daily.percent, ev.daily.met)
                        TargetMiniRow("Akumulasi Pekanan (${ev.meetingsPerWeek}x/pekan)", "${ev.weekly.achieved} / ${ev.weekly.target} ${ev.unitLabel}", ev.weekly.percent, ev.weekly.met)
                        TargetMiniRow("Akumulasi Bulanan", "${ev.monthly.achieved} / ${ev.monthly.target} ${ev.unitLabel}", ev.monthly.percent, ev.monthly.met)
                        TargetMiniRow("Murajaah Hari Ini (Pekan: ${ev.murajaah.weeklyAchieved}/${ev.murajaah.weeklyTarget})", "${ev.murajaah.achieved} / ${ev.murajaah.target} surah", ev.murajaah.percent, ev.murajaah.met, color = BrandColors.Gold)
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text("📌 Aktivitas Belajar Terakhir Ananda", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                ActivityBoxGrid(studentId = student.id, sessions = bundle.sessions)

                if (hafalanTarget != null) {
                    Spacer(Modifier.height(16.dp))
                    Text("🎯 Target Hafalan Besar", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${hafalanTarget.target.fromSurah} ayat ${hafalanTarget.target.fromAyat} → ${hafalanTarget.target.toSurah} ayat ${hafalanTarget.target.toAyat}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandColors.InkSoft
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${hafalanTarget.achieved} / ${hafalanTarget.total} ayat", style = MaterialTheme.typography.bodySmall)
                        Text("${hafalanTarget.percent}%", style = MaterialTheme.typography.labelMedium, color = BrandColors.Primary)
                    }
                    Spacer(Modifier.height(4.dp))
                    DaruttahsinProgressBar(hafalanTarget.percent)
                }

                Spacer(Modifier.height(16.dp))
                Text("📖 Progress Al-Qur'an (An-Nas → Al-Fatihah)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatMiniCard("${quranProg.percent}%", "Hafal", Modifier.weight(1f))
                    StatMiniCard("${quranProg.selesaiCount}/${quranProg.totalSurah}", "Surah Selesai", Modifier.weight(1f))
                }

                if (badges.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text("🏅 Lencana Pencapaian", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        badges.forEach { b ->
                            TagPill("${b.icon} ${b.label}", bg = BrandColors.GoldSoft, fg = BrandColors.Gold)
                        }
                    }
                }

                if (attendanceRecap.total > 0) {
                    Spacer(Modifier.height(16.dp))
                    Text("✅ Rekap Kehadiran Ananda", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StatMiniCard("${attendanceRecap.hadir}", "Hadir", Modifier.weight(1f), BrandColors.SuccessGreen)
                        StatMiniCard("${attendanceRecap.izin}", "Izin", Modifier.weight(1f), BrandColors.WarningAmber)
                        StatMiniCard("${attendanceRecap.sakit}", "Sakit", Modifier.weight(1f), BrandColors.Info)
                        StatMiniCard("${attendanceRecap.alpa}", "Alfa", Modifier.weight(1f), BrandColors.Danger)
                    }
                }

                // Expandable Session History
                Spacer(Modifier.height(16.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { historyExpanded = !historyExpanded }
                        .testTag("toggle_riwayat_mengaji"),
                    shape = RoundedCornerShape(14.dp),
                    color = BrandColors.SurfaceAlt
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📜 Lihat Riwayat Mengaji Ananda (${allSessions.size} sesi)",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandColors.Primary
                            )
                            Icon(
                                imageVector = if (historyExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = BrandColors.Primary
                            )
                        }
                        AnimatedVisibility(visible = historyExpanded) {
                            Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (allSessions.isEmpty()) {
                                    Text("Belum ada catatan sesi.", color = BrandColors.InkSoft)
                                } else {
                                    allSessions.forEach { ses ->
                                        Column {
                                            Text(formatDateIndo(ses.date), style = MaterialTheme.typography.labelLarge, color = BrandColors.Ink)
                                            Spacer(Modifier.height(4.dp))
                                            ses.activities.forEach { act ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "${getActivityLabel(act.type)}: ${getActivityDetail(act)}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        if (act.notes.isNotBlank()) {
                                                            Text(
                                                                text = "\"${act.notes}\"",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                fontStyle = FontStyle.Italic,
                                                                color = BrandColors.InkSoft
                                                            )
                                                        }
                                                    }
                                                    StarRatingRow(act.rating)
                                                }
                                            }
                                            HorizontalDivider(modifier = Modifier.padding(top = 6.dp), color = BrandColors.Border)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (latestPhotoPost != null) {
            item {
                DaruttahsinCard {
                    CardHeaderRow(
                        title = "📸 Dokumentasi Kegiatan Mengaji",
                        trailing = {
                            OutlinedButton(
                                onClick = { onNavigateTab(AppTab.PENGUMUMAN) },
                                shape = RoundedCornerShape(100.dp)
                            ) {
                                Text("Galeri")
                            }
                        }
                    )
                    DataUriImage(
                        url = latestPhotoPost.imageUrl,
                        contentDescription = latestPhotoPost.message,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                previewAnnouncement = latestPhotoPost.imageUrl to latestPhotoPost.message
                            }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(formatDateIndo(latestPhotoPost.date), style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                    Text(latestPhotoPost.message, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            DaruttahsinCard {
                CardHeaderRow(title = "📣 Pengumuman Terbaru")
                if (latestAnnouncements.isEmpty()) {
                    Text("Belum ada pengumuman.", color = BrandColors.InkSoft)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        latestAnnouncements.forEach { a ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BrandColors.SurfaceAlt.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${formatDateIndo(a.date)} · ${a.author}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandColors.InkSoft
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(a.message, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewAnnouncement?.let { (url, msg) ->
        FullImagePreviewDialog(
            title = "Dokumentasi Kegiatan",
            imageUrl = url,
            caption = msg,
            onDismiss = { previewAnnouncement = null }
        )
    }
}

@Composable
private fun TargetMiniRow(
    title: String,
    valueText: String,
    percent: Int,
    met: Boolean,
    color: Color = BrandColors.Primary
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (met) BrandColors.PrimarySoft.copy(alpha = 0.55f) else BrandColors.SurfaceAlt.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, if (met) BrandColors.Primary.copy(alpha = 0.4f) else BrandColors.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = BrandColors.Ink)
                TagPill(
                    text = if (met) "Tercapai ✅" else "Proses",
                    bg = if (met) BrandColors.Primary else BrandColors.GoldSoft,
                    fg = if (met) Color.White else BrandColors.Gold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = valueText,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = color
            )
            Spacer(Modifier.height(6.dp))
            DaruttahsinProgressBar(percent, color = color)
        }
    }
}
