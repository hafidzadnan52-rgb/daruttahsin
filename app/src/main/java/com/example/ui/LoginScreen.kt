package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FIXED_CLASSES
import com.example.model.Student
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.BrandColors
import com.example.ui.theme.OutfitFontFamily

@Composable
fun LoginScreen(
    students: Map<String, Student>,
    isSyncing: Boolean,
    authError: String,
    onClearError: () -> Unit,
    onLogin: (username: String, password: String, remember: Boolean) -> Unit,
    onRegisterWali: (
        isNewStudent: Boolean,
        newStudentName: String,
        newStudentClass: String,
        existingStudentId: String,
        parentWa: String,
        username: String,
        password: String
    ) -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }

    var loginUsername by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var showLoginPassword by remember { mutableStateOf(false) }
    var rememberLogin by remember { mutableStateOf(true) }

    var regNewStudent by remember { mutableStateOf(true) }
    var regStudentName by remember { mutableStateOf("") }
    var regStudentClass by remember { mutableStateOf(FIXED_CLASSES[0]) }
    var regExistingStudentId by remember(students) { mutableStateOf(students.keys.firstOrNull().orEmpty()) }
    var regParentWa by remember { mutableStateOf("") }
    var regUsername by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var showRegPassword by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_login),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.25f),
                            BrandColors.PrimaryDeep.copy(alpha = 0.30f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color.White.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, Color.White),
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_daruttahsin),
                        contentDescription = "Logo Daruttahsin",
                        modifier = Modifier.size(96.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "دار التحسين",
                        fontFamily = AmiriFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandColors.InkFaint
                    )
                    Text(
                        text = "DARUTTAHSIN",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        color = BrandColors.Primary
                    )
                    Text(
                        text = "TAHFIZH MANAGEMENT",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 2.5.sp,
                        color = BrandColors.Gold
                    )

                    Spacer(Modifier.height(18.dp))

                    // Segmented Tabs
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = BrandColors.SurfaceAlt,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(5.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AuthTabButton(
                                text = "Masuk",
                                active = !isRegisterMode,
                                modifier = Modifier.weight(1f).testTag("auth_tab_login"),
                                onClick = {
                                    isRegisterMode = false
                                    onClearError()
                                }
                            )
                            AuthTabButton(
                                text = "Buat Akun Wali Murid",
                                active = isRegisterMode,
                                modifier = Modifier.weight(1f).testTag("auth_tab_register"),
                                onClick = {
                                    isRegisterMode = true
                                    onClearError()
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    if (!isRegisterMode) {
                        OutlinedTextField(
                            value = loginUsername,
                            onValueChange = { loginUsername = it },
                            label = { Text("Username") },
                            placeholder = { Text("Masukkan username") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("login_username_input")
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = { loginPassword = it },
                            label = { Text("Password") },
                            placeholder = { Text("Masukkan password") },
                            singleLine = true,
                            visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(
                                    onClick = { showLoginPassword = !showLoginPassword },
                                    modifier = Modifier.testTag("toggle_login_password")
                                ) {
                                    Icon(
                                        imageVector = if (showLoginPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showLoginPassword) "Sembunyikan sandi" else "Tampilkan sandi"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { rememberLogin = !rememberLogin }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = rememberLogin,
                                onCheckedChange = { rememberLogin = it },
                                colors = CheckboxDefaults.colors(checkedColor = BrandColors.Primary)
                            )
                            Text(
                                text = "Simpan login di perangkat ini",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrandColors.InkSoft
                            )
                        }

                        if (authError.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = authError,
                                color = BrandColors.Danger,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onLogin(loginUsername, loginPassword, rememberLogin) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("login_submit_button"),
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Primary)
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.padding(horizontal = 4.dp))
                            }
                            Text("Masuk", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        SimpleDropdownField(
                            label = "Mode Pendaftaran Santri",
                            selectedText = if (regNewStudent) "Daftarkan Santri Baru" else "Pilih Santri yang Sudah Ada",
                            options = listOf(
                                "Daftarkan Santri Baru" to true,
                                "Pilih Santri yang Sudah Ada" to false
                            ),
                            onSelect = { regNewStudent = it },
                            testTag = "reg_mode_dropdown"
                        )
                        Spacer(Modifier.height(10.dp))
                        if (regNewStudent) {
                            OutlinedTextField(
                                value = regStudentName,
                                onValueChange = { regStudentName = it },
                                label = { Text("Nama Lengkap Santri (Anak)") },
                                placeholder = { Text("Contoh: Muhammad Zaid") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("reg_student_name_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            SimpleDropdownField(
                                label = "Kelas",
                                selectedText = regStudentClass,
                                options = FIXED_CLASSES.map { it to it },
                                onSelect = { regStudentClass = it },
                                testTag = "reg_student_class_dropdown"
                            )
                        } else {
                            val stuOpts = students.values.map { "${it.name} (${it.studentClass})" to it.id }
                            val selectedDisplay = students[regExistingStudentId]?.let { "${it.name} (${it.studentClass})" }
                                ?: "Belum ada santri terdaftar"
                            SimpleDropdownField(
                                label = "Pilih Nama Santri",
                                selectedText = selectedDisplay,
                                options = stuOpts,
                                onSelect = { regExistingStudentId = it },
                                testTag = "reg_existing_student_dropdown"
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = regParentWa,
                            onValueChange = { regParentWa = it },
                            label = { Text("No. WhatsApp Orang Tua") },
                            placeholder = { Text("0812xxxxxxxx") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("reg_parent_wa_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = regUsername,
                            onValueChange = { regUsername = it },
                            label = { Text("Username Akun Login") },
                            placeholder = { Text("Contoh: bunda_zaid") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("reg_username_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = regPassword,
                            onValueChange = { regPassword = it },
                            label = { Text("Password") },
                            placeholder = { Text("Minimal 4 karakter") },
                            singleLine = true,
                            visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showRegPassword = !showRegPassword }) {
                                    Icon(
                                        imageVector = if (showRegPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showRegPassword) "Sembunyikan sandi" else "Tampilkan sandi"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("reg_password_input")
                        )

                        if (authError.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = authError,
                                color = BrandColors.Danger,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                onRegisterWali(
                                    regNewStudent,
                                    regStudentName,
                                    regStudentClass,
                                    regExistingStudentId,
                                    regParentWa,
                                    regUsername,
                                    regPassword
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("register_submit_button"),
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Primary)
                        ) {
                            Text("Daftar & Masuk Sekarang", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthTabButton(
    text: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(100.dp),
        color = if (active) BrandColors.Primary else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = text,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                color = if (active) Color.White else BrandColors.InkSoft,
                maxLines = 1
            )
        }
    }
}
