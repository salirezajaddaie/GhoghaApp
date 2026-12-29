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
import com.ghogha.app.data.AppLanguage
import com.ghogha.app.data.RankPredictorEngine
import com.ghogha.app.data.fmtNum
import com.ghogha.app.ui.screens.*
import com.ghogha.app.ui.theme.*
import com.ghogha.app.viewmodel.GhoghaViewModel

class MainActivity : ComponentActivity() {
    private val vm: GhoghaViewModel by viewModels()

    private val notifPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private fun requestNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onStop() { super.onStop(); vm.onAppBackgrounded() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by vm.state.collectAsState()
            val dir = if (state.language == AppLanguage.FA) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides dir) {
                GhoghaTheme(preset = state.themePreset) {
                    GhoghaAppRoot(vm = vm, onRequestPermission = { requestNotifPermission() })
                }
            }
        }
    }
}

@Composable
private fun GhoghaAppRoot(vm: GhoghaViewModel, onRequestPermission: () -> Unit) {
    val state by vm.state.collectAsState()
    val isFa = state.language == AppLanguage.FA
    val toast by vm.toastMessage.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var overlayScreen by remember { mutableStateOf<String?>(null) }

    if (!state.onboardingCompleted) {
        OnboardingScreen(onRequestNotificationPermission = onRequestPermission) { name, strict, goal, prefs ->
            vm.completeOnboarding(name, strict, goal, prefs)
        }
        return
    }

    val daysToExam = RankPredictorEngine.daysUntilExam(state.konkurProfile.examDateIso).toInt()
    val atWork = vm.isCurrentlyAtWork()

    AuroraBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(CalmSage, CalmTeal))), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = LocalGhoghaColors.current.onPrimary, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text(if (isFa) "پروژه غوغا" else "Ghogha Focus", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 15.sp)
                        Text(
                            if (isFa) {
                                if (atWork) "💼 در ساعت کاری • ${daysToExam.fmtNum(state.language)} روز تا کنکور"
                                else "⏳ ${daysToExam.fmtNum(state.language)} روز تا کنکور ارشد"
                            } else {
                                if (atWork) "💼 At Work • $daysToExam days to Exam"
                                else "⏳ $daysToExam days to MSc Exam"
                            },
                            color = if (atWork) CalmTeal else CalmSand, fontSize = 11.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopIconBtn(Icons.Default.Mosque, overlayScreen == "prayer") { overlayScreen = if (overlayScreen == "prayer") null else "prayer" }
                    TopIconBtn(Icons.Default.Settings, overlayScreen == "notif") { overlayScreen = if (overlayScreen == "notif") null else "notif" }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (overlayScreen) {
                    "notif" -> NotificationSettingsScreen(vm, onRequestPermission) { overlayScreen = null }
                    "prayer" -> PrayerSpiritualScreen(vm, onRequestPermission) { overlayScreen = null }
                    else -> when (selectedTab) {
                        0 -> FocusScreen(vm)
                        1 -> KonkurWorkScreen(vm)
                        2 -> AlarmScreen(vm)
                        3 -> CoachScreen(vm, onJumpToFocus = { selectedTab = 0 })
                        4 -> MonthlyScreen(vm)
                    }
                }
                if (toast != null) {
                    Box(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 20.dp, vertical = 10.dp).shadow(12.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)).background(CardBgSolid).border(1.dp, CalmSage.copy(alpha = 0.55f), RoundedCornerShape(16.dp)).padding(horizontal = 16.dp, vertical = 11.dp)
                    ) { Text(toast ?: "", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                }
            }

            FloatingBottomNav(isFa = isFa, selectedTab = if (overlayScreen != null) -1 else selectedTab) { idx -> overlayScreen = null; selectedTab = idx }
        }
    }
}

@Composable
private fun TopIconBtn(icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(38.dp).clip(CircleShape).background(if (active) CalmSage.copy(alpha = 0.22f) else CardBg).border(1.dp, if (active) CalmSage else CardBorder, CircleShape).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = null, tint = if (active) CalmSage else TextPrimary, modifier = Modifier.size(20.dp)) }
}

private data class NavTab(val label: String, val icon: ImageVector, val index: Int)

@Composable
private fun FloatingBottomNav(isFa: Boolean, selectedTab: Int, onSelect: (Int) -> Unit) {
    val tabs = if (isFa) listOf(
        NavTab("تمرکز", Icons.Default.Timer, 0),
        NavTab("رتبه و کار", Icons.Default.TrendingUp, 1),
        NavTab("آلارم", Icons.Default.Alarm, 2),
        NavTab("فرمانده", Icons.Default.Chat, 3),
        NavTab("ماهانه", Icons.Default.CalendarMonth, 4)
    ) else listOf(
        NavTab("Focus", Icons.Default.Timer, 0),
        NavTab("Rank", Icons.Default.TrendingUp, 1),
        NavTab("Alarm", Icons.Default.Alarm, 2),
        NavTab("Coach", Icons.Default.Chat, 3),
        NavTab("Month", Icons.Default.CalendarMonth, 4)
    )
    Box(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp)).background(CardBgSolid).border(1.dp, CardBorder.copy(alpha = 0.9f), RoundedCornerShape(28.dp)).padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = selectedTab == tab.index
                val bgColor by animateColorAsState(if (isSelected) CalmSage.copy(alpha = 0.18f) else Color.Transparent, label = "navBg")
                val tintColor by animateColorAsState(if (isSelected) CalmSage else TextMuted, label = "navTint")
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).background(bgColor).clickable { onSelect(tab.index) }.padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(tab.icon, contentDescription = tab.label, tint = tintColor, modifier = Modifier.size(21.dp))
                    Text(tab.label, color = tintColor, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium)
                }
            }
        }
    }
}
