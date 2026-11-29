package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppDataBundle
import com.example.model.AppTab
import com.example.model.UserSession
import com.example.ui.theme.BrandColors
import com.example.ui.theme.OutfitFontFamily
import com.example.viewmodel.ToastBanner
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShell(
    user: UserSession,
    bundle: AppDataBundle,
    currentTab: AppTab,
    toast: ToastBanner?,
    onClearToast: () -> Unit,
    onSelectTab: (AppTab) -> Unit,
    onLogout: () -> Unit,
    content: @Composable (AppTab) -> Unit
) {
    val isAdmin = user.role == "admin"
    val tabs = remember(isAdmin) {
        if (isAdmin) {
            listOf(
                AppTab.DASHBOARD,
                AppTab.SANTRI,
                AppTab.INPUT,
                AppTab.PRESENSI,
                AppTab.AI,
                AppTab.LEADERBOARD,
                AppTab.REKAP,
                AppTab.PENGUMUMAN,
                AppTab.CHAT,
                AppTab.ADMINISTRASI,
                AppTab.LAPORAN,
                AppTab.BELAJAR,
                AppTab.PENGINGAT,
                AppTab.KALENDER,
                AppTab.WA,
                AppTab.PANDUAN,
                AppTab.AKUN
            )
        } else {
            listOf(
                AppTab.DASHBOARD,
                AppTab.LEADERBOARD,
                AppTab.ADMINISTRASI,
                AppTab.PENGUMUMAN,
                AppTab.CHAT,
                AppTab.BELAJAR,
                AppTab.PENGINGAT,
                AppTab.KALENDER,
                AppTab.PANDUAN,
                AppTab.AKUN
            )
        }
    }

    val pendingPayCount = remember(bundle, user) {
        if (isAdmin) 0
        else {
            val s = bundle.students[user.studentId] ?: return@remember 0
            bundle.reminders.count { r ->
                r.active && (r.target == "all" || r.target == user.studentId) &&
                    (s.payments[r.month]?.status ?: "belum") == "belum"
            }
        }
    }

    var showLogoutConfirm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toast) {
        if (toast != null) {
            snackbarHostState.showSnackbar(toast.message)
            onClearToast()
        }
    }

    BackHandler(enabled = currentTab != AppTab.DASHBOARD) {
        onSelectTab(AppTab.DASHBOARD)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val usePermanentDrawer = maxWidth >= 840.dp
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        val drawerContent: @Composable () -> Unit = {
            SidebarContent(
                tabs = tabs,
                currentTab = currentTab,
                pendingPayCount = pendingPayCount,
                onSelect = { tab ->
                    onSelectTab(tab)
                    if (!usePermanentDrawer) scope.launch { drawerState.close() }
                },
                onLogout = { showLogoutConfirm = true }
            )
        }

        val mainScaffold: @Composable () -> Unit = {
            Scaffold(
                containerColor = BrandColors.Bg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.navigationBarsPadding()
                    )
                },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = BrandColors.Surface,
                            titleContentColor = BrandColors.Ink
                        ),
                        navigationIcon = {
                            if (!usePermanentDrawer) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("drawer_menu_button")
                                ) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Buka menu")
                                }
                            }
                        },
                        title = {
                            Text(
                                text = currentTab.title,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1
                            )
                        },
                        actions = {
                            TagPill(
                                text = if (isAdmin) "Ustadz (Admin)" else "Wali Murid",
                                bg = if (isAdmin) BrandColors.PrimarySoft else BrandColors.GoldSoft,
                                fg = if (isAdmin) BrandColors.Primary else BrandColors.Gold
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .clickable { onSelectTab(AppTab.AKUN) }
                                    .testTag("topbar_avatar_button")
                            ) {
                                AvatarCircle(
                                    name = user.name.ifBlank { user.username },
                                    photoUrl = bundle.userPhotos[user.username],
                                    size = 38.dp
                                )
                            }
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 1040.dp).fillMaxSize()) {
                        content(currentTab)
                    }
                }
            }
        }

        if (usePermanentDrawer) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        drawerContainerColor = BrandColors.Surface,
                        modifier = Modifier.width(270.dp)
                    ) {
                        drawerContent()
                    }
                }
            ) {
                mainScaffold()
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = BrandColors.Surface,
                        modifier = Modifier.width(280.dp)
                    ) {
                        drawerContent()
                    }
                }
            ) {
                mainScaffold()
            }
        }
    }

    if (showLogoutConfirm) {
        ConfirmActionDialog(
            title = "Keluar Aplikasi",
            message = "Yakin ingin keluar dari akun saat ini?",
            confirmLabel = "Keluar",
            isDanger = true,
            onConfirm = onLogout,
            onDismiss = { showLogoutConfirm = false }
        )
    }
}

@Composable
private fun SidebarContent(
    tabs: List<AppTab>,
    currentTab: AppTab,
    pendingPayCount: Int,
    onSelect: (AppTab) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.logo_daruttahsin),
                contentDescription = "Logo Daruttahsin",
                modifier = Modifier.size(44.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "Daruttahsin",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = BrandColors.Primary
                )
                Text(
                    text = "Aplikasi Tahfizh",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandColors.Gold
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = BrandColors.Border)
        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            tabs.forEach { tab ->
                val selected = tab == currentTab
                NavigationDrawerItem(
                    selected = selected,
                    onClick = { onSelect(tab) },
                    icon = { Icon(tabIcon(tab), contentDescription = null) },
                    label = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(tab.title, maxLines = 1)
                            if (tab == AppTab.ADMINISTRASI && pendingPayCount > 0) {
                                TagPill(
                                    text = "$pendingPayCount",
                                    bg = BrandColors.Danger,
                                    fg = Color.White
                                )
                            }
                        }
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = BrandColors.PrimarySoft,
                        selectedIconColor = BrandColors.Primary,
                        selectedTextColor = BrandColors.PrimaryDeep,
                        unselectedIconColor = BrandColors.InkSoft,
                        unselectedTextColor = BrandColors.Ink
                    ),
                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("logout_button"),
            shape = RoundedCornerShape(100.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Keluar Akun")
        }
    }
}

private fun tabIcon(tab: AppTab): ImageVector = when (tab) {
    AppTab.DASHBOARD -> Icons.Filled.Dashboard
    AppTab.SANTRI -> Icons.Filled.Groups
    AppTab.INPUT -> Icons.Filled.EditNote
    AppTab.PRESENSI -> Icons.Filled.CheckCircle
    AppTab.AI -> Icons.Filled.AutoAwesome
    AppTab.LEADERBOARD -> Icons.Filled.EmojiEvents
    AppTab.REKAP -> Icons.Filled.Assessment
    AppTab.PENGUMUMAN -> Icons.Filled.Campaign
    AppTab.CHAT -> Icons.AutoMirrored.Filled.Chat
    AppTab.ADMINISTRASI -> Icons.Filled.Payments
    AppTab.LAPORAN -> Icons.Filled.AccountBalanceWallet
    AppTab.BELAJAR -> Icons.AutoMirrored.Filled.MenuBook
    AppTab.PENGINGAT -> Icons.Filled.NotificationsActive
    AppTab.KALENDER -> Icons.Filled.CalendarMonth
    AppTab.WA -> Icons.Filled.Share
    AppTab.PANDUAN -> Icons.Filled.HelpOutline
    AppTab.AKUN -> Icons.Filled.AccountCircle
}
