package com.example.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.model.JADWAL_PENGAJIAN
import com.example.model.SessionRecord
import com.example.model.SurahInfo
import com.example.model.formatDateIndo
import com.example.model.getActivitiesForStudent
import com.example.model.getActivityDetail
import com.example.model.getActivityLabel
import com.example.model.getRatingLabel
import com.example.ui.theme.BrandColors
import com.example.ui.theme.IbmPlexMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.utils.AudioHelper
import com.example.utils.ImageHelper

@Composable
fun DaruttahsinCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BrandColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, BrandColors.Border.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun CardHeaderRow(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = BrandColors.Ink
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandColors.InkSoft
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun ProgressRing(
    percent: Int,
    size: Dp = 84.dp,
    strokeWidth: Dp = 8.dp,
    color: Color = BrandColors.Primary
) {
    val clamped = percent.coerceIn(0, 100)
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = BrandColors.SurfaceAlt,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = (clamped / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }
        Text(
            text = "$clamped%",
            fontFamily = IbmPlexMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (size >= 80.dp) 18.sp else 13.sp,
            color = BrandColors.Ink
        )
    }
}

@Composable
fun StatMiniCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color = BrandColors.Primary
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = BrandColors.Surface,
        border = BorderStroke(1.dp, BrandColors.Border)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = valueColor
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.InkSoft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusRatingBadge(rating: Int) {
    val (bg, fg) = when (rating) {
        5 -> BrandColors.PrimarySoft to BrandColors.Primary
        4 -> BrandColors.InfoSoft to BrandColors.Info
        3 -> BrandColors.GoldSoft to BrandColors.Gold
        2 -> Color(0xFFFFEFE6) to Color(0xFFC25E28)
        else -> BrandColors.DangerSoft to BrandColors.Danger
    }
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = bg
    ) {
        Text(
            text = getRatingLabel(rating),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = fg
        )
    }
}

@Composable
fun TagPill(
    text: String,
    bg: Color = BrandColors.SurfaceAlt,
    fg: Color = BrandColors.InkSoft
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = bg
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SchedulePill(scheduleTime: String) {
    val info = JADWAL_PENGAJIAN[scheduleTime] ?: JADWAL_PENGAJIAN.getValue("sore")
    val isMaghrib = scheduleTime == "maghrib"
    TagPill(
        text = "🕌 ${info.shortLabel}",
        bg = if (isMaghrib) BrandColors.GoldSoft else BrandColors.PrimarySoft,
        fg = if (isMaghrib) BrandColors.Gold else BrandColors.Primary
    )
}

@Composable
fun StarRatingRow(rating: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = if (i <= rating) BrandColors.Gold else BrandColors.Border,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun DaruttahsinProgressBar(percent: Int, color: Color = BrandColors.Primary) {
    LinearProgressIndicator(
        progress = { (percent.coerceIn(0, 100) / 100f) },
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(100.dp)),
        color = color,
        trackColor = BrandColors.SurfaceAlt
    )
}

@Composable
fun DataUriImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val decoded: Bitmap? = remember(url) {
        if (url.startsWith("data:image")) ImageHelper.decodeDataUrlBitmap(url) else null
    }
    if (decoded != null) {
        Image(
            bitmap = decoded.asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else if (url.startsWith("http")) {
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@Composable
fun AvatarCircle(
    name: String,
    photoUrl: String?,
    size: Dp = 40.dp,
    bgColor: Color = BrandColors.Primary
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUrl.isNullOrBlank()) {
            DataUriImage(
                url = photoUrl,
                contentDescription = "Foto $name",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                color = Color.White,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.42f).sp
            )
        }
    }
}

@Composable
fun AudioPlayChip(audioUrl: String) {
    val context = LocalContext.current
    val audioHelper = remember { AudioHelper(context) }
    var playing by remember { mutableStateOf(false) }

    DisposableEffect(audioUrl) {
        onDispose { audioHelper.stopPlayback() }
    }

    OutlinedButton(
        onClick = {
            if (playing) {
                audioHelper.stopPlayback()
                playing = false
            } else {
                playing = true
                audioHelper.playAudioUrl(audioUrl) { playing = false }
            }
        },
        modifier = Modifier.testTag("audio_play_button"),
        shape = RoundedCornerShape(100.dp),
        border = BorderStroke(1.dp, BrandColors.Primary)
    ) {
        Icon(
            imageVector = if (playing) Icons.Filled.Stop else Icons.Filled.PlayArrow,
            contentDescription = if (playing) "Hentikan rekaman" else "Putar rekaman"
        )
        Spacer(Modifier.width(6.dp))
        Text(if (playing) "Hentikan Suara" else "Putar Rekaman Setoran")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivityBoxGrid(
    studentId: String,
    sessions: List<SessionRecord>,
    types: List<String> = listOf("ziyadah", "murajaah", "tilawah", "tahsin", "materi")
) {
    val iconMap = mapOf(
        "ziyadah" to "📖",
        "murajaah" to "🔁",
        "tahsin" to "📗",
        "tilawah" to "📄",
        "materi" to "📝"
    )
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        types.forEach { type ->
            val latest = getActivitiesForStudent(studentId, sessions, type).firstOrNull()
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = BrandColors.SurfaceAlt.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, BrandColors.Border)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "${iconMap[type].orEmpty()} ${getActivityLabel(type)}${if (latest != null) " Terakhir" else ""}",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandColors.Primary
                    )
                    Spacer(Modifier.height(4.dp))
                    if (latest == null) {
                        Text("Belum ada data", style = MaterialTheme.typography.bodySmall, color = BrandColors.InkFaint)
                    } else {
                        Text(
                            text = getActivityDetail(latest.activity),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandColors.Ink
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = formatDateIndo(latest.date),
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandColors.InkSoft
                            )
                            StarRatingRow(latest.activity.rating)
                        }
                        if (latest.activity.details.audioUrl.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            AudioPlayChip(latest.activity.details.audioUrl)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun <T> SimpleDropdownField(
    label: String,
    selectedText: String,
    options: List<Pair<String, T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "dropdown_field"
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Pilih $label")
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (text, value) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        expanded = false
                        onSelect(value)
                    }
                )
            }
        }
    }
}

@Composable
fun SurahSelectorField(
    label: String,
    selectedSurah: String,
    surahList: List<SurahInfo>,
    onSelectSurah: (SurahInfo?) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "surah_selector"
) {
    val opts = remember(surahList) {
        listOf("-- Pilih Surah --" to null) + surahList.map { "${it.n}. ${it.s} (${it.j} · ${it.a} ayat)" to it }
    }
    val selectedDisplay = surahList.find { it.s == selectedSurah }?.let { "${it.n}. ${it.s} (${it.a} ayat)" } ?: "-- Pilih Surah --"
    SimpleDropdownField(
        label = label,
        selectedText = selectedDisplay,
        options = opts,
        onSelect = onSelectSurah,
        modifier = modifier,
        testTag = testTag
    )
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String = "Ya, Lanjutkan",
    isDanger: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDanger) BrandColors.Danger else BrandColors.Primary
                ),
                modifier = Modifier.testTag("confirm_dialog_ok")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("confirm_dialog_cancel")
            ) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun FullImagePreviewDialog(
    title: String,
    imageUrl: String,
    caption: String = "",
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = BrandColors.Surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup pratinjau")
                    }
                }
                Spacer(Modifier.height(8.dp))
                DataUriImage(
                    url = imageUrl,
                    contentDescription = title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, BrandColors.Border, RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Fit
                )
                if (caption.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(caption, style = MaterialTheme.typography.bodyMedium, color = BrandColors.InkSoft)
                }
            }
        }
    }
}
