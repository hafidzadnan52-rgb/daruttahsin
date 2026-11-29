package com.example.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppDataBundle
import com.example.model.BelajarBlock
import com.example.model.BelajarSection
import com.example.model.FIQIH_SECTIONS
import com.example.model.PANDUAN_BACA
import com.example.model.PANDUAN_USTADZ
import com.example.model.PANDUAN_WALI
import com.example.model.PanduanSection
import com.example.model.StudyReminder
import com.example.model.TAJWID_SECTIONS
import com.example.model.UserAccount
import com.example.model.UserSession
import com.example.model.formatMonthLabelIndo
import com.example.model.formatPhoneForWhatsApp
import com.example.model.formatWhatsAppReport
import com.example.model.getAttendanceRecapAllTime
import com.example.model.getAttendanceRecapRange
import com.example.model.getDayAttendanceStatus
import com.example.notifications.StudyReminderScheduler
import com.example.service.BackgroundServiceStatus
import com.example.service.PowerMode
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.BrandColors
import com.example.ui.theme.OutfitFontFamily
import com.example.utils.ImageHelper
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

@Composable
fun BelajarScreen() {
    var selectedCategory by remember { mutableStateOf("tajwid") }
    val sections = if (selectedCategory == "tajwid") TAJWID_SECTIONS else FIQIH_SECTIONS

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DaruttahsinCard {
                CardHeaderRow("Panel Belajar", "Ringkasan Tajwid & Fiqih Shalat untuk murojaah")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedCategory == "tajwid",
                        onClick = { selectedCategory = "tajwid" },
                        label = { Text("Tajwid & Makharij") },
                        modifier = Modifier.testTag("belajar_tab_tajwid")
                    )
                    FilterChip(
                        selected = selectedCategory == "fiqih",
                        onClick = { selectedCategory = "fiqih" },
                        label = { Text("Fiqih Shalat") },
                        modifier = Modifier.testTag("belajar_tab_fiqih")
                    )
                }
            }
        }

        items(sections, key = { "${selectedCategory}_${it.title}" }) { sec ->
            ExpandableBelajarCard(sec)
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BrandColors.PrimarySoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Ringkasan disusun mengikuti kitab-kitab tajwid & fiqih mu'tabarah. Untuk pendalaman bacaan dan praktik gerakan, tanyakan langsung kepada Ustadz saat pertemuan tatap muka.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandColors.PrimaryDeep,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpandableBelajarCard(section: BelajarSection) {
    var expanded by remember { mutableStateOf(true) }
    DaruttahsinCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(section.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Tutup bagian" else "Buka bagian"
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                section.blocks.forEach { block ->
                    when (block) {
                        is BelajarBlock.Paragraph -> {
                            Text(block.text, style = MaterialTheme.typography.bodyMedium)
                        }
                        is BelajarBlock.BulletList -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                block.items.forEach { item ->
                                    Text("• $item", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        is BelajarBlock.MakharijImage -> {
                            Image(
                                painter = painterResource(R.drawable.makharijul_huruf),
                                contentDescription = "Diagram Makharijul Huruf",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Fit
                            )
                        }
                        is BelajarBlock.ArabicExample -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BrandColors.SurfaceAlt.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, BrandColors.Border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = block.arabic,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 23.sp,
                                            lineHeight = 36.sp,
                                            color = BrandColors.PrimaryDeep,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(block.caption, style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                                }
                            }
                        }
                        is BelajarBlock.Note -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BrandColors.GoldSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Catatan: ${block.text}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandColors.Ink,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        is BelajarBlock.Dalil -> {
                            Text(
                                text = block.text,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = BrandColors.InkSoft
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PengingatScreen(
    user: UserSession,
    bundle: AppDataBundle,
    onSaveStudyReminders: (List<StudyReminder>) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val isAdmin = user.role == "admin"
    var hasNotifPerm by remember { mutableStateOf(StudyReminderScheduler.hasNotificationPermission(context)) }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
        onShowToast(if (granted) "Izin notifikasi diaktifkan!" else "Izin notifikasi ditolak.")
    }

    val draftReminders = remember(bundle.studyReminders) {
        mutableStateListOf<StudyReminder>().apply { addAll(bundle.studyReminders) }
    }
    val todayIso = remember { LocalDate.now().dayOfWeek.value }
    val dayNames = listOf(1 to "Sen", 2 to "Sel", 3 to "Rab", 4 to "Kam", 5 to "Jum", 6 to "Sab", 7 to "Min")
    val typeNames = listOf("ziyadah" to "Ziyadah", "tilawah" to "Tilawah", "murajaah" to "Murajaah")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DaruttahsinCard {
                CardHeaderRow("Izin Notifikasi Perangkat", "Aktifkan agar pengingat mengaji muncul tepat waktu")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TagPill(
                        text = if (hasNotifPerm) "Notifikasi Aktif 🔔" else "Belum Diaktifkan",
                        bg = if (hasNotifPerm) BrandColors.PrimarySoft else BrandColors.GoldSoft,
                        fg = if (hasNotifPerm) BrandColors.Primary else BrandColors.Gold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Button(
                                onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                modifier = Modifier.testTag("enable_notif_btn")
                            ) {
                                Text("Aktifkan")
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    StudyReminderScheduler.showNotification(
                                        context,
                                        "Pengingat Mengaji Daruttahsin",
                                        "Waktunya murojaah dan tilawah di rumah bersama ananda."
                                    )
                                    onShowToast("Notifikasi uji coba dikirim!")
                                }
                            },
                            modifier = Modifier.testTag("test_notif_btn")
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Uji")
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Jadwal Pengingat Ustadz", style = MaterialTheme.typography.titleLarge)
                    OutlinedButton(
                        onClick = {
                            draftReminders.add(
                                StudyReminder(
                                    id = "sr_${UUID.randomUUID().toString().take(6)}",
                                    time = "19:30",
                                    enabled = true,
                                    types = listOf("ziyadah", "murajaah"),
                                    daysOfWeekIso = listOf(4, 5, 6, 7),
                                    msg = ""
                                )
                            )
                        },
                        modifier = Modifier.testTag("add_study_reminder_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Tambah Jam")
                    }
                }
            }

            items(draftReminders.indices.toList(), key = { idx -> draftReminders[idx].id.ifBlank { idx } }) { idx ->
                val rem = draftReminders[idx]
                DaruttahsinCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = rem.time,
                            onValueChange = { draftReminders[idx] = rem.copy(time = it) },
                            label = { Text("Jam (HH:mm)") },
                            singleLine = true,
                            modifier = Modifier.width(140.dp)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = rem.enabled,
                                onCheckedChange = { draftReminders[idx] = rem.copy(enabled = it) }
                            )
                            IconButton(onClick = { draftReminders.removeAt(idx) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus pengingat", tint = BrandColors.Danger)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Kegiatan:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        typeNames.forEach { (id, label) ->
                            val selected = id in rem.types
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val next = if (selected) rem.types - id else rem.types + id
                                    draftReminders[idx] = rem.copy(types = next)
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Hari Aktif:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        dayNames.forEach { (iso, label) ->
                            val selected = iso in rem.daysOfWeekIso
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val next = if (selected) rem.daysOfWeekIso - iso else (rem.daysOfWeekIso + iso).sorted()
                                    draftReminders[idx] = rem.copy(daysOfWeekIso = next)
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rem.msg,
                        onValueChange = { draftReminders[idx] = rem.copy(msg = it) },
                        label = { Text("Pesan khusus (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Button(
                    onClick = { onSaveStudyReminders(draftReminders.toList()) },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_study_reminders_btn")
                ) {
                    Text("Simpan Semua Pengingat Mengaji")
                }
            }
        } else {
            item {
                Text("Jadwal Pengingat Rumah", style = MaterialTheme.typography.titleLarge)
            }
            items(bundle.studyReminders.filter { it.enabled }, key = { it.id }) { rem ->
                val isToday = todayIso in rem.daysOfWeekIso
                DaruttahsinCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⏰ ${rem.time}",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = BrandColors.Primary
                        )
                        if (isToday) TagPill("Hari ini", BrandColors.GoldSoft, BrandColors.Gold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = rem.msg.ifBlank { "Waktunya mengaji ${rem.types.joinToString(", ")} di rumah." },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    val dayLabels = rem.daysOfWeekIso.mapNotNull { iso -> dayNames.find { it.first == iso }?.second }
                    Text("Hari: ${dayLabels.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                }
            }
        }
    }
}

@Composable
fun KalenderScreen(
    user: UserSession,
    bundle: AppDataBundle,
    selectedStudentId: String,
    onSelectStudent: (String) -> Unit
) {
    val isAdmin = user.role == "admin"
    val students = remember(bundle.students) { bundle.students.values.toList() }
    val activeStu = if (isAdmin) {
        bundle.students[selectedStudentId] ?: students.firstOrNull()
    } else {
        bundle.students[user.studentId] ?: students.firstOrNull()
    }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    val today = remember { LocalDate.now() }
    val todayStr = today.toString()

    if (activeStu == null) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            DaruttahsinCard { Text("Data santri belum tersedia.") }
        }
        return
    }

    val monthStart = currentMonth.atDay(1).toString()
    val monthEnd = currentMonth.atEndOfMonth().toString()
    val monthRecap = remember(activeStu, bundle.sessions, currentMonth) {
        getAttendanceRecapRange(activeStu, bundle.sessions, monthStart, monthEnd, todayStr)
    }
    val allTimeRecap = remember(activeStu, bundle.sessions) {
        getAttendanceRecapAllTime(activeStu, bundle.sessions)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isAdmin) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    students.forEach { s ->
                        FilterChip(
                            selected = s.id == activeStu.id,
                            onClick = { onSelectStudent(s.id) },
                            label = { Text(s.name) },
                            modifier = Modifier.testTag("cal_stu_${s.id}")
                        )
                    }
                }
            }
        }

        item {
            DaruttahsinCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { currentMonth = currentMonth.minusMonths(1) },
                        modifier = Modifier.testTag("cal_prev_month")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Bulan sebelumnya")
                    }
                    Text(
                        text = formatMonthLabelIndo(currentMonth.toString()),
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(
                        onClick = { currentMonth = currentMonth.plusMonths(1) },
                        modifier = Modifier.testTag("cal_next_month")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Bulan berikutnya")
                    }
                }
                Spacer(Modifier.height(10.dp))

                // Day headers Mon..Sun
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min").forEach { lbl ->
                        Text(
                            text = lbl,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandColors.InkSoft
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                val firstDayOffset = currentMonth.atDay(1).dayOfWeek.value - 1
                val daysInMonth = currentMonth.lengthOfMonth()
                val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (rowStart in 0 until totalCells step 7) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (c in 0 until 7) {
                                val dayNum = rowStart + c - firstDayOffset + 1
                                if (dayNum !in 1..daysInMonth) {
                                    Spacer(Modifier.weight(1f).height(42.dp))
                                } else {
                                    val d = currentMonth.atDay(dayNum)
                                    val dStr = d.toString()
                                    val status = getDayAttendanceStatus(activeStu, bundle.sessions, dStr, todayStr).status
                                    val isToday = dStr == todayStr
                                    val bgColor = when (status) {
                                        "hadir" -> BrandColors.SuccessGreen
                                        "alpa" -> BrandColors.Danger
                                        "izin" -> BrandColors.WarningAmber
                                        "sakit" -> BrandColors.Info
                                        "belum", "jadwal" -> Color.Transparent
                                        else -> BrandColors.SurfaceAlt
                                    }
                                    val fgColor = when (status) {
                                        "hadir", "alpa", "izin", "sakit" -> Color.White
                                        else -> BrandColors.InkSoft
                                    }
                                    val borderStroke = when {
                                        isToday -> BorderStroke(2.dp, BrandColors.Gold)
                                        status == "belum" || status == "jadwal" -> BorderStroke(1.dp, BrandColors.Primary.copy(alpha = 0.45f))
                                        else -> null
                                    }
                                    Surface(
                                        modifier = Modifier.weight(1f).height(42.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = bgColor,
                                        border = borderStroke
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = fgColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TagPill("Hadir", BrandColors.SuccessGreen, Color.White)
                    TagPill("Alfa", BrandColors.Danger, Color.White)
                    TagPill("Izin", BrandColors.WarningAmber, Color.White)
                    TagPill("Sakit", BrandColors.Info, Color.White)
                    TagPill("Bukan Jadwal", BrandColors.SurfaceAlt, BrandColors.InkSoft)
                }
            }
        }

        item {
            DaruttahsinCard {
                CardHeaderRow("Rekap Kehadiran — ${activeStu.name}")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMiniCard("${monthRecap.pct}%", "Bulan Ini", Modifier.weight(1f))
                    StatMiniCard("${allTimeRecap.pct}%", "Total Hadir", Modifier.weight(1f), BrandColors.Info)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Bulan ${formatMonthLabelIndo(currentMonth.toString())}: Hadir ${monthRecap.hadir} · Izin ${monthRecap.izin} · Sakit ${monthRecap.sakit} · Alfa ${monthRecap.alpa}",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandColors.InkSoft
                )
            }
        }

        if (isAdmin) {
            item {
                DaruttahsinCard {
                    CardHeaderRow("Ringkasan Kehadiran Semua Santri")
                    students.forEachIndexed { idx, s ->
                        if (idx > 0) HorizontalDivider(Modifier.padding(vertical = 8.dp), color = BrandColors.Border)
                        val rc = getAttendanceRecapRange(s, bundle.sessions, monthStart, monthEnd, todayStr)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(s.name, style = MaterialTheme.typography.titleMedium)
                                Text("Hadir ${rc.hadir} · Izin ${rc.izin} · Sakit ${rc.sakit} · Alfa ${rc.alpa}", style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                            }
                            TagPill("${rc.pct}%", if (rc.pct >= 80) BrandColors.PrimarySoft else BrandColors.GoldSoft, if (rc.pct >= 80) BrandColors.Primary else BrandColors.Gold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WhatsAppReportScreen(
    bundle: AppDataBundle,
    selectedStudentId: String,
    onSelectStudent: (String) -> Unit,
    onUpdatePhone: (String, String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val students = remember(bundle.students) { bundle.students.values.toList() }
    val activeStu = bundle.students[selectedStudentId] ?: students.firstOrNull()

    if (activeStu == null) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            DaruttahsinCard { Text("Data santri belum tersedia.") }
        }
        return
    }

    var period by remember { mutableStateOf("harian") }
    var phoneInput by remember(activeStu.id, activeStu.parentWa) { mutableStateOf(activeStu.parentWa) }
    var messageBody by remember(activeStu.id, period, bundle.sessions) {
        mutableStateOf(formatWhatsAppReport(activeStu, bundle.sessions, period))
    }

    LaunchedEffect(activeStu.id, period) {
        messageBody = formatWhatsAppReport(activeStu, bundle.sessions, period)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DaruttahsinCard {
                CardHeaderRow("Kirim Laporan via WhatsApp")
                SimpleDropdownField(
                    label = "Pilih Santri",
                    selectedText = "${activeStu.name} (${activeStu.studentClass})",
                    options = students.map { "${it.name} (${it.studentClass})" to it.id },
                    onSelect = onSelectStudent,
                    testTag = "wa_student_dropdown"
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("harian" to "Harian", "mingguan" to "Mingguan", "bulanan" to "Bulanan").forEach { (id, lbl) ->
                        FilterChip(
                            selected = period == id,
                            onClick = { period = id },
                            label = { Text(lbl) },
                            modifier = Modifier.testTag("wa_period_$id")
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    label = { Text("Nomor WhatsApp Wali (08... / 62...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("wa_phone_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = messageBody,
                    onValueChange = { messageBody = it },
                    label = { Text("Isi Pesan Laporan WhatsApp") },
                    minLines = 7,
                    modifier = Modifier.fillMaxWidth().testTag("wa_message_input")
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (phoneInput.isNotBlank()) onUpdatePhone(activeStu.id, phoneInput)
                            val waPhone = formatPhoneForWhatsApp(phoneInput)
                            val uri = Uri.parse(
                                if (waPhone.isNotBlank()) "https://wa.me/$waPhone?text=${Uri.encode(messageBody)}"
                                else "https://wa.me/?text=${Uri.encode(messageBody)}"
                            )
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }.onFailure {
                                onShowToast("Aplikasi browser/WhatsApp tidak ditemukan.")
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("wa_send_btn")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kirim WhatsApp")
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(messageBody))
                            onShowToast("Laporan disalin ke clipboard.")
                        },
                        modifier = Modifier.height(48.dp).testTag("wa_copy_btn")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null)
                    }
                }
            }
        }

        item {
            DaruttahsinCard {
                CardHeaderRow("Kirim Cepat per Santri")
                students.forEachIndexed { idx, s ->
                    if (idx > 0) HorizontalDivider(Modifier.padding(vertical = 8.dp), color = BrandColors.Border)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.name, style = MaterialTheme.typography.titleMedium)
                            Text("WA: ${s.parentWa.ifBlank { "Belum diisi" }}", style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                        }
                        OutlinedButton(
                            onClick = { onSelectStudent(s.id) },
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("Pilih")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PanduanScreen(user: UserSession) {
    val isAdmin = user.role == "admin"
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isAdmin) {
            item { Text("Panduan Ustadz", style = MaterialTheme.typography.titleLarge) }
            items(PANDUAN_USTADZ, key = { "u_${it.title}" }) { sec -> ExpandablePanduanCard(sec) }
        }
        item { Text("Panduan Wali Murid", style = MaterialTheme.typography.titleLarge) }
        items(PANDUAN_WALI, key = { "w_${it.title}" }) { sec -> ExpandablePanduanCard(sec) }
        item { Text("Panduan Membaca Laporan", style = MaterialTheme.typography.titleLarge) }
        items(PANDUAN_BACA, key = { "b_${it.title}" }) { sec -> ExpandablePanduanCard(sec) }
    }
}

@Composable
private fun ExpandablePanduanCard(section: PanduanSection) {
    var expanded by remember { mutableStateOf(true) }
    DaruttahsinCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(section.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                section.bullets.forEach { b ->
                    Text("• $b", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AkunScreen(
    user: UserSession,
    bundle: AppDataBundle,
    bgServiceStatus: BackgroundServiceStatus,
    onToggleBgService: (Boolean) -> Unit,
    onToggleAutoStart: (Boolean) -> Unit,
    onSetPowerMode: (PowerMode) -> Unit,
    onManualBgSync: () -> Unit,
    onRefreshBgStatus: () -> Unit,
    onSaveSelfPhoto: (String?) -> Unit,
    onChangeSelfPassword: (String, String, String) -> String?,
    onSaveUserAccount: (String?, String, String, String, String, String, String?) -> String?,
    onDeleteUserAccount: (String) -> Unit
) {
    val isAdmin = user.role == "admin"
    val context = LocalContext.current
    var hasNotifPerm by remember { mutableStateOf(StudyReminderScheduler.hasNotificationPermission(context)) }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
        onRefreshBgStatus()
    }
    LaunchedEffect(Unit) { onRefreshBgStatus() }
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var passError by remember { mutableStateOf("") }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val selfGalleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            ImageHelper.cropSquareToDataUrl(context, uri)?.let { onSaveSelfPhoto(it) }
        }
    }
    val selfCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val uri = pendingCameraUri
        if (ok && uri != null) {
            ImageHelper.cropSquareToDataUrl(context, uri)?.let { onSaveSelfPhoto(it) }
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var showUserDialog by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<UserAccount?>(null) }
    var deleteAccountTarget by remember { mutableStateOf<UserAccount?>(null) }
    var revealedPasswords by remember { mutableStateOf(setOf<String>()) }

    val myPhoto = bundle.userPhotos[user.username]
    val accounts = remember(bundle.users, searchQuery) {
        val q = searchQuery.trim().lowercase()
        bundle.users.values.filter { acc ->
            q.isBlank() || acc.username.lowercase().contains(q) || acc.name.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DaruttahsinCard {
                CardHeaderRow("Profil & Foto Akun")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarCircle(
                        name = user.name.ifBlank { user.username },
                        photoUrl = myPhoto,
                        size = 70.dp
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.name.ifBlank { user.username }, style = MaterialTheme.typography.titleLarge)
                        Text("@${user.username} · ${if (isAdmin) "Ustadz (Admin)" else "Wali Murid"}", style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { selfGalleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("akun_pick_photo")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Galeri")
                    }
                    OutlinedButton(
                        onClick = {
                            val uri = ImageHelper.createTempCameraUri(context)
                            pendingCameraUri = uri
                            selfCameraLauncher.launch(uri)
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("akun_camera_photo")
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Kamera")
                    }
                    if (!myPhoto.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onSaveSelfPhoto(null) },
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandColors.Danger)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Hapus foto")
                        }
                    }
                }
            }
        }

        item {
            DaruttahsinCard {
                CardHeaderRow(
                    title = "Pengaturan Layanan Latar Belakang",
                    subtitle = "Pemrosesan & sinkronisasi data terus-menerus tanpa mengganggu UI",
                    trailing = {
                        val activeLabel = when {
                            bgServiceStatus.isRunning -> "Berjalan"
                            bgServiceStatus.serviceEnabled -> "Siap"
                            else -> "Dimatikan"
                        }
                        val activeBg = when {
                            bgServiceStatus.isRunning -> BrandColors.PrimarySoft
                            bgServiceStatus.serviceEnabled -> BrandColors.InfoSoft
                            else -> BrandColors.DangerSoft
                        }
                        val activeFg = when {
                            bgServiceStatus.isRunning -> BrandColors.Primary
                            bgServiceStatus.serviceEnabled -> BrandColors.Info
                            else -> BrandColors.Danger
                        }
                        TagPill(activeLabel, activeBg, activeFg)
                    }
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandColors.SurfaceAlt.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Terakhir diproses: ${bgServiceStatus.lastProcessedAt} (${bgServiceStatus.processedCycles} siklus)",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrandColors.Ink
                        )
                        Text(
                            text = bgServiceStatus.lastSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.InkSoft
                        )
                        if (bgServiceStatus.isDevicePowerSaveMode) {
                            Text(
                                text = "Mode Hemat Baterai sistem aktif — interval otomatis diperlambat 2x.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandColors.Gold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Layanan Latar Belakang & Notifikasi Persisten", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Menjaga pemrosesan data dan alarm tetap stabil di belakang layar",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.InkSoft
                        )
                    }
                    Switch(
                        checked = bgServiceStatus.serviceEnabled,
                        onCheckedChange = { checked ->
                            if (checked && !hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onToggleBgService(checked)
                        },
                        modifier = Modifier.testTag("bg_service_switch")
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-Start Setelah Reboot", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Otomatis memulihkan layanan & jadwal pengingat setelah ponsel dinyalakan ulang",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.InkSoft
                        )
                    }
                    Switch(
                        checked = bgServiceStatus.autoStartOnBoot,
                        onCheckedChange = onToggleAutoStart,
                        modifier = Modifier.testTag("bg_autostart_switch")
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text("Mode Penghematan Daya", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PowerMode.entries.forEach { mode ->
                        FilterChip(
                            selected = bgServiceStatus.powerMode == mode,
                            onClick = { onSetPowerMode(mode) },
                            label = { Text(mode.label) },
                            modifier = Modifier.testTag("power_mode_${mode.id}")
                        )
                    }
                }

                if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("bg_grant_notif_btn")
                    ) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Izinkan Notifikasi Persisten")
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onManualBgSync,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("bg_manual_sync_btn")
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Proses Sekarang")
                    }
                    Button(
                        onClick = { onToggleBgService(!bgServiceStatus.serviceEnabled) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (bgServiceStatus.serviceEnabled) BrandColors.Danger else BrandColors.Primary
                        ),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("bg_manual_toggle_btn")
                    ) {
                        Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (bgServiceStatus.serviceEnabled) "Matikan Layanan" else "Jalankan Layanan")
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("bg_battery_settings_btn")
                ) {
                    Icon(Icons.Filled.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (bgServiceStatus.isBatteryOptimizationIgnored) "Penghemat Baterai: Tidak Dibatasi"
                        else "Atur Penghemat Baterai Aplikasi"
                    )
                }
            }
        }

        item {
            DaruttahsinCard {
                CardHeaderRow("Ubah Sandi Akun")
                OutlinedTextField(
                    value = oldPass,
                    onValueChange = { oldPass = it },
                    label = { Text("Sandi Lama") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("akun_old_pass")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("Sandi Baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("akun_new_pass")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPass,
                    onValueChange = { confirmPass = it },
                    label = { Text("Konfirmasi Sandi Baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("akun_confirm_pass")
                )
                if (passError.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(passError, style = MaterialTheme.typography.bodySmall, color = BrandColors.Danger)
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        val err = onChangeSelfPassword(oldPass, newPass, confirmPass)
                        if (err != null) {
                            passError = err
                        } else {
                            passError = ""
                            oldPass = ""
                            newPass = ""
                            confirmPass = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("akun_save_pass_btn")
                ) {
                    Text("Simpan Sandi Baru")
                }
            }
        }

        if (isAdmin) {
            item {
                DaruttahsinCard {
                    CardHeaderRow(
                        title = "Kelola Semua Akun Pengguna",
                        trailing = {
                            Button(
                                onClick = {
                                    editingAccount = null
                                    showUserDialog = true
                                },
                                modifier = Modifier.testTag("add_user_account_btn")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Akun")
                            }
                        }
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Cari nama atau username...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("akun_search_input")
                    )
                }
            }

            items(accounts, key = { it.username }) { acc ->
                val revealed = acc.username in revealedPasswords
                val linkedName = bundle.students[acc.studentId]?.name
                DaruttahsinCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarCircle(
                            name = acc.name.ifBlank { acc.username },
                            photoUrl = bundle.userPhotos[acc.username],
                            size = 44.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(acc.name.ifBlank { acc.username }, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "@${acc.username} · ${if (acc.role == "admin") "Admin" else "Wali (${linkedName ?: acc.studentId})"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandColors.InkSoft
                            )
                            Text(
                                text = "Sandi: ${if (revealed) acc.password else "••••••"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandColors.Primary
                            )
                        }
                        IconButton(onClick = {
                            revealedPasswords = if (revealed) revealedPasswords - acc.username else revealedPasswords + acc.username
                        }) {
                            Icon(if (revealed) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = "Tampilkan sandi")
                        }
                        IconButton(onClick = {
                            editingAccount = acc
                            showUserDialog = true
                        }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit akun", tint = BrandColors.Primary)
                        }
                        if (acc.username != user.username) {
                            IconButton(onClick = { deleteAccountTarget = acc }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus akun", tint = BrandColors.Danger)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUserDialog) {
        UserAccountDialog(
            editing = editingAccount,
            existingPhoto = editingAccount?.let { bundle.userPhotos[it.username] },
            bundle = bundle,
            onDismiss = { showUserDialog = false },
            onSave = onSaveUserAccount
        )
    }

    deleteAccountTarget?.let { acc ->
        ConfirmActionDialog(
            title = "Hapus Akun Pengguna",
            message = "Yakin ingin menghapus akun @${acc.username}?",
            confirmLabel = "Hapus",
            isDanger = true,
            onConfirm = { onDeleteUserAccount(acc.username) },
            onDismiss = { deleteAccountTarget = null }
        )
    }
}

@Composable
private fun UserAccountDialog(
    editing: UserAccount?,
    existingPhoto: String?,
    bundle: AppDataBundle,
    onDismiss: () -> Unit,
    onSave: (String?, String, String, String, String, String, String?) -> String?
) {
    val context = LocalContext.current
    val students = remember(bundle.students) { bundle.students.values.toList() }
    var username by remember { mutableStateOf(editing?.username.orEmpty()) }
    var name by remember { mutableStateOf(editing?.name.orEmpty()) }
    var role by remember { mutableStateOf(editing?.role ?: "murid") }
    var studentId by remember { mutableStateOf(editing?.studentId ?: students.firstOrNull()?.id.orEmpty()) }
    var password by remember { mutableStateOf(editing?.password.orEmpty()) }
    var photoDataUrl by remember { mutableStateOf(existingPhoto) }
    var errorMsg by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) ImageHelper.cropSquareToDataUrl(context, uri)?.let { photoDataUrl = it }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editing == null) "Tambah Akun Baru" else "Edit Akun @${editing.username}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (editing == null) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Tampilan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                SimpleDropdownField(
                    label = "Peran",
                    selectedText = if (role == "admin") "Ustadz (Admin)" else "Wali Murid",
                    options = listOf("Wali Murid" to "murid", "Ustadz (Admin)" to "admin"),
                    onSelect = { role = it }
                )
                if (role == "murid" && students.isNotEmpty()) {
                    SimpleDropdownField(
                        label = "Santri Terhubung",
                        selectedText = bundle.students[studentId]?.name ?: "Pilih Santri",
                        options = students.map { it.name to it.id },
                        onSelect = { studentId = it }
                    )
                }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (photoDataUrl.isNullOrBlank()) "Pilih Foto Profil" else "Ganti Foto Profil")
                }
                if (errorMsg.isNotBlank()) {
                    Text(errorMsg, style = MaterialTheme.typography.bodySmall, color = BrandColors.Danger)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val err = onSave(editing?.username, username, name, role, studentId, password, photoDataUrl)
                    if (err != null) errorMsg = err else onDismiss()
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
