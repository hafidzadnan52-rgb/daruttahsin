package com.example.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Announcement
import com.example.model.AppDataBundle
import com.example.model.PaymentRecord
import com.example.model.UserSession
import com.example.model.formatDateIndo
import com.example.model.formatMonthLabelIndo
import com.example.ui.theme.BrandColors
import com.example.utils.ImageHelper
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun PengumumanScreen(
    user: UserSession,
    bundle: AppDataBundle,
    onAddAnnouncement: (String, String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit
) {
    val isAdmin = user.role == "admin"
    val context = LocalContext.current
    var caption by remember { mutableStateOf("") }
    var imageDataUrl by remember { mutableStateOf("") }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var previewAnnouncement by remember { mutableStateOf<Announcement?>(null) }
    var deleteTarget by remember { mutableStateOf<Announcement?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            ImageHelper.compressUriToDataUrl(context, uri)?.let { imageDataUrl = it }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val uri = pendingCameraUri
        if (ok && uri != null) {
            ImageHelper.compressUriToDataUrl(context, uri)?.let { imageDataUrl = it }
        }
    }

    val photoAnnouncements = remember(bundle.announcements) {
        bundle.announcements.filter { it.imageUrl.isNotBlank() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isAdmin) {
            item {
                DaruttahsinCard {
                    CardHeaderRow("Buat Pengumuman & Galeri Kegiatan")
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text("Tulis info atau keterangan kegiatan...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("announcement_caption_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                galleryPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("announcement_pick_gallery")
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Galeri")
                        }
                        OutlinedButton(
                            onClick = {
                                val uri = ImageHelper.createTempCameraUri(context)
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("announcement_take_photo")
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Kamera")
                        }
                    }
                    if (imageDataUrl.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        DataUriImage(
                            url = imageDataUrl,
                            contentDescription = "Pratinjau foto pengumuman",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        TextButton(onClick = { imageDataUrl = "" }) {
                            Text("Hapus Foto", color = BrandColors.Danger)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onAddAnnouncement(caption, imageDataUrl)
                            if (caption.isNotBlank()) {
                                caption = ""
                                imageDataUrl = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_announcement_btn")
                    ) {
                        Text("Kirim Pengumuman")
                    }
                }
            }
        }

        if (photoAnnouncements.isNotEmpty()) {
            item {
                DaruttahsinCard {
                    CardHeaderRow("Galeri Foto Mengaji", "Ketuk foto untuk memperbesar")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(photoAnnouncements, key = { "gal_${it.id}" }) { ann ->
                            Column(
                                modifier = Modifier
                                    .width(150.dp)
                                    .clickable { previewAnnouncement = ann }
                            ) {
                                DataUriImage(
                                    url = ann.imageUrl,
                                    contentDescription = ann.message,
                                    modifier = Modifier
                                        .size(150.dp, 115.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = formatDateIndo(ann.date),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandColors.InkSoft,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Daftar Info & Pengumuman", style = MaterialTheme.typography.titleLarge)
        }

        if (bundle.announcements.isEmpty()) {
            item {
                DaruttahsinCard {
                    Text("Belum ada pengumuman.", style = MaterialTheme.typography.bodyMedium, color = BrandColors.InkSoft)
                }
            }
        } else {
            items(bundle.announcements, key = { it.id }) { ann ->
                DaruttahsinCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ann.author, style = MaterialTheme.typography.titleMedium, color = BrandColors.Primary)
                            Text(formatDateIndo(ann.date), style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                        }
                        if (isAdmin) {
                            IconButton(
                                onClick = { deleteTarget = ann },
                                modifier = Modifier.testTag("delete_announcement_${ann.id}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus pengumuman", tint = BrandColors.Danger)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(ann.message, style = MaterialTheme.typography.bodyMedium)
                    if (ann.imageUrl.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        DataUriImage(
                            url = ann.imageUrl,
                            contentDescription = ann.message,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { previewAnnouncement = ann }
                        )
                    }
                }
            }
        }
    }

    previewAnnouncement?.let { ann ->
        FullImagePreviewDialog(
            title = "Foto Kegiatan · ${formatDateIndo(ann.date)}",
            imageUrl = ann.imageUrl,
            caption = ann.message,
            onDismiss = { previewAnnouncement = null }
        )
    }

    deleteTarget?.let { ann ->
        ConfirmActionDialog(
            title = "Hapus Pengumuman",
            message = "Hapus pengumuman dari ${ann.author}?",
            confirmLabel = "Hapus",
            isDanger = true,
            onConfirm = { onDeleteAnnouncement(ann.id) },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun ChatForumScreen(
    user: UserSession,
    bundle: AppDataBundle,
    onSendMessage: (String, String) -> Unit
) {
    val categories = listOf("Chat / Tanya", "Saran & Masukan", "Izin / Kabar")
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    var messageInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        DaruttahsinCard(modifier = Modifier.weight(1f)) {
            CardHeaderRow("Forum Chat & Masukan", "Komunikasi dua arah Ustadz & Wali Murid")
            if (bundle.chats.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Belum ada pesan. Mulai percakapan di bawah!", color = BrandColors.InkSoft)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(bundle.chats, key = { it.id }) { msg ->
                        val isMine = msg.role == user.role
                        val isFromAdmin = msg.role == "admin"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = when {
                                    isMine -> BrandColors.Primary
                                    isFromAdmin -> BrandColors.GoldSoft
                                    else -> BrandColors.SurfaceAlt
                                },
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = buildString {
                                                append(msg.senderName.ifBlank { "Pengguna" })
                                                if (msg.studentName.isNotBlank()) append(" (${msg.studentName})")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isMine) Color.White.copy(alpha = 0.9f) else BrandColors.Primary
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    TagPill(
                                        text = msg.category,
                                        bg = if (isMine) Color.White.copy(alpha = 0.2f) else BrandColors.Surface,
                                        fg = if (isMine) Color.White else BrandColors.InkSoft
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = msg.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isMine) Color.White else BrandColors.Ink
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = msg.timeLabel.ifBlank { msg.date },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isMine) Color.White.copy(alpha = 0.75f) else BrandColors.InkFaint
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        DaruttahsinCard {
            SimpleDropdownField(
                label = "Kategori Pesan",
                selectedText = selectedCategory,
                options = categories.map { it to it },
                onSelect = { selectedCategory = it },
                testTag = "chat_category_dropdown"
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    label = { Text("Tulis pesan...") },
                    modifier = Modifier.weight(1f).testTag("chat_message_input"),
                    maxLines = 3
                )
                Button(
                    onClick = {
                        if (messageInput.isNotBlank()) {
                            onSendMessage(selectedCategory, messageInput)
                            messageInput = ""
                        }
                    },
                    modifier = Modifier.height(54.dp).testTag("chat_send_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim pesan")
                }
            }
        }
    }
}

@Composable
fun AdministrasiScreen(
    user: UserSession,
    bundle: AppDataBundle,
    onCreatePaymentReminder: (String, String, String, String, String, String) -> Unit,
    onTogglePaymentReminder: (String) -> Unit,
    onDeletePaymentReminder: (String) -> Unit,
    onSaveAdminPayments: (String, Map<String, PaymentRecord>) -> Unit,
    onUploadMuridProof: (String, String, String, String) -> Unit
) {
    val isAdmin = user.role == "admin"
    val context = LocalContext.current
    val currentMonthDefault = remember { YearMonth.now().toString() }
    var selectedMonth by remember { mutableStateOf(currentMonthDefault) }
    var previewUrl by remember { mutableStateOf<String?>(null) }

    if (isAdmin) {
        val students = remember(bundle.students) { bundle.students.values.toList() }
        var remTitle by remember { mutableStateOf("Pengingat Pembayaran SPP / Infaq") }
        var remMonth by remember { mutableStateOf(currentMonthDefault) }
        var remDue by remember { mutableStateOf(LocalDate.now().withDayOfMonth(10).toString()) }
        var remNominal by remember { mutableStateOf("100000") }
        var remTarget by remember { mutableStateOf("all") }
        var remMessage by remember { mutableStateOf("") }

        val draftStatuses = remember(bundle.students, selectedMonth) {
            mutableStateMapOf<String, String>().apply {
                students.forEach { s -> put(s.id, s.payments[selectedMonth]?.status ?: "belum") }
            }
        }
        val draftNominals = remember(bundle.students, selectedMonth) {
            mutableStateMapOf<String, String>().apply {
                students.forEach { s -> put(s.id, s.payments[selectedMonth]?.nominal ?: "") }
            }
        }
        val draftProofs = remember(bundle.students, selectedMonth) {
            mutableStateMapOf<String, String>().apply {
                students.forEach { s -> put(s.id, s.payments[selectedMonth]?.proofUrl ?: "") }
            }
        }
        var activeUploadStudentId by remember { mutableStateOf<String?>(null) }

        val proofPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            val sid = activeUploadStudentId
            if (uri != null && sid != null) {
                ImageHelper.compressUriToDataUrl(context, uri)?.let { draftProofs[sid] = it }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DaruttahsinCard {
                    CardHeaderRow("Buat Pengingat Pembayaran SPP / Infaq")
                    OutlinedTextField(
                        value = remTitle,
                        onValueChange = { remTitle = it },
                        label = { Text("Judul Pengingat") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("rem_title_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = remMonth,
                            onValueChange = { remMonth = it },
                            label = { Text("Bulan (YYYY-MM)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = remDue,
                            onValueChange = { remDue = it },
                            label = { Text("Jatuh Tempo") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = remNominal,
                            onValueChange = { remNominal = it.filter { c -> c.isDigit() } },
                            label = { Text("Nominal (Rp)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        val targetLabel = if (remTarget == "all") "Semua Santri"
                        else bundle.students[remTarget]?.name ?: "Pilih Santri"
                        SimpleDropdownField(
                            label = "Target",
                            selectedText = targetLabel,
                            options = listOf("Semua Santri" to "all") + students.map { it.name to it.id },
                            onSelect = { remTarget = it },
                            modifier = Modifier.weight(1f),
                            testTag = "rem_target_dropdown"
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = remMessage,
                        onValueChange = { remMessage = it },
                        label = { Text("Pesan tambahan (opsional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onCreatePaymentReminder(remTitle, remMonth, remDue, remNominal, remTarget, remMessage)
                            remMessage = ""
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_payment_rem_btn")
                    ) {
                        Text("Buat Pengingat Pembayaran")
                    }

                    if (bundle.reminders.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Text("Daftar Pengingat Aktif", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        bundle.reminders.forEach { rem ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BrandColors.SurfaceAlt.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rem.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "${formatMonthLabelIndo(rem.month)} · Rp ${rem.nominal.ifBlank { "-" }} · Tempo ${rem.dueDate.ifBlank { "-" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BrandColors.InkSoft
                                        )
                                    }
                                    Switch(
                                        checked = rem.active,
                                        onCheckedChange = { onTogglePaymentReminder(rem.id) }
                                    )
                                    IconButton(onClick = { onDeletePaymentReminder(rem.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Hapus pengingat", tint = BrandColors.Danger)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                DaruttahsinCard {
                    CardHeaderRow("Verifikasi SPP / Infaq Bulanan")
                    OutlinedTextField(
                        value = selectedMonth,
                        onValueChange = { selectedMonth = it },
                        label = { Text("Bulan Tagihan (YYYY-MM)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_pay_month_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val updates = students.associate { s ->
                                s.id to PaymentRecord(
                                    status = draftStatuses[s.id] ?: "belum",
                                    nominal = draftNominals[s.id] ?: "",
                                    proofUrl = draftProofs[s.id] ?: "",
                                    uploadedAt = s.payments[selectedMonth]?.uploadedAt.orEmpty()
                                )
                            }
                            onSaveAdminPayments(selectedMonth, updates)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_admin_payments_btn")
                    ) {
                        Text("Simpan Administrasi Bulan $selectedMonth")
                    }
                }
            }

            items(students, key = { it.id }) { s ->
                val st = draftStatuses[s.id] ?: "belum"
                val nom = draftNominals[s.id] ?: ""
                val proof = draftProofs[s.id] ?: ""
                DaruttahsinCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(s.name, style = MaterialTheme.typography.titleMedium)
                            Text(s.studentClass, style = MaterialTheme.typography.bodySmall, color = BrandColors.InkSoft)
                        }
                        PaymentStatusBadge(st)
                    }
                    Spacer(Modifier.height(10.dp))
                    val statusOptions = listOf(
                        "Belum Lunas" to "belum",
                        "Menunggu Verifikasi" to "menunggu",
                        "Lunas ✅" to "lunas"
                    )
                    val curStLabel = statusOptions.find { it.second == st }?.first ?: "Belum Lunas"
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SimpleDropdownField(
                            label = "Status",
                            selectedText = curStLabel,
                            options = statusOptions,
                            onSelect = { draftStatuses[s.id] = it },
                            modifier = Modifier.weight(1f),
                            testTag = "admin_pay_status_${s.id}"
                        )
                        OutlinedTextField(
                            value = nom,
                            onValueChange = { draftNominals[s.id] = it.filter { c -> c.isDigit() } },
                            label = { Text("Nominal") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (proof.isNotBlank()) {
                            DataUriImage(
                                url = proof,
                                contentDescription = "Bukti pembayaran ${s.name}",
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { previewUrl = proof }
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                activeUploadStudentId = s.id
                                proofPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (proof.isBlank()) "Unggah Bukti" else "Ganti Bukti")
                        }
                    }
                }
            }
        }
    } else {
        // Wali murid view
        val stu = bundle.students[user.studentId]
        val existing = stu?.payments?.get(selectedMonth) ?: PaymentRecord()
        var nominalInput by remember(selectedMonth, existing.nominal) { mutableStateOf(existing.nominal) }
        var proofDataUrl by remember(selectedMonth, existing.proofUrl) { mutableStateOf(existing.proofUrl) }
        var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

        val proofPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) ImageHelper.compressUriToDataUrl(context, uri)?.let { proofDataUrl = it }
        }
        val cameraLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicture()
        ) { ok ->
            val uri = pendingCameraUri
            if (ok && uri != null) ImageHelper.compressUriToDataUrl(context, uri)?.let { proofDataUrl = it }
        }

        val myReminders = remember(bundle.reminders, user.studentId) {
            bundle.reminders.filter { it.active && (it.target == "all" || it.target == user.studentId) }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (myReminders.isNotEmpty()) {
                item {
                    DaruttahsinCard {
                        CardHeaderRow("Tagihan & Pengingat Aktif")
                        myReminders.forEach { rem ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BrandColors.GoldSoft,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(rem.title, style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink)
                                    Text(
                                        text = "${formatMonthLabelIndo(rem.month)} · Rp ${rem.nominal.ifBlank { "-" }} · Tempo ${rem.dueDate.ifBlank { "-" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BrandColors.Gold
                                    )
                                    if (rem.message.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(rem.message, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                DaruttahsinCard {
                    CardHeaderRow(
                        title = "Administrasi & Bukti Transfer",
                        subtitle = stu?.name ?: "Ananda",
                        trailing = { PaymentStatusBadge(existing.status) }
                    )
                    OutlinedTextField(
                        value = selectedMonth,
                        onValueChange = { selectedMonth = it },
                        label = { Text("Bulan Tagihan (YYYY-MM)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("murid_pay_month_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nominalInput,
                        onValueChange = { nominalInput = it.filter { c -> c.isDigit() } },
                        label = { Text("Nominal Transfer (Rp)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("murid_pay_nominal_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { proofPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("murid_pick_proof_btn")
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Pilih Bukti")
                        }
                        OutlinedButton(
                            onClick = {
                                val uri = ImageHelper.createTempCameraUri(context)
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("murid_camera_proof_btn")
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Foto Struk")
                        }
                    }
                    if (proofDataUrl.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        DataUriImage(
                            url = proofDataUrl,
                            contentDescription = "Bukti transfer",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { previewUrl = proofDataUrl }
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (stu != null) {
                                onUploadMuridProof(stu.id, selectedMonth, nominalInput, proofDataUrl)
                            }
                        },
                        enabled = stu != null,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("murid_submit_proof_btn")
                    ) {
                        Text("Kirim Bukti Pembayaran")
                    }
                }
            }
        }
    }

    previewUrl?.let { url ->
        FullImagePreviewDialog(
            title = "Bukti Pembayaran",
            imageUrl = url,
            onDismiss = { previewUrl = null }
        )
    }
}

@Composable
private fun PaymentStatusBadge(status: String) {
    when (status) {
        "lunas" -> TagPill("Lunas ✅", BrandColors.PrimarySoft, BrandColors.Primary)
        "menunggu" -> TagPill("Menunggu Verifikasi ⏳", BrandColors.GoldSoft, BrandColors.Gold)
        else -> TagPill("Belum Lunas", BrandColors.DangerSoft, BrandColors.Danger)
    }
}
