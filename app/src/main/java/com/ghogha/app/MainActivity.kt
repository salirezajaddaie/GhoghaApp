package com.ghogha.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghogha.app.ui.screens.*
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

class MainActivity : ComponentActivity() {
    private val vm: GhoghaViewModel by viewModels()

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    private fun requestNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onStop() {
        super.onStop()
        vm.onAppBackgrounded()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GhoghaTheme {
                    GhoghaAppRoot(
                        vm = vm,
                        onRequestPermission = { requestNotifPermission() }
                    )
                }
            }
        }
    }
}

@Composable
private fun GhoghaAppRoot(
    vm: GhoghaViewModel,
    onRequestPermission: () -> Unit
) {
    val state by vm.state.collectAsState()
    val toast by vm.toastMessage.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNotifSettings by remember { mutableStateOf(false) }

    if (!state.onboardingCompleted) {
        OnboardingScreen(
            onRequestNotificationPermission = onRequestPermission,
            onComplete = { name, strict, goal, prefs ->
                vm.completeOnboarding(name, strict, goal, prefs)
            }
        )
        return
    }

    AuroraBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sleek minimal top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(CalmSage, CalmTeal))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Bolt,
                            contentDescription = null,
                            tint = Color(0xFF071310),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text("پروژه غوغا", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        Text("سلام ${state.userName} • تمرکز با آرامش", color = TextMuted, fontSize = 11.sp)
                    }
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (showNotifSettings) CalmSage.copy(alpha = 0.2f) else CardBg)
                        .border(1.dp, if (showNotifSettings) CalmSage else CardBorder, CircleShape)
                        .clickable { showNotifSettings = !showNotifSettings },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = "تنظیمات نوتیف",
                        tint = if (showNotifSettings) CalmSage else TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (showNotifSettings) {
                    NotificationSettingsScreen(
                        vm = vm,
                        onRequestPermission = onRequestPermission,
                        onBack = { showNotifSettings = false }
                    )
                } else {
                    when (selectedTab) {
                        0 -> FocusScreen(vm)
                        1 -> AlarmScreen(vm)
                        2 -> CoachScreen(vm, onJumpToFocus = { selectedTab = 0 })
                        3 -> MonthlyScreen(vm)
                        4 -> SubjectsTasksScreen(vm)
                    }
                }

                if (toast != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .shadow(12.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xF0172830))
                            .border(1.dp, CalmSage.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 11.dp)
                    ) {
                        Text(toast ?: "", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            FloatingBottomNav(
                selectedTab = if (showNotifSettings) -1 else selectedTab,
                onSelect = { idx ->
                    showNotifSettings = false
                    selectedTab = idx
                }
            )
        }
    }
}

private data class NavTab(val label: String, val icon: ImageVector, val index: Int)

@Composable
private fun FloatingBottomNav(selectedTab: Int, onSelect: (Int) -> Unit) {
    val tabs = listOf(
        NavTab("تمرکز", Icons.Default.Timer, 0),
        NavTab("آلارم", Icons.Default.Alarm, 1),
        NavTab("فرمانده", Icons.Default.Chat, 2),
        NavTab("ماهانه", Icons.Default.CalendarMonth, 3),
        NavTab("دروس", Icons.Default.CheckCircle, 4)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xEB122026))
                .border(1.dp, CardBorder.copy(alpha = 0.8f), RoundedCornerShape(28.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = selectedTab == tab.index
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) CalmSage.copy(alpha = 0.18f) else Color.Transparent,
                    label = "navBg"
                )
                val tintColor by animateColorAsState(
                    targetValue = if (isSelected) CalmSage else TextMuted,
                    label = "navTint"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(bgColor)
                        .clickable { onSelect(tab.index) }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = tintColor,
                        modifier = Modifier.size(21.dp)
                    )
                    Text(
                        text = tab.label,
                        color = tintColor,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium
                    )
                }
            }
        }
    }
}
