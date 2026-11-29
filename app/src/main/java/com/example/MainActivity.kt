package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.ui.AdminDashboardScreen
import com.example.ui.AdminInputScreen
import com.example.ui.AdminPresensiScreen
import com.example.ui.AdminSantriScreen
import com.example.ui.AdministrasiScreen
import com.example.ui.AiAssistantScreen
import com.example.ui.AkunScreen
import com.example.ui.BelajarScreen
import com.example.ui.ChatForumScreen
import com.example.ui.KalenderScreen
import com.example.ui.LaporanBulananScreen
import com.example.ui.LeaderboardScreen
import com.example.ui.LoginScreen
import com.example.ui.MainShell
import com.example.ui.MuridDashboardScreen
import com.example.ui.PanduanScreen
import com.example.ui.PengingatScreen
import com.example.ui.PengumumanScreen
import com.example.ui.RekapSiswaScreen
import com.example.ui.WhatsAppReportScreen
import com.example.service.BackgroundServiceController
import com.example.ui.theme.DaruttahsinTheme
import com.example.viewmodel.DaruttahsinViewModel

class MainActivity : ComponentActivity() {
    override fun onResume() {
        super.onResume()
        BackgroundServiceController.startIfEnabled(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DaruttahsinTheme {
                val vm: DaruttahsinViewModel = viewModel()
                val bundle by vm.bundle.collectAsStateWithLifecycle()
                val isSyncing by vm.isSyncing.collectAsStateWithLifecycle()
                val currentUser by vm.currentUser.collectAsStateWithLifecycle()
                val currentTab by vm.currentTab.collectAsStateWithLifecycle()
                val selectedStudentId by vm.selectedStudentId.collectAsStateWithLifecycle()
                val classFilter by vm.classFilter.collectAsStateWithLifecycle()
                val authError by vm.authError.collectAsStateWithLifecycle()
                val toast by vm.toast.collectAsStateWithLifecycle()
                val aiOutput by vm.aiOutput.collectAsStateWithLifecycle()
                val aiLoading by vm.aiLoading.collectAsStateWithLifecycle()
                val aiStudentId by vm.aiSelectedStudentId.collectAsStateWithLifecycle()
                val aiPeriod by vm.aiSelectedPeriod.collectAsStateWithLifecycle()
                val dailyReportPreview by vm.dailyReportPreview.collectAsStateWithLifecycle()
                val bgServiceStatus by vm.bgServiceStatus.collectAsStateWithLifecycle()

                val activeUser = currentUser
                if (activeUser == null) {
                    LoginScreen(
                        students = bundle.students,
                        isSyncing = isSyncing,
                        authError = authError,
                        onClearError = vm::clearAuthError,
                        onLogin = vm::login,
                        onRegisterWali = vm::registerWali
                    )
                } else {
                    MainShell(
                        user = activeUser,
                        bundle = bundle,
                        currentTab = currentTab,
                        toast = toast,
                        onClearToast = vm::clearToast,
                        onSelectTab = vm::selectTab,
                        onLogout = vm::logout
                    ) { tab ->
                        when (tab) {
                            AppTab.DASHBOARD -> if (activeUser.role == "admin") {
                                AdminDashboardScreen(
                                    user = activeUser,
                                    bundle = bundle,
                                    classFilter = classFilter,
                                    onSetClassFilter = vm::setClassFilter,
                                    onOpenStudentRekap = { stuId ->
                                        vm.selectStudent(stuId)
                                        vm.selectTab(AppTab.REKAP)
                                    }
                                )
                            } else {
                                MuridDashboardScreen(
                                    user = activeUser,
                                    bundle = bundle,
                                    onNavigateTab = vm::selectTab
                                )
                            }

                            AppTab.SANTRI -> AdminSantriScreen(
                                bundle = bundle,
                                classFilter = classFilter,
                                onSetClassFilter = vm::setClassFilter,
                                onSaveStudent = vm::saveStudent,
                                onDeleteStudent = vm::deleteStudent,
                                onSaveBulkTargets = vm::saveBulkTargets
                            )

                            AppTab.INPUT -> AdminInputScreen(
                                bundle = bundle,
                                viewModel = vm,
                                dailyReportPreview = dailyReportPreview
                            )

                            AppTab.PRESENSI -> AdminPresensiScreen(
                                bundle = bundle,
                                onSavePresensi = vm::savePresensi
                            )

                            AppTab.AI -> AiAssistantScreen(
                                bundle = bundle,
                                selectedStudentId = aiStudentId,
                                selectedPeriod = aiPeriod,
                                aiOutput = aiOutput,
                                aiLoading = aiLoading,
                                onSaveAiSettings = vm::saveAiSettings,
                                onRunAiRequest = vm::runAiRequest,
                                onShowToast = { msg -> vm.showToast(msg) }
                            )

                            AppTab.LEADERBOARD -> LeaderboardScreen(
                                user = activeUser,
                                bundle = bundle,
                                classFilter = classFilter,
                                onSetClassFilter = vm::setClassFilter
                            )

                            AppTab.REKAP -> RekapSiswaScreen(
                                bundle = bundle,
                                selectedStudentId = selectedStudentId,
                                onSelectStudent = vm::selectStudent,
                                onShowToast = { msg -> vm.showToast(msg) }
                            )

                            AppTab.PENGUMUMAN -> PengumumanScreen(
                                user = activeUser,
                                bundle = bundle,
                                onAddAnnouncement = vm::addAnnouncement,
                                onDeleteAnnouncement = vm::deleteAnnouncement
                            )

                            AppTab.CHAT -> ChatForumScreen(
                                user = activeUser,
                                bundle = bundle,
                                onSendMessage = vm::sendChatMessage
                            )

                            AppTab.ADMINISTRASI -> AdministrasiScreen(
                                user = activeUser,
                                bundle = bundle,
                                onCreatePaymentReminder = vm::createPaymentReminder,
                                onTogglePaymentReminder = vm::togglePaymentReminder,
                                onDeletePaymentReminder = vm::deletePaymentReminder,
                                onSaveAdminPayments = vm::saveAdminPayments,
                                onUploadMuridProof = vm::uploadMuridPaymentProof
                            )

                            AppTab.LAPORAN -> LaporanBulananScreen(
                                bundle = bundle,
                                onShowToast = { msg -> vm.showToast(msg) }
                            )

                            AppTab.BELAJAR -> BelajarScreen()

                            AppTab.PENGINGAT -> PengingatScreen(
                                user = activeUser,
                                bundle = bundle,
                                onSaveStudyReminders = vm::saveStudyReminders,
                                onShowToast = { msg -> vm.showToast(msg) }
                            )

                            AppTab.KALENDER -> KalenderScreen(
                                user = activeUser,
                                bundle = bundle,
                                selectedStudentId = selectedStudentId,
                                onSelectStudent = vm::selectStudent
                            )

                            AppTab.WA -> WhatsAppReportScreen(
                                bundle = bundle,
                                selectedStudentId = selectedStudentId,
                                onSelectStudent = vm::selectStudent,
                                onUpdatePhone = vm::updateStudentPhone,
                                onShowToast = { msg -> vm.showToast(msg) }
                            )

                            AppTab.PANDUAN -> PanduanScreen(user = activeUser)

                            AppTab.AKUN -> AkunScreen(
                                user = activeUser,
                                bundle = bundle,
                                bgServiceStatus = bgServiceStatus,
                                onToggleBgService = vm::toggleBackgroundService,
                                onToggleAutoStart = vm::toggleAutoStartOnBoot,
                                onSetPowerMode = vm::setBackgroundPowerMode,
                                onManualBgSync = vm::triggerManualBackgroundSync,
                                onRefreshBgStatus = vm::refreshBackgroundServiceStatus,
                                onSaveSelfPhoto = vm::saveSelfPhoto,
                                onChangeSelfPassword = vm::changeSelfPassword,
                                onSaveUserAccount = vm::saveUserAccount,
                                onDeleteUserAccount = vm::deleteUserAccount
                            )
                        }
                    }
                }
            }
        }
    }
}
