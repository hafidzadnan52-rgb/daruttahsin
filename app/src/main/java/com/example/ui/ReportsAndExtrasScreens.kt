package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppDataBundle
import com.example.model.FIXED_CLASSES
import com.example.model.OPENROUTER_MODELS
import com.example.model.UserSession
import com.example.model.formatDateIndo
import com.example.model.getActivityDetail
import com.example.model.getActivityLabel
import com.example.model.getAttendanceRecapAllTime
import com.example.model.getAvgProgress
import com.example.model.getOverallQuranProgress
import com.example.model.getSessionsForStudent
import com.example.model.getStudentTargetEvaluation
import com.example.model.getSurahProgressForStudent
import com.example.ui.theme.BrandColors
import com.example.ui.theme.OutfitFontFamily
import com.example.utils.PdfExportHelper
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    bundle: AppDataBundle,
    selectedStudentId: String,
    selectedPeriod: String,
    aiOutput: String,
    aiLoading: Boolean,
    onSaveAiSettings: (String, String) -> Unit,
    onRunAiRequest: (String, String, String, String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val students = remember(bundle.students) { bundle.students.values.toList() }
    val activeStuId = if (bundle.students.containsKey(selectedStudentId)) selectedStudentId
    else students.firstOrNull()?.id.orEmpty()

    var apiKeyInput by remember(bundle.aiSettings.apiKey) { mutableStateOf(bundle.aiSettings.apiKey) }
    var selectedModel by remember(bundle.aiSettings.model) { mutableStateOf(bundle.aiSettings.model) }
    var showKey by remember { mutableStateOf(false) }
    var showConfig by remember { mutableStateOf(false) }
    var customPrompt by remember { mutableStateOf("") }
    var currentStudentId by remember(activeStuId) { mutableStateOf(activeStuId) }
    var currentPeriod by remember(selectedPeriod) { mutableStateOf(selectedPeriod) }
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(activeStuId) {
        if (aiOutput.isBlank() && activeStuId.isNotBlank()) {
            onRunAiRequest(activeStuId, currentPeriod, "rekap", "")
        }
    }

    // Class radar
    val radarStats = remember(bundle.students, bundle.sessions) {
        val list = students.map { s ->
            val ev = getStudentTargetEvaluation(s, bundle.sessions)
            val att = getAttendanceRecapAllTime(s, bundle.sessions)
            val score = (getAvgProgress(s) * 0.5f) + (att.pct * 0.3f) + ((ev?.weekly?.percent ?: 0) * 0.2f)
            Triple(s, ev, att to score)
        }
        val top = list.sortedByDescending { it.third.second }.take(3)
        val attention = list.filter { (s, ev, attScore) ->
            attScore.first.alpa > 0 || s.latestRating <= 3 || (ev != null && ev.weekly.percent < 50)
        }.take(3)
        top to attention
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DaruttahsinCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Asisten Pendidikan AI", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = if (bundle.aiSettings.apiKey.isBlank()) "Mode Analisis Lokal (Offline Ready)"
                            else "Terhubung OpenRouter AI",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (bundle.aiSettings.apiKey.isBlank()) BrandColors.InkSoft else BrandColors.Primary
                        )
                    }
                    OutlinedButton(
                        onClick = { showConfig = !showConfig },
                        modifier = Modifier.testTag("toggle_ai_config_btn")
                    ) {
                        Text(if (showConfig) "Tutup API" else "Atur OpenRouter")
                    }
                }

                AnimatedVisibility(visible = showConfig) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = { apiKeyInput = it },
                            label = { Text("OpenRouter API Key (opsional)") },
                            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showKey = !showKey }) {
                                    Icon(
                                        imageVector = if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = "Tampilkan API Key"
                                    )
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("ai_api_key_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        val modelLabel = OPENROUTER_MODELS.find { it.id == selectedModel }?.label ?: selectedModel
                        SimpleDropdownField(
                            label = "Model AI OpenRouter",
                            selectedText = modelLabel,
                            options = OPENROUTER_MODELS.map { it.label to it.id },
                            onSelect = { selectedModel = it },
                            testTag = "ai_model_dropdown"
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onSaveAiSettings(apiKeyInput, selectedModel) },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_ai_settings_btn")
                        ) {
                            Text("Simpan Konfigurasi AI")
                        }
                    }
                }
            }
        }

        // Class Radar
        item {
            DaruttahsinCard {
                CardHeaderRow("Radar Kelas Santri", "Santri terbaik & santri butuh perhatian")
                val (top, attention) = radarStats
                Text("⭐ Pencapaian Terbaik", style = MaterialTheme.typography.labelLarge, color = BrandColors.Primary)
                Spacer(Modifier.height(6.dp))
                top.forEach { (s, _, attScore) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${s.name} (${s.totalZiyadah} ayat)", style = MaterialTheme.typography.bodyMedium)
                        TagPill("${attScore.first.pct}% hadir", BrandColors.PrimarySoft, BrandColors.Primary)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("⚠️ Perlu Perhatian Ustadz", style = MaterialTheme.typography.labelLarge, color = BrandColors.Gold)
                Spacer(Modifier.height(6.dp))
                if (attention.isEmpty()) {
                    Text("Semua santri berada dalam progres yang baik.", style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                } else {
                    attention.forEach { (s, ev, attScore) ->
                        val reason = buildList {
                            if (attScore.first.alpa > 0) add("${attScore.first.alpa}x alfa")
                            if (s.latestRating <= 3) add("nilai ${s.latestRating}/5")
                            if (ev != null && ev.weekly.percent < 50) add("target pekan ${ev.weekly.percent}%")
                        }.joinToString(", ")
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            TagPill(reason, BrandColors.GoldSoft, BrandColors.Gold)
                        }
                    }
                }
            }
        }

        // Generator & Custom Prompt
        item {
            DaruttahsinCard {
                CardHeaderRow("Analisis & Draf Laporan AI")
                if (students.isNotEmpty()) {
                    val curStuName = bundle.students[currentStudentId]?.name ?: "Pilih Santri"
                    SimpleDropdownField(
                        label = "Pilih Santri",
                        selectedText = curStuName,
                        options = students.map { "${it.name} (${it.studentClass})" to it.id },
                        onSelect = {
                            currentStudentId = it
                            onRunAiRequest(it, currentPeriod, "rekap", "")
                        },
                        testTag = "ai_student_dropdown"
                    )
                    Spacer(Modifier.height(10.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("harian" to "Harian", "mingguan" to "Mingguan", "bulanan" to "Bulanan").forEach { (id, lbl) ->
                        FilterChip(
                            selected = currentPeriod == id,
                            onClick = { currentPeriod = id },
                            label = { Text(lbl) },
                            modifier = Modifier.testTag("ai_period_$id")
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onRunAiRequest(currentStudentId, currentPeriod, "rekap", "") },
                        enabled = !aiLoading && currentStudentId.isNotBlank(),
                        modifier = Modifier.testTag("ai_mode_rekap_btn")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Rekap AI")
                    }
                    OutlinedButton(
                        onClick = { onRunAiRequest(currentStudentId, currentPeriod, "saran_ustadz", "") },
                        enabled = !aiLoading && currentStudentId.isNotBlank(),
                        modifier = Modifier.testTag("ai_mode_saran_btn")
                    ) {
                        Text("Saran Ustadz")
                    }
                    OutlinedButton(
                        onClick = { onRunAiRequest(currentStudentId, currentPeriod, "wa", "") },
                        enabled = !aiLoading && currentStudentId.isNotBlank(),
                        modifier = Modifier.testTag("ai_mode_wa_btn")
                    ) {
                        Text("Draft WA")
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = customPrompt,
                    onValueChange = { customPrompt = it },
                    label = { Text("Tanya AI khusus tentang santri ini...") },
                    modifier = Modifier.fillMaxWidth().testTag("ai_custom_prompt_input"),
                    maxLines = 3
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        if (customPrompt.isNotBlank()) {
                            onRunAiRequest(currentStudentId, currentPeriod, "custom", customPrompt)
                        }
                    },
                    enabled = !aiLoading && customPrompt.isNotBlank() && currentStudentId.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ai_custom_send_btn")
                ) {
                    Text("Kirim Pertanyaan ke AI")
                }

                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandColors.SurfaceAlt.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, BrandColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Hasil Analisis AI", style = MaterialTheme.typography.titleMedium)
                            Row {
                                IconButton(
                                    onClick = { onRunAiRequest(currentStudentId, currentPeriod, "rekap", "") },
                                    modifier = Modifier.testTag("ai_refresh_btn")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Perbarui analisis")
                                }
                                IconButton(
                                    onClick = {
                                        if (aiOutput.isNotBlank()) {
                                            clipboard.setText(AnnotatedString(aiOutput))
                                            onShowToast("Teks hasil AI disalin.")
                                        }
                                    },
                                    modifier = Modifier.testTag("ai_copy_btn")
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Salin hasil AI")
                                }
                            }
                        }
                        if (aiLoading) {
                            Row(
                                modifier = Modifier.padding(vertical = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                Text("Menyusun analisis santri...", style = MaterialTheme.typography.bodyMedium)
                            }
                        } else {
                            Text(
                                text = aiOutput.ifBlank { "Pilih santri lalu tekan Rekap AI untuk mulai." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrandColors.Ink
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    user: UserSession,
    bundle: AppDataBundle,
    classFilter: String,
    onSetClassFilter: (String) -> Unit
) {
    val ranked = remember(bundle.students, classFilter) {
        bundle.students.values
            .filter { classFilter == "all" || it.studentClass == classFilter }
            .sortedByDescending { it.totalZiyadah }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DaruttahsinCard {
                CardHeaderRow(
                    title = "Papan Peringkat Hafalan",
                    subtitle = "Berdasarkan akumulasi ayat ziyadah santri"
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = classFilter == "all",
                        onClick = { onSetClassFilter("all") },
                        label = { Text("Semua Kelas") },
                        modifier = Modifier.testTag("lb_filter_all")
                    )
                    FIXED_CLASSES.forEachIndexed { idx, cls ->
                        FilterChip(
                            selected = classFilter == cls,
                            onClick = { onSetClassFilter(cls) },
                            label = { Text(cls) },
                            modifier = Modifier.testTag("lb_filter_$idx")
                        )
                    }
                }
            }
        }

        itemsIndexed(ranked, key = { _, s -> s.id }) { index, student ->
            val rank = index + 1
            val isMine = user.role == "murid" && student.id == user.studentId
            val quran = getOverallQuranProgress(student.id, bundle.sessions)
            val rankLabel = when (rank) {
                1 -> "🥇"
                2 -> "🥈"
                3 -> "🥉"
                else -> "#$rank"
            }
            val rankBg = when (rank) {
                1 -> Color(0xFFFFF5D6)
                2 -> Color(0xFFF0F2F5)
                3 -> Color(0xFFFFECE0)
                else -> BrandColors.SurfaceAlt
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = if (isMine) BrandColors.PrimarySoft.copy(alpha = 0.55f) else BrandColors.Surface,
                border = BorderStroke(if (isMine) 2.dp else 1.dp, if (isMine) BrandColors.Primary else BrandColors.Border)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = rankBg,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = rankLabel,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (rank <= 3) 20.sp else 15.sp,
                                color = BrandColors.Ink
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(student.name, style = MaterialTheme.typography.titleMedium)
                            if (isMine) {
                                TagPill("Ananda", BrandColors.Primary, Color.White)
                            }
                        }
                        Text(
                            text = "${student.studentClass} · ${student.currentHafalan}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.InkSoft
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${student.totalZiyadah} ayat",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = BrandColors.Primary
                        )
                        Text(
                            text = "${quran.percent}% Qur'an",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.Gold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RekapSiswaScreen(
    bundle: AppDataBundle,
    selectedStudentId: String,
    onSelectStudent: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val students = remember(bundle.students) { bundle.students.values.toList() }
    val activeStu = bundle.students[selectedStudentId] ?: students.firstOrNull()
    var expandSurahs by remember { mutableStateOf(false) }

    if (activeStu == null) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            DaruttahsinCard { Text("Belum ada data santri.") }
        }
        return
    }

    val sessions = remember(activeStu.id, bundle.sessions) { getSessionsForStudent(activeStu.id, bundle.sessions) }
    val allActs = remember(sessions) { sessions.flatMap { s -> s.activities.map { s.date to it } } }
    val avgRating = remember(allActs) {
        if (allActs.isEmpty()) "-"
        else (((allActs.sumOf { it.second.rating }.toFloat() / allActs.size) * 10f).roundToInt() / 10f).toString()
    }
    val quran = remember(activeStu.id, bundle.sessions) { getOverallQuranProgress(activeStu.id, bundle.sessions) }
    val surahItems = remember(activeStu.id, bundle.sessions) { getSurahProgressForStudent(activeStu.id, bundle.sessions) }
    val eval = remember(activeStu, bundle.sessions) { getStudentTargetEvaluation(activeStu, bundle.sessions) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DaruttahsinCard {
                CardHeaderRow(
                    title = "Rekap Pencapaian Siswa",
                    trailing = {
                        Button(
                            onClick = {
                                val file = PdfExportHelper.exportStudentReport(context, activeStu, bundle.sessions)
                                if (file == null) onShowToast("Gagal membuat file PDF.")
                            },
                            modifier = Modifier.testTag("export_student_pdf_btn")
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Unduh Laporan PDF")
                        }
                    }
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    students.forEach { s ->
                        FilterChip(
                            selected = s.id == activeStu.id,
                            onClick = { onSelectStudent(s.id) },
                            label = { Text(s.name) },
                            modifier = Modifier.testTag("rekap_stu_${s.id}")
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMiniCard(
                        value = "${allActs.size}",
                        label = "Total Aktivitas",
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        value = "$avgRating/5",
                        label = "Rata-rata Nilai",
                        modifier = Modifier.weight(1f),
                        valueColor = BrandColors.Gold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMiniCard(
                        value = "${activeStu.totalZiyadah}",
                        label = "Total Ayat Ziyadah",
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        value = activeStu.attendance,
                        label = "Kehadiran",
                        modifier = Modifier.weight(1f),
                        valueColor = BrandColors.Info
                    )
                }
            }
        }

        item {
            DaruttahsinCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(getAvgProgress(activeStu), size = 86.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeStu.name, style = MaterialTheme.typography.titleLarge)
                        Text(activeStu.studentClass, style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${quran.totalMemorized} ayat dihafal · ${quran.selesaiCount}/${quran.totalSurah} surah (${quran.percent}% Al-Qur'an)",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.Primary
                        )
                    }
                }
                if (eval != null) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Target Pekan Ini: ${eval.weekly.achieved}/${eval.weekly.target} ${eval.unitLabel} (${eval.weekly.percent}%)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    DaruttahsinProgressBar(eval.weekly.percent)
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandSurahs = !expandSurahs }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Progres Surah (Juz 30 → Juz 1)", style = MaterialTheme.typography.titleMedium, color = BrandColors.Primary)
                    Icon(
                        imageVector = if (expandSurahs) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = "Buka daftar surah"
                    )
                }
                AnimatedVisibility(visible = expandSurahs) {
                    val activeSurahs = remember(surahItems) {
                        val started = surahItems.filter { it.maxAyat > 0 }
                        if (started.isNotEmpty()) started else surahItems.take(15)
                    }
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeSurahs.forEach { item ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${item.surah.n}. ${item.surah.s} (${item.surah.j})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    Text("${item.maxAyat}/${item.surah.a} (${item.percent}%)", style = MaterialTheme.typography.bodySmall, color = BrandColors.Primary)
                                }
                                Spacer(Modifier.height(4.dp))
                                DaruttahsinProgressBar(item.percent, if (item.status == "selesai") BrandColors.SuccessGreen else BrandColors.Gold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Linimasa Aktivitas", style = MaterialTheme.typography.titleLarge)
        }

        if (sessions.isEmpty()) {
            item {
                DaruttahsinCard {
                    Text("Belum ada riwayat sesi pembelajaran untuk santri ini.", style = MaterialTheme.typography.bodyMedium, color = BrandColors.InkSoft)
                }
            }
        } else {
            items(sessions, key = { it.id }) { ses ->
                DaruttahsinCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(formatDateIndo(ses.date), style = MaterialTheme.typography.titleMedium, color = BrandColors.Primary)
                        TagPill(ses.attendanceStatus.ifBlank { "hadir" }.replaceFirstChar { it.uppercase() })
                    }
                    Spacer(Modifier.height(8.dp))
                    ses.activities.forEachIndexed { idx, act ->
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BrandColors.Border)
                        Text("${getActivityLabel(act.type)}: ${getActivityDetail(act)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StarRatingRow(act.rating)
                            StatusRatingBadge(act.rating)
                        }
                        if (act.notes.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Catatan: ${act.notes}", style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                        }
                        if (act.details.audioUrl.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            AudioPlayChip(act.details.audioUrl)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LaporanBulananScreen(
    bundle: AppDataBundle,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val students = remember(bundle.students) { bundle.students.values.toList() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DaruttahsinCard {
                CardHeaderRow(
                    title = "Laporan Bulanan Santri",
                    subtitle = "Ringkasan pencapaian & persentase Al-Qur'an seluruh santri",
                    trailing = {
                        Button(
                            onClick = {
                                val file = PdfExportHelper.exportAllStudentsReport(context, students, bundle.sessions)
                                if (file == null) onShowToast("Gagal mengekspor laporan PDF.")
                            },
                            modifier = Modifier.testTag("export_all_pdf_btn")
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor Semua PDF")
                        }
                    }
                )
            }
        }

        items(students, key = { it.id }) { s ->
            val quran = getOverallQuranProgress(s.id, bundle.sessions)
            val avg = getAvgProgress(s)
            DaruttahsinCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.name, style = MaterialTheme.typography.titleMedium)
                        Text(s.studentClass, style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                        Spacer(Modifier.height(6.dp))
                        Text("Hafalan saat ini: ${s.currentHafalan}", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TagPill("${s.totalZiyadah} ayat", BrandColors.PrimarySoft, BrandColors.Primary)
                            TagPill("Hadir ${s.attendance}", BrandColors.InfoSoft, BrandColors.Info)
                            TagPill("${quran.percent}% Qur'an", BrandColors.GoldSoft, BrandColors.Gold)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    ProgressRing(avg, size = 68.dp, strokeWidth = 6.dp)
                }
            }
        }
    }
}
