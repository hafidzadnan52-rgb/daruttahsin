package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.AppDataBundle
import com.example.model.FIXED_CLASSES
import com.example.model.HAFALAN_SURAH_ORDER
import com.example.model.HafalanTarget
import com.example.model.MURAJAAH_STATUS_LABELS
import com.example.model.PREDIKAT_LABELS
import com.example.model.Student
import com.example.model.TILAWAH_SURAH_ORDER
import com.example.model.getAyatCount
import com.example.model.getDayAttendanceStatus
import com.example.model.getStudentTargetEvaluation
import com.example.model.getSurahByName
import com.example.ui.theme.BrandColors
import com.example.ui.theme.OutfitFontFamily
import com.example.utils.AudioHelper
import com.example.viewmodel.DaruttahsinViewModel
import com.example.viewmodel.MurajaahRowDraft
import com.example.viewmodel.ZiyadahRowDraft
import com.example.viewmodel.defaultRatingForMurajaahStatus
import com.example.viewmodel.defaultRatingForPredikat
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSantriScreen(
    bundle: AppDataBundle,
    classFilter: String,
    onSetClassFilter: (String) -> Unit,
    onSaveStudent: (String?, String, String, String, String, Int, Int, String, HafalanTarget?) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onSaveBulkTargets: (Map<String, Triple<String, String, Pair<Int, Int>>>) -> Unit
) {
    val students = remember(bundle.students, classFilter) {
        bundle.students.values.filter { classFilter == "all" || it.studentClass == classFilter }
    }
    val draftEdits = remember { mutableStateMapOf<String, Triple<String, String, Pair<String, String>>>() }
    val dirtyStudentIds = remember { mutableStateMapOf<String, Boolean>() }
    LaunchedEffect(bundle.students) {
        val currentIds = bundle.students.keys
        draftEdits.keys.toList().forEach { id ->
            if (id !in currentIds) {
                draftEdits.remove(id)
                dirtyStudentIds.remove(id)
            }
        }
        bundle.students.values.forEach { s ->
            if (dirtyStudentIds[s.id] != true) {
                draftEdits[s.id] = Triple(
                    s.scheduleTime.ifBlank { "sore" },
                    if (s.targetUnit == "baris") "baris" else "ayat",
                    s.dailyTarget.toString() to s.murajaahTarget.toString()
                )
            }
        }
    }

    fun commitSingleTarget(studentId: String, draft: Triple<String, String, Pair<String, String>>) {
        dirtyStudentIds[studentId] = false
        onSaveBulkTargets(
            mapOf(
                studentId to Triple(
                    draft.first,
                    if (draft.second == "baris") "baris" else "ayat",
                    (draft.third.first.toIntOrNull() ?: 0) to (draft.third.second.toIntOrNull() ?: 0)
                )
            )
        )
    }

    fun commitAllTargets() {
        val mapped = draftEdits.mapValues { (_, v) ->
            Triple(
                v.first,
                if (v.second == "baris") "baris" else "ayat",
                (v.third.first.toIntOrNull() ?: 0) to (v.third.second.toIntOrNull() ?: 0)
            )
        }
        dirtyStudentIds.clear()
        onSaveBulkTargets(mapped)
    }

    var editingStudent by remember { mutableStateOf<Student?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<Student?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DaruttahsinCard {
                CardHeaderRow(
                    title = "🎯 Pengaturan Target Harian Siswa",
                    trailing = {
                        Button(
                            onClick = {
                                editingStudent = null
                                showAddDialog = true
                            },
                            shape = RoundedCornerShape(100.dp),
                            modifier = Modifier.testTag("add_student_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Santri")
                        }
                    }
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandColors.SurfaceAlt,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🕌 Jadwal: Sore (Senin & Selasa, 16.00–17.30 • 2x/pekan) | Maghrib (Senin, Selasa & Rabu, Ba'da Maghrib–Isya • 3x/pekan)",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandColors.InkSoft,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (listOf("all" to "Semua Kelas") + FIXED_CLASSES.map { it to it }).forEach { (k, lbl) ->
                        FilterChip(
                            selected = classFilter == k,
                            onClick = { onSetClassFilter(k) },
                            label = { Text(lbl) }
                        )
                    }
                }
                if (students.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { commitAllTargets() },
                        modifier = Modifier.fillMaxWidth().testTag("save_bulk_targets_button"),
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text("💾 Simpan Semua Target Siswa")
                    }
                }
            }
        }

        if (students.isEmpty()) {
            item {
                DaruttahsinCard {
                    Text("Belum ada santri.", color = BrandColors.InkSoft)
                }
            }
        } else {
            items(students, key = { it.id }) { s ->
                val draft = draftEdits[s.id] ?: Triple(
                    s.scheduleTime,
                    s.targetUnit,
                    s.dailyTarget.toString() to s.murajaahTarget.toString()
                )
                val meetings = if (draft.first == "maghrib") 3 else 2
                val tVal = draft.third.first.toIntOrNull() ?: 0
                val unitLbl = if (draft.second == "baris") "baris" else "ayat"

                DaruttahsinCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.name, style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(4.dp))
                            TagPill(s.studentClass)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    editingStudent = s
                                    showAddDialog = true
                                },
                                shape = RoundedCornerShape(100.dp),
                                modifier = Modifier.testTag("edit_student_${s.id}")
                            ) { Text("Detail") }
                            OutlinedButton(
                                onClick = { confirmDelete = s },
                                shape = RoundedCornerShape(100.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandColors.Danger),
                                border = BorderStroke(1.dp, BrandColors.Danger.copy(alpha = 0.4f)),
                                modifier = Modifier.testTag("delete_student_${s.id}")
                            ) { Text("Hapus") }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SimpleDropdownField(
                            label = "Waktu Pengajian",
                            selectedText = if (draft.first == "maghrib") "Maghrib (3x/pekan)" else "Sore (2x/pekan)",
                            options = listOf("Sore (2x/pekan)" to "sore", "Maghrib (3x/pekan)" to "maghrib"),
                            onSelect = { newSched ->
                                val nextDraft = draft.copy(first = newSched)
                                draftEdits[s.id] = nextDraft
                                commitSingleTarget(s.id, nextDraft)
                            },
                            modifier = Modifier.weight(1.3f),
                            testTag = "target_schedule_${s.id}"
                        )
                        SimpleDropdownField(
                            label = "Satuan",
                            selectedText = if (draft.second == "baris") "Baris" else "Ayat",
                            options = listOf("Ayat" to "ayat", "Baris" to "baris"),
                            onSelect = { newUnit ->
                                val nextDraft = draft.copy(second = newUnit)
                                draftEdits[s.id] = nextDraft
                                commitSingleTarget(s.id, nextDraft)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "target_unit_${s.id}"
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = draft.third.first,
                            onValueChange = { v ->
                                dirtyStudentIds[s.id] = true
                                draftEdits[s.id] = draft.copy(third = v to draft.third.second)
                            },
                            label = { Text("Target / Pertemuan") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = draft.third.second,
                            onValueChange = { v ->
                                dirtyStudentIds[s.id] = true
                                draftEdits[s.id] = draft.copy(third = draft.third.first to itOrBlank(v))
                            },
                            label = { Text("Murajaah (Surah)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Akumulasi otomatis → Pekan: ${tVal * meetings} $unitLbl · Bulan: ${tVal * meetings * 4} $unitLbl",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = BrandColors.Primary
                    )
                    Spacer(Modifier.height(10.dp))
                    val isDirty = dirtyStudentIds[s.id] == true
                    OutlinedButton(
                        onClick = { commitSingleTarget(s.id, draft) },
                        shape = RoundedCornerShape(100.dp),
                        border = BorderStroke(1.dp, if (isDirty) BrandColors.Primary else BrandColors.Border),
                        modifier = Modifier.fillMaxWidth().testTag("save_target_${s.id}")
                    ) {
                        Text(
                            if (isDirty) "💾 Simpan Perubahan Target ${s.name}"
                            else "Simpan Target ${s.name}"
                        )
                    }
                }
            }
            item {
                Button(
                    onClick = { commitAllTargets() },
                    modifier = Modifier.fillMaxWidth().testTag("save_bulk_targets_bottom_button"),
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text("💾 Simpan Semua Target Siswa")
                }
            }
        }
    }

    if (showAddDialog) {
        StudentEditDialog(
            initial = editingStudent,
            onDismiss = { showAddDialog = false },
            onSave = { name, cls, sched, unit, daily, mur, wa, ht ->
                editingStudent?.id?.let { dirtyStudentIds[it] = false }
                onSaveStudent(editingStudent?.id, name, cls, sched, unit, daily, mur, wa, ht)
                showAddDialog = false
            }
        )
    }

    confirmDelete?.let { target ->
        ConfirmActionDialog(
            title = "Hapus Santri",
            message = "Yakin ingin menghapus ${target.name} beserta seluruh catatan sesinya?",
            confirmLabel = "Hapus",
            isDanger = true,
            onConfirm = { onDeleteStudent(target.id) },
            onDismiss = { confirmDelete = null }
        )
    }
}

private fun itOrBlank(v: String): String = v

@Composable
private fun StudentEditDialog(
    initial: Student?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int, Int, String, HafalanTarget?) -> Unit
) {
    val key = initial?.id
    var name by remember(key) { mutableStateOf(initial?.name ?: "") }
    var cls by remember(key) { mutableStateOf(initial?.studentClass ?: FIXED_CLASSES[0]) }
    var sched by remember(key) { mutableStateOf(initial?.scheduleTime ?: "sore") }
    var unit by remember(key) { mutableStateOf(if (initial?.targetUnit == "baris") "baris" else "ayat") }
    var daily by remember(key) { mutableStateOf((initial?.dailyTarget ?: 5).toString()) }
    var mur by remember(key) { mutableStateOf((initial?.murajaahTarget ?: 1).toString()) }
    var wa by remember(key) { mutableStateOf(initial?.parentWa ?: "") }
    var fromSurah by remember(key) { mutableStateOf(initial?.hafalanTarget?.fromSurah ?: "") }
    var fromAyat by remember(key) { mutableStateOf((initial?.hafalanTarget?.fromAyat ?: 1).toString()) }
    var toSurah by remember(key) { mutableStateOf(initial?.hafalanTarget?.toSurah ?: "") }
    var toAyat by remember(key) { mutableStateOf((initial?.hafalanTarget?.toAyat ?: 1).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Santri Baru" else "Detail Santri: ${initial.name}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap Santri") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("modal_student_name")
                )
                SimpleDropdownField(
                    label = "Kelas",
                    selectedText = cls,
                    options = FIXED_CLASSES.map { it to it },
                    onSelect = { cls = it }
                )
                SimpleDropdownField(
                    label = "Jadwal Pengajian",
                    selectedText = if (sched == "maghrib") "Maghrib (3x/pekan)" else "Sore (2x/pekan)",
                    options = listOf("Sore (2x/pekan)" to "sore", "Maghrib (3x/pekan)" to "maghrib"),
                    onSelect = { sched = it }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpleDropdownField(
                        label = "Satuan",
                        selectedText = if (unit == "baris") "Baris" else "Ayat",
                        options = listOf("Ayat" to "ayat", "Baris" to "baris"),
                        onSelect = { unit = it },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = daily,
                        onValueChange = { daily = it },
                        label = { Text("Target") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = mur,
                        onValueChange = { mur = it },
                        label = { Text("Target Murajaah") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = wa,
                        onValueChange = { wa = it },
                        label = { Text("No. WA Wali") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text("Target Hafalan Besar (Opsional)", style = MaterialTheme.typography.labelLarge, color = BrandColors.Primary)
                SurahSelectorField(
                    label = "Dari Surah",
                    selectedSurah = fromSurah,
                    surahList = HAFALAN_SURAH_ORDER,
                    onSelectSurah = {
                        fromSurah = it?.s.orEmpty()
                        fromAyat = "1"
                    }
                )
                OutlinedTextField(
                    value = fromAyat,
                    onValueChange = { fromAyat = it },
                    label = { Text("Dari Ayat") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                SurahSelectorField(
                    label = "Sampai Surah",
                    selectedSurah = toSurah,
                    surahList = HAFALAN_SURAH_ORDER,
                    onSelectSurah = {
                        toSurah = it?.s.orEmpty()
                        toAyat = (it?.a ?: 1).toString()
                    }
                )
                OutlinedTextField(
                    value = toAyat,
                    onValueChange = { toAyat = it },
                    label = { Text("Sampai Ayat") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ht = if (fromSurah.isNotBlank() && toSurah.isNotBlank()) {
                        HafalanTarget(fromSurah, fromAyat.toIntOrNull() ?: 1, toSurah, toAyat.toIntOrNull() ?: 1)
                    } else null
                    onSave(name, cls, sched, unit, daily.toIntOrNull() ?: 5, mur.toIntOrNull() ?: 1, wa, ht)
                },
                modifier = Modifier.testTag("modal_student_save")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun AdminInputScreen(
    bundle: AppDataBundle,
    viewModel: DaruttahsinViewModel,
    dailyReportPreview: String
) {
    val context = LocalContext.current
    val studentList = remember(bundle.students) { bundle.students.values.toList() }
    var batchMode by remember { mutableStateOf(false) }
    var selectedStudentId by remember { mutableStateOf(studentList.firstOrNull()?.id.orEmpty()) }
    LaunchedEffect(studentList) {
        if (selectedStudentId.isBlank() || studentList.none { it.id == selectedStudentId }) {
            selectedStudentId = studentList.firstOrNull()?.id.orEmpty()
        }
    }
    var batchTargetGroup by remember { mutableStateOf("all") }
    var dateStr by remember { mutableStateOf(LocalDate.now().toString()) }

    var ziyadahRows by remember { mutableStateOf(listOf(ZiyadahRowDraft())) }
    var murajaahRows by remember { mutableStateOf(listOf(MurajaahRowDraft())) }

    // Audio Recording
    val audioHelper = remember { AudioHelper(context) }
    var isRecording by remember { mutableStateOf(false) }
    var recSeconds by remember { mutableStateOf(0) }
    var recordedAudioUrl by remember { mutableStateOf("") }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            if (audioHelper.startRecording()) {
                isRecording = true
                recSeconds = 0
            } else {
                viewModel.showToast("Gagal memulai rekaman audio.", isError = true)
            }
        } else {
            viewModel.showToast("Izin mikrofon diperlukan untuk merekam setoran.", isError = true)
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000L)
            recSeconds++
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            if (isRecording) audioHelper.stopRecording()
            audioHelper.stopPlayback()
        }
    }

    // Tilawah state
    var tilawahSurah by remember { mutableStateOf("") }
    var tilawahAyatFrom by remember { mutableStateOf("1") }
    var tilawahAyatTo by remember { mutableStateOf("1") }
    var tilawahJuz by remember { mutableStateOf("") }
    var tilawahHalaman by remember { mutableStateOf("") }
    var tilawahRating by remember { mutableStateOf<Int?>(null) }
    var tilawahNotes by remember { mutableStateOf("") }

    // Tahsin state
    var tahsinExpanded by remember { mutableStateOf(false) }
    var tahsinSubType by remember { mutableStateOf("iqra") }
    var iqraLevel by remember { mutableStateOf("") }
    var iqraPages by remember { mutableStateOf("") }
    var talaqqiSurah by remember { mutableStateOf("") }
    var talaqqiAyatFrom by remember { mutableStateOf("1") }
    var talaqqiAyatTo by remember { mutableStateOf("1") }
    var tahsinRating by remember { mutableStateOf<Int?>(null) }
    var tahsinNotes by remember { mutableStateOf("") }

    // Materi state
    var materiExpanded by remember { mutableStateOf(false) }
    var materiSubType by remember { mutableStateOf("fiqih") }
    var materiTitle by remember { mutableStateOf("") }
    var materiRating by remember { mutableStateOf<Int?>(null) }
    var materiNotes by remember { mutableStateOf("") }

    val ratingOptions = remember {
        listOf(
            "-- Lewati bagian ini --" to null,
            "5 - Sangat Baik" to 5,
            "4 - Baik" to 4,
            "3 - Cukup" to 3,
            "2 - Perlu Bimbingan" to 2,
            "1 - Belum Menguasai" to 1
        )
    }

    val selectedStudent = bundle.students[selectedStudentId]
    val eval = remember(selectedStudent, bundle.sessions, dateStr) {
        getStudentTargetEvaluation(selectedStudent, bundle.sessions, dateStr)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DaruttahsinCard {
                CardHeaderRow(
                    title = "Input Pembelajaran",
                    subtitle = "Presensi otomatis terisi Hadir saat pencapaian disimpan"
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandColors.PrimarySoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Mode Input Pencapaian", style = MaterialTheme.typography.labelLarge, color = BrandColors.Primary)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !batchMode,
                                onClick = { batchMode = false },
                                label = { Text("👤 Per Santri") },
                                modifier = Modifier.testTag("mode_single_button")
                            )
                            FilterChip(
                                selected = batchMode,
                                onClick = { batchMode = true },
                                label = { Text("👥 Satu untuk Semua") },
                                modifier = Modifier.testTag("mode_batch_button")
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (!batchMode) {
                    val stuOpts = studentList.map { "${it.name} (${it.studentClass})" to it.id }
                    SimpleDropdownField(
                        label = "Santri",
                        selectedText = selectedStudent?.let { "${it.name} (${it.studentClass})" } ?: "-- Pilih Santri --",
                        options = stuOpts,
                        onSelect = { selectedStudentId = it },
                        testTag = "input_student_dropdown"
                    )
                } else {
                    val batchOpts = listOf("🌟 Semua Santri (${studentList.size} santri)" to "all") +
                        FIXED_CLASSES.map { c ->
                            val cnt = studentList.count { it.studentClass == c }
                            "Kelas $c ($cnt santri)" to "class:$c"
                        }
                    SimpleDropdownField(
                        label = "Target Penerima (Satu untuk Semua)",
                        selectedText = batchOpts.find { it.second == batchTargetGroup }?.first ?: "Semua Santri",
                        options = batchOpts,
                        onSelect = { batchTargetGroup = it },
                        testTag = "input_batch_dropdown"
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = dateStr,
                    onValueChange = { dateStr = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_date_field")
                )
            }
        }

        // Ziyadah Card
        item {
            DaruttahsinCard {
                CardHeaderRow(title = "📖 Ziyadah — Hafalan Baru (An-Nas → Al-Fatihah)")
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ziyadahRows.forEachIndexed { idx, row ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = BrandColors.SurfaceAlt.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, BrandColors.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Surah Ziyadah #${idx + 1}", style = MaterialTheme.typography.labelLarge, color = BrandColors.Primary)
                                    if (idx > 0) {
                                        TextButton(onClick = {
                                            ziyadahRows = ziyadahRows.filterIndexed { i, _ -> i != idx }
                                        }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus baris", tint = BrandColors.Danger)
                                        }
                                    }
                                }
                                SurahSelectorField(
                                    label = "Surah",
                                    selectedSurah = row.surah,
                                    surahList = HAFALAN_SURAH_ORDER,
                                    onSelectSurah = { sur ->
                                        ziyadahRows = ziyadahRows.toMutableList().also {
                                            it[idx] = if (sur != null) {
                                                row.copy(
                                                    surah = sur.s,
                                                    ayatFrom = 1,
                                                    ayatTo = 1,
                                                    rating = row.rating ?: defaultRatingForPredikat(row.predikat)
                                                )
                                            } else {
                                                row.copy(surah = "", ayatFrom = 1, ayatTo = 1, rating = null)
                                            }
                                        }
                                    }
                                )
                                val maxA = getSurahByName(row.surah)?.a ?: 0
                                if (maxA > 0) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = row.ayatFrom.toString(),
                                            onValueChange = { v ->
                                                val n = v.toIntOrNull()?.coerceIn(1, maxA) ?: 1
                                                ziyadahRows = ziyadahRows.toMutableList().also { it[idx] = row.copy(ayatFrom = n) }
                                            },
                                            label = { Text("Dari Ayat (1..$maxA)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = row.ayatTo.toString(),
                                            onValueChange = { v ->
                                                val n = v.toIntOrNull()?.coerceIn(1, maxA) ?: 1
                                                ziyadahRows = ziyadahRows.toMutableList().also { it[idx] = row.copy(ayatTo = n) }
                                            },
                                            label = { Text("Sampai Ayat") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    val ayatCnt = getAyatCount("${minOf(row.ayatFrom, row.ayatTo)}-${maxOf(row.ayatFrom, row.ayatTo)}")
                                    Text(
                                        text = "Terhitung: $ayatCnt ayat (${row.surah})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrandColors.Primary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = row.baris,
                                        onValueChange = { v ->
                                            ziyadahRows = ziyadahRows.toMutableList().also { it[idx] = row.copy(baris = v) }
                                        },
                                        label = { Text("Jumlah Baris") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                    SimpleDropdownField(
                                        label = "Predikat",
                                        selectedText = PREDIKAT_LABELS[row.predikat] ?: "Mumtaz",
                                        options = PREDIKAT_LABELS.entries.map { it.value to it.key },
                                        onSelect = { p ->
                                            ziyadahRows = ziyadahRows.toMutableList().also {
                                                it[idx] = row.copy(predikat = p, rating = defaultRatingForPredikat(p))
                                            }
                                        },
                                        modifier = Modifier.weight(1.3f)
                                    )
                                }
                                val effectiveZRating = row.rating ?: if (row.surah.isNotBlank()) defaultRatingForPredikat(row.predikat) else null
                                SimpleDropdownField(
                                    label = "Penilaian Ziyadah",
                                    selectedText = ratingOptions.find { it.second == effectiveZRating }?.first ?: "-- Lewati bagian ini --",
                                    options = ratingOptions,
                                    onSelect = { r ->
                                        ziyadahRows = ziyadahRows.toMutableList().also { it[idx] = row.copy(rating = r) }
                                    }
                                )
                                OutlinedTextField(
                                    value = row.notes,
                                    onValueChange = { v ->
                                        ziyadahRows = ziyadahRows.toMutableList().also { it[idx] = row.copy(notes = v) }
                                    },
                                    label = { Text("Catatan Ziyadah") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { ziyadahRows = ziyadahRows + ZiyadahRowDraft() },
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.testTag("add_ziyadah_row_button")
                    ) {
                        Text("+ Tambah Surah Ziyadah")
                    }

                    if (!batchMode) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Rekaman Suara Setoran (opsional)", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (!isRecording) {
                                    OutlinedButton(
                                        onClick = {
                                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                if (audioHelper.startRecording()) {
                                                    isRecording = true
                                                    recSeconds = 0
                                                } else {
                                                    viewModel.showToast("Gagal membuka mikrofon.", isError = true)
                                                }
                                            } else {
                                                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        },
                                        shape = RoundedCornerShape(100.dp),
                                        modifier = Modifier.testTag("start_record_button")
                                    ) {
                                        Icon(Icons.Filled.Mic, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Mulai Rekam")
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            isRecording = false
                                            val url = audioHelper.stopRecording()
                                            if (!url.isNullOrBlank()) {
                                                recordedAudioUrl = url
                                                viewModel.showToast("Rekaman suara setoran siap dilampirkan.")
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Danger),
                                        shape = RoundedCornerShape(100.dp),
                                        modifier = Modifier.testTag("stop_record_button")
                                    ) {
                                        Icon(Icons.Filled.Stop, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Berhenti (${recSeconds / 60}:${(recSeconds % 60).toString().padStart(2, '0')})")
                                    }
                                }
                                if (recordedAudioUrl.isNotBlank()) {
                                    AudioPlayChip(recordedAudioUrl)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Murajaah Card
        item {
            DaruttahsinCard {
                CardHeaderRow(title = "🔁 Murajaah — Ulang Hafalan (An-Nas → Al-Fatihah)")
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    murajaahRows.forEachIndexed { idx, row ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = BrandColors.SurfaceAlt.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, BrandColors.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Surah Murajaah #${idx + 1}", style = MaterialTheme.typography.labelLarge, color = BrandColors.Gold)
                                    if (idx > 0) {
                                        TextButton(onClick = {
                                            murajaahRows = murajaahRows.filterIndexed { i, _ -> i != idx }
                                        }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus baris", tint = BrandColors.Danger)
                                        }
                                    }
                                }
                                SurahSelectorField(
                                    label = "Dari Surah",
                                    selectedSurah = row.surah,
                                    surahList = HAFALAN_SURAH_ORDER,
                                    onSelectSurah = { sur ->
                                        murajaahRows = murajaahRows.toMutableList().also {
                                            it[idx] = if (sur != null) {
                                                row.copy(
                                                    surah = sur.s,
                                                    ayatFrom = 1,
                                                    ayatTo = sur.a,
                                                    rating = row.rating ?: defaultRatingForMurajaahStatus(row.status)
                                                )
                                            } else {
                                                row.copy(surah = "", toSurah = "", ayatFrom = 1, ayatTo = 1, rating = null)
                                            }
                                        }
                                    },
                                    testTag = "murajaah_from_surah_$idx"
                                )
                                val fromSurahInfo = getSurahByName(row.surah)
                                if (fromSurahInfo != null) {
                                    SurahSelectorField(
                                        label = "Sampai Surah (Opsional — misal Al-Ikhlas)",
                                        selectedSurah = row.toSurah,
                                        surahList = HAFALAN_SURAH_ORDER,
                                        onSelectSurah = { sur ->
                                            murajaahRows = murajaahRows.toMutableList().also {
                                                it[idx] = row.copy(
                                                    toSurah = sur?.s.orEmpty(),
                                                    rating = row.rating ?: defaultRatingForMurajaahStatus(row.status)
                                                )
                                            }
                                        },
                                        testTag = "murajaah_to_surah_$idx"
                                    )
                                }
                                val toSurahInfo = getSurahByName(row.toSurah)
                                val isSurahRange = fromSurahInfo != null && toSurahInfo != null && row.toSurah != row.surah
                                if (isSurahRange) {
                                    val totalSurahRange = abs(fromSurahInfo!!.n - toSurahInfo!!.n) + 1
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = BrandColors.PrimarySoft,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "✅ Terdata otomatis: $totalSurahRange surah (${row.surah} → ${row.toSurah})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = BrandColors.Primary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                                val maxA = fromSurahInfo?.a ?: 0
                                if (maxA > 0 && !isSurahRange) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = row.ayatFrom.toString(),
                                            onValueChange = { v ->
                                                val n = v.toIntOrNull()?.coerceIn(1, maxA) ?: 1
                                                murajaahRows = murajaahRows.toMutableList().also { it[idx] = row.copy(ayatFrom = n) }
                                            },
                                            label = { Text("Dari Ayat") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = row.ayatTo.toString(),
                                            onValueChange = { v ->
                                                val n = v.toIntOrNull()?.coerceIn(1, maxA) ?: 1
                                                murajaahRows = murajaahRows.toMutableList().also { it[idx] = row.copy(ayatTo = n) }
                                            },
                                            label = { Text("Sampai Ayat") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                val effectiveMRating = row.rating ?: if (row.surah.isNotBlank()) defaultRatingForMurajaahStatus(row.status) else null
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SimpleDropdownField(
                                        label = "Kelancaran",
                                        selectedText = MURAJAAH_STATUS_LABELS[row.status] ?: "Lancar",
                                        options = MURAJAAH_STATUS_LABELS.entries.map { it.value to it.key },
                                        onSelect = { st ->
                                            murajaahRows = murajaahRows.toMutableList().also {
                                                it[idx] = row.copy(status = st, rating = defaultRatingForMurajaahStatus(st))
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    SimpleDropdownField(
                                        label = "Penilaian",
                                        selectedText = ratingOptions.find { it.second == effectiveMRating }?.first ?: "-- Lewati --",
                                        options = ratingOptions,
                                        onSelect = { r ->
                                            murajaahRows = murajaahRows.toMutableList().also { it[idx] = row.copy(rating = r) }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = row.notes,
                                    onValueChange = { v ->
                                        murajaahRows = murajaahRows.toMutableList().also { it[idx] = row.copy(notes = v) }
                                    },
                                    label = { Text("Catatan Murajaah") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { murajaahRows = murajaahRows + MurajaahRowDraft() },
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.testTag("add_murajaah_row_button")
                    ) {
                        Text("+ Tambah Surah Murajaah")
                    }
                }
            }
        }

        // Tilawah Card
        item {
            DaruttahsinCard {
                CardHeaderRow(title = "📄 Tilawah (Al-Baqarah → An-Nas)")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SurahSelectorField(
                        label = "Surah Tilawah",
                        selectedSurah = tilawahSurah,
                        surahList = TILAWAH_SURAH_ORDER,
                        onSelectSurah = {
                            tilawahSurah = it?.s.orEmpty()
                            tilawahAyatFrom = "1"
                            tilawahAyatTo = (it?.a ?: 1).toString()
                            if (it != null && tilawahRating == null) tilawahRating = 4
                        }
                    )
                    if (tilawahSurah.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = tilawahAyatFrom,
                                onValueChange = { tilawahAyatFrom = it },
                                label = { Text("Dari Ayat") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = tilawahAyatTo,
                                onValueChange = { tilawahAyatTo = it },
                                label = { Text("Sampai Ayat") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tilawahJuz,
                            onValueChange = {
                                tilawahJuz = it
                                if (it.isNotBlank() && tilawahRating == null) tilawahRating = 4
                            },
                            label = { Text("Juz (1-30)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = tilawahHalaman,
                            onValueChange = {
                                tilawahHalaman = it
                                if (it.isNotBlank() && tilawahRating == null) tilawahRating = 4
                            },
                            label = { Text("Halaman") },
                            placeholder = { Text("24-25") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    SimpleDropdownField(
                        label = "Penilaian Tilawah",
                        selectedText = ratingOptions.find { it.second == tilawahRating }?.first ?: "-- Lewati bagian ini --",
                        options = ratingOptions,
                        onSelect = { tilawahRating = it }
                    )
                    OutlinedTextField(
                        value = tilawahNotes,
                        onValueChange = { tilawahNotes = it },
                        label = { Text("Catatan Tilawah") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Tahsin Expandable Card
        item {
            DaruttahsinCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { tahsinExpanded = !tahsinExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📗 Tahsin / Iqro' (Perbaikan Bacaan)", style = MaterialTheme.typography.titleMedium)
                    Icon(if (tahsinExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null)
                }
                AnimatedVisibility(visible = tahsinExpanded) {
                    Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SimpleDropdownField(
                            label = "Jenis Tahsin",
                            selectedText = if (tahsinSubType == "iqra") "Iqra'" else "Talaqqi (Al-Qur'an)",
                            options = listOf("Iqra'" to "iqra", "Talaqqi (Al-Qur'an)" to "talaqqi"),
                            onSelect = { tahsinSubType = it }
                        )
                        if (tahsinSubType == "iqra") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = iqraLevel,
                                    onValueChange = {
                                        iqraLevel = it
                                        if (it.isNotBlank() && tahsinRating == null) tahsinRating = 4
                                    },
                                    label = { Text("Jilid Iqra'") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = iqraPages,
                                    onValueChange = {
                                        iqraPages = it
                                        if (it.isNotBlank() && tahsinRating == null) tahsinRating = 4
                                    },
                                    label = { Text("Halaman") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            SurahSelectorField(
                                label = "Surah Talaqqi",
                                selectedSurah = talaqqiSurah,
                                surahList = TILAWAH_SURAH_ORDER,
                                onSelectSurah = {
                                    talaqqiSurah = it?.s.orEmpty()
                                    talaqqiAyatFrom = "1"
                                    talaqqiAyatTo = (it?.a ?: 1).toString()
                                    if (it != null && tahsinRating == null) tahsinRating = 4
                                }
                            )
                            if (talaqqiSurah.isNotBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = talaqqiAyatFrom,
                                        onValueChange = { talaqqiAyatFrom = it },
                                        label = { Text("Dari Ayat") },
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = talaqqiAyatTo,
                                        onValueChange = { talaqqiAyatTo = it },
                                        label = { Text("Sampai Ayat") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        SimpleDropdownField(
                            label = "Penilaian Tahsin",
                            selectedText = ratingOptions.find { it.second == tahsinRating }?.first ?: "-- Lewati bagian ini --",
                            options = ratingOptions,
                            onSelect = { tahsinRating = it }
                        )
                        OutlinedTextField(
                            value = tahsinNotes,
                            onValueChange = { tahsinNotes = it },
                            label = { Text("Catatan Tajwid") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Materi Expandable Card
        item {
            DaruttahsinCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { materiExpanded = !materiExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📝 Materi Tambahan (Fiqih / Tajwid)", style = MaterialTheme.typography.titleMedium)
                    Icon(if (materiExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null)
                }
                AnimatedVisibility(visible = materiExpanded) {
                    Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SimpleDropdownField(
                            label = "Jenis Materi",
                            selectedText = if (materiSubType == "fiqih") "Fiqih" else "Tajwid",
                            options = listOf("Fiqih" to "fiqih", "Tajwid" to "tajwid"),
                            onSelect = { materiSubType = it }
                        )
                        OutlinedTextField(
                            value = materiTitle,
                            onValueChange = {
                                materiTitle = it
                                if (it.isNotBlank() && materiRating == null) materiRating = 4
                            },
                            label = { Text("Judul Materi") },
                            placeholder = { Text("Mad Thabi'i / Tata Cara Wudhu") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        SimpleDropdownField(
                            label = "Penilaian Materi",
                            selectedText = ratingOptions.find { it.second == materiRating }?.first ?: "-- Lewati bagian ini --",
                            options = ratingOptions,
                            onSelect = { materiRating = it }
                        )
                        OutlinedTextField(
                            value = materiNotes,
                            onValueChange = { materiNotes = it },
                            label = { Text("Catatan Materi") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Submit Button
        item {
            Button(
                onClick = {
                    viewModel.submitLearningActivities(
                        batchMode = batchMode,
                        singleStudentId = selectedStudentId,
                        batchTargetGroup = batchTargetGroup,
                        dateStr = dateStr,
                        ziyadahRows = ziyadahRows,
                        audioUrl = recordedAudioUrl,
                        murajaahRows = murajaahRows,
                        tilawahSurah = tilawahSurah,
                        tilawahAyatFrom = tilawahAyatFrom.toIntOrNull() ?: 1,
                        tilawahAyatTo = tilawahAyatTo.toIntOrNull() ?: 1,
                        tilawahJuz = tilawahJuz,
                        tilawahHalaman = tilawahHalaman,
                        tilawahRating = tilawahRating,
                        tilawahNotes = tilawahNotes,
                        tahsinSubType = tahsinSubType,
                        iqraLevel = iqraLevel,
                        iqraPages = iqraPages,
                        talaqqiSurah = talaqqiSurah,
                        talaqqiAyatFrom = talaqqiAyatFrom.toIntOrNull() ?: 1,
                        talaqqiAyatTo = talaqqiAyatTo.toIntOrNull() ?: 1,
                        tahsinRating = tahsinRating,
                        tahsinNotes = tahsinNotes,
                        materiSubType = materiSubType,
                        materiTitle = materiTitle,
                        materiRating = materiRating,
                        materiNotes = materiNotes
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_learning_button"),
                shape = RoundedCornerShape(100.dp)
            ) {
                Text(
                    if (batchMode) "Simpan untuk Semua Target Santri & Auto-Hadir"
                    else "Simpan Pencapaian & Auto-Hadir"
                )
            }
        }

        if (!batchMode && selectedStudent != null && eval != null) {
            item {
                DaruttahsinCard {
                    CardHeaderRow(title = "Target & Laporan Hari Ini — ${selectedStudent.name}")
                    Text(
                        text = "Murajaah Hari Ini: ${eval.murajaah.achieved}/${eval.murajaah.target} surah",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandColors.Gold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Target Ziyadah: ${eval.daily.achieved}/${eval.daily.target} ${eval.unitLabel} (Pekan: ${eval.weekly.achieved}/${eval.weekly.target})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandColors.Primary
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.buildDailyReportPreview(selectedStudent.id, dateStr) },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Gold),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.testTag("build_daily_report_button")
                    ) {
                        Text("Buat Laporan Harian")
                    }
                    if (dailyReportPreview.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandColors.SurfaceAlt,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = dailyReportPreview,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPresensiScreen(
    bundle: AppDataBundle,
    onSavePresensi: (String, Map<String, Triple<String, String, String>>) -> Unit
) {
    var dateStr by remember { mutableStateOf(LocalDate.now().toString()) }
    val students = remember(bundle.students) { bundle.students.values.toList() }
    val drafts = remember { mutableStateMapOf<String, Triple<String, String, String>>() }

    LaunchedEffect(bundle.sessions, bundle.students, dateStr) {
        students.forEach { s ->
            val ses = bundle.sessions.find { it.studentId == s.id && it.date == dateStr }
            val dayStatus = getDayAttendanceStatus(s, bundle.sessions, dateStr)
            val initStatus = if (dayStatus.status in listOf("hadir", "izin", "sakit", "alpa")) dayStatus.status else ""
            drafts[s.id] = Triple(initStatus, ses?.checkIn.orEmpty(), ses?.checkOut.orEmpty())
        }
    }

    val statusOptions = listOf(
        "-" to "",
        "Hadir" to "hadir",
        "Izin" to "izin",
        "Sakit" to "sakit",
        "Alfa" to "alpa"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DaruttahsinCard {
                CardHeaderRow(
                    title = "Presensi Kehadiran",
                    subtitle = "Hadir otomatis bila ada pencapaian; hari jadwal tanpa input otomatis Alfa"
                )
                OutlinedTextField(
                    value = dateStr,
                    onValueChange = { dateStr = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("presensi_date_field")
                )
                if (students.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onSavePresensi(dateStr, drafts.toMap()) },
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.fillMaxWidth().testTag("save_presensi_button")
                    ) {
                        Text("Simpan Presensi")
                    }
                }
            }
        }

        if (students.isEmpty()) {
            item {
                DaruttahsinCard { Text("Belum ada santri", color = BrandColors.InkSoft) }
            }
        } else {
            items(students, key = { it.id }) { s ->
                val dayStatus = getDayAttendanceStatus(s, bundle.sessions, dateStr)
                val cur = drafts[s.id] ?: Triple("", "", "")
                DaruttahsinCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.name, style = MaterialTheme.typography.titleMedium)
                        if (dayStatus.auto) {
                            TagPill("Otomatis Alfa", bg = BrandColors.DangerSoft, fg = BrandColors.Danger)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    SimpleDropdownField(
                        label = "Status Kehadiran",
                        selectedText = statusOptions.find { it.second == cur.first }?.first ?: "-",
                        options = statusOptions,
                        onSelect = { drafts[s.id] = cur.copy(first = it) },
                        testTag = "presensi_status_${s.id}"
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cur.second,
                            onValueChange = { drafts[s.id] = cur.copy(second = it) },
                            label = { Text("Jam Datang") },
                            placeholder = { Text("16:00") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = cur.third,
                            onValueChange = { drafts[s.id] = cur.copy(third = it) },
                            label = { Text("Jam Pulang") },
                            placeholder = { Text("17:30") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
