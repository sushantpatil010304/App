package com.ruko.focus.ui.gate

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.focus.RukoApplication
import com.ruko.focus.data.memes.RoastEngine
import com.ruko.focus.data.prefs.UserSettings
import com.ruko.focus.service.PermissionHelper
import com.ruko.focus.service.RukoAccessibilityService
import com.ruko.focus.ui.components.AppIconImage
import com.ruko.focus.ui.components.BreathingRing
import com.ruko.focus.ui.components.MemePosterCard
import com.ruko.focus.ui.theme.RukoBlue
import com.ruko.focus.ui.theme.RukoCoral
import com.ruko.focus.ui.theme.RukoEmerald
import com.ruko.focus.ui.theme.RukoSaffron
import com.ruko.focus.ui.theme.RukoTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GateActivity : ComponentActivity() {

    private var pkgState = mutableStateOf("")
    private var appNameState = mutableStateOf("")
    private var passExpiredState = mutableStateOf(false)
    private var isPreviewState = mutableStateOf(false)
    private var triggerToken = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        readExtras(intent)

        // Pressing hardware back acts as resisting the urge (sends back to Home)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isPreviewState.value) {
                    finish()
                } else {
                    resistAndExit(pkgState.value)
                }
            }
        })

        val repo = (application as RukoApplication).repository

        setContent {
            // Friction Gate always uses sleek OLED dark focus canvas
            RukoTheme(forceDark = true) {
                var settings by remember { mutableStateOf(UserSettings()) }
                var attemptNumber by remember { mutableIntStateOf(1) }
                var loaded by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()

                LaunchedEffect(triggerToken.intValue) {
                    settings = repo.prefs.getSettingsOnce()
                    attemptNumber = if (isPreviewState.value) {
                        (triggerToken.intValue % 3) + 1
                    } else {
                        repo.getAttemptNumber(pkgState.value, settings.escalationWindowMinutes)
                    }
                    loaded = true
                }

                if (loaded) {
                    FrictionGateScreen(
                        packageName = pkgState.value,
                        appName = appNameState.value,
                        passExpired = passExpiredState.value,
                        isPreview = isPreviewState.value,
                        attemptNumber = attemptNumber,
                        settings = settings,
                        onResist = { chip, note ->
                            scope.launch {
                                if (!isPreviewState.value) {
                                    repo.logGateEvent(
                                        packageName = pkgState.value,
                                        appName = appNameState.value,
                                        attemptNumber = attemptNumber,
                                        pauseSeconds = RoastEngine.calculatePauseSeconds(
                                            settings.basePauseSeconds,
                                            attemptNumber,
                                            settings.focusSessionActive
                                        ),
                                        duringFocusSession = settings.focusSessionActive,
                                        action = "RESISTED",
                                        intentChip = chip,
                                        intentNote = note
                                    )
                                }
                                if (isPreviewState.value) finish() else resistAndExit(pkgState.value)
                            }
                        },
                        onParkAndLeave = { thoughtText, chip, note ->
                            scope.launch {
                                repo.addParkedThought(thoughtText, appNameState.value)
                                if (!isPreviewState.value) {
                                    repo.logGateEvent(
                                        packageName = pkgState.value,
                                        appName = appNameState.value,
                                        attemptNumber = attemptNumber,
                                        pauseSeconds = RoastEngine.calculatePauseSeconds(
                                            settings.basePauseSeconds,
                                            attemptNumber,
                                            settings.focusSessionActive
                                        ),
                                        duringFocusSession = settings.focusSessionActive,
                                        action = "PARKED_AND_LEFT",
                                        intentChip = chip,
                                        intentNote = note
                                    )
                                }
                                if (isPreviewState.value) finish() else resistAndExit(pkgState.value)
                            }
                        },
                        onOpenWithPass = { minutes, chip, note ->
                            scope.launch {
                                if (!isPreviewState.value) {
                                    val pauseSec = RoastEngine.calculatePauseSeconds(
                                        settings.basePauseSeconds,
                                        attemptNumber,
                                        settings.focusSessionActive
                                    )
                                    repo.grantTimedPass(pkgState.value, minutes)
                                    repo.logGateEvent(
                                        packageName = pkgState.value,
                                        appName = appNameState.value,
                                        attemptNumber = attemptNumber,
                                        pauseSeconds = pauseSec,
                                        duringFocusSession = settings.focusSessionActive,
                                        action = "OPENED",
                                        intentChip = chip,
                                        intentNote = note,
                                        passMinutes = minutes
                                    )
                                    RukoAccessibilityService.suppressTemporarily(pkgState.value, 2500L)
                                }
                                finish()
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readExtras(intent)
        triggerToken.intValue++
    }

    private fun readExtras(intent: Intent?) {
        pkgState.value = intent?.getStringExtra(EXTRA_PACKAGE_NAME) ?: "com.instagram.android"
        appNameState.value = intent?.getStringExtra(EXTRA_APP_NAME) ?: "Instagram"
        passExpiredState.value = intent?.getBooleanExtra(EXTRA_PASS_EXPIRED, false) ?: false
        isPreviewState.value = intent?.getBooleanExtra(EXTRA_IS_PREVIEW, false) ?: false
    }

    private fun resistAndExit(pkg: String) {
        RukoAccessibilityService.suppressTemporarily(pkg, 2200L)
        PermissionHelper.openHomeScreen(this)
        finish()
    }

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_pkg"
        const val EXTRA_APP_NAME = "extra_app_name"
        const val EXTRA_PASS_EXPIRED = "extra_pass_expired"
        const val EXTRA_IS_PREVIEW = "extra_is_preview"
    }
}

@Composable
private fun FrictionGateScreen(
    packageName: String,
    appName: String,
    passExpired: Boolean,
    isPreview: Boolean,
    attemptNumber: Int,
    settings: UserSettings,
    onResist: (String?, String?) -> Unit,
    onParkAndLeave: (String, String?, String?) -> Unit,
    onOpenWithPass: (Int, String?, String?) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val totalPauseSec = remember(settings.basePauseSeconds, attemptNumber, settings.focusSessionActive) {
        RoastEngine.calculatePauseSeconds(
            baseSeconds = settings.basePauseSeconds,
            attemptNumber = attemptNumber,
            focusSessionActive = settings.focusSessionActive
        )
    }

    var remainingSec by remember(totalPauseSec) { mutableIntStateOf(totalPauseSec) }
    var memeSeed by remember { mutableIntStateOf(System.currentTimeMillis().toInt()) }
    var selectedChip by remember { mutableStateOf<String?>(null) }
    var optionalNote by remember { mutableStateOf("") }
    var showParkingDrawer by remember { mutableStateOf(false) }
    var thoughtText by remember { mutableStateOf("") }
    val passOptions = remember(settings.focusSessionActive) {
        RoastEngine.getPassOptions(settings.focusSessionActive)
    }
    var selectedPassMinutes by remember(passOptions) { mutableIntStateOf(passOptions.firstOrNull() ?: 5) }

    val meme = remember(memeSeed, settings.roastLevel, attemptNumber, appName, settings.focusSessionActive) {
        RoastEngine.pickMeme(
            level = settings.roastLevel,
            attemptNumber = attemptNumber,
            appName = appName,
            focusSessionActive = settings.focusSessionActive,
            focusGoal = settings.focusSessionGoal,
            seed = memeSeed
        )
    }

    val ringAccent = when {
        remainingSec == 0 -> RukoEmerald
        attemptNumber >= 3 -> RukoCoral
        attemptNumber == 2 -> RukoSaffron
        else -> RukoBlue
    }

    LaunchedEffect(totalPauseSec) {
        remainingSec = totalPauseSec
        while (remainingSec > 0) {
            delay(1000L)
            remainingSec--
            if (remainingSec == 0) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    val isUnlocked = remainingSec == 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060608))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: app pill + preview indicator + refresh roast button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF1A1A1E),
                    border = BorderStroke(0.8.dp, Color(0xFF2C2C32))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconImage(
                            packageName = packageName,
                            fallbackLabel = appName,
                            size = 22.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPreview) "$appName · Preview" else appName,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                IconButton(onClick = { memeSeed += 7 }) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "New roast",
                        tint = Color(0xFF98989F)
                    )
                }
            }

            if (passExpired) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RukoCoral.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, RukoCoral.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "⏰ Pass khatam bhai! Time to return.",
                        style = MaterialTheme.typography.labelLarge,
                        color = RukoCoral,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Hero Breathing Ring
            BreathingRing(
                remainingSeconds = remainingSec,
                totalSeconds = totalPauseSec,
                accentColor = ringAccent,
                size = 156.dp,
                label = when {
                    isUnlocked -> "Choose wisely"
                    attemptNumber >= 3 -> "Attempt #$attemptNumber · Escalated"
                    else -> "Ruk ja bhai..."
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Original Indian Meme / Hinglish Roast Poster Card
            MemePosterCard(
                meme = meme,
                attemptBadge = if (attemptNumber > 1) "RETRY #$attemptNumber" else "PAUSE ${totalPauseSec}s"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Intent Chips Section ("Why are you opening this?")
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Kyon khol rahe ho?",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoastEngine.intentChips.forEach { chip ->
                        val selected = selectedChip == chip
                        Surface(
                            onClick = {
                                selectedChip = if (selected) null else chip
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            shape = RoundedCornerShape(50),
                            color = if (selected) RukoBlue else Color(0xFF1A1A1E),
                            border = BorderStroke(
                                1.dp,
                                if (selected) RukoBlue else Color(0xFF2C2C32)
                            )
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.Black else Color(0xFFE5E5EA),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = selectedChip != null, enter = fadeIn()) {
                    val comeback = selectedChip?.let { RoastEngine.intentComebacks[it] }.orEmpty()
                    Text(
                        text = "💬 $comeback",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RukoSaffron,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = optionalNote,
                    onValueChange = { if (it.length <= 80) optionalNote = it },
                    placeholder = {
                        Text(
                            "Optional short reason (stays on device)...",
                            color = Color(0xFF6E6E73)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RukoBlue,
                        unfocusedBorderColor = Color(0xFF2C2C32),
                        focusedContainerColor = Color(0xFF121215),
                        unfocusedContainerColor = Color(0xFF121215),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Inline Thought Parking Lot toggle
            Surface(
                onClick = { showParkingDrawer = !showParkingDrawer },
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF141418),
                border = BorderStroke(0.8.dp, Color(0xFF2C2C32)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkAdd,
                        contentDescription = null,
                        tint = RukoSaffron,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Park a thought instead of opening $appName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE5E5EA)
                    )
                }
            }

            AnimatedVisibility(visible = showParkingDrawer, enter = fadeIn() + slideInVertically()) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    OutlinedTextField(
                        value = thoughtText,
                        onValueChange = { thoughtText = it },
                        placeholder = {
                            Text("e.g. Check Rahul's message at 7 PM", color = Color(0xFF6E6E73))
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RukoSaffron,
                            unfocusedBorderColor = Color(0xFF2C2C32),
                            focusedContainerColor = Color(0xFF121215),
                            unfocusedContainerColor = Color(0xFF121215),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (thoughtText.isNotBlank()) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onParkAndLeave(thoughtText, selectedChip, optionalNote)
                            }
                        },
                        enabled = thoughtText.isNotBlank(),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RukoSaffron,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Park & Return to Focus", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pass duration picker (shown once unlocked)
            AnimatedVisibility(visible = isUnlocked, enter = fadeIn() + slideInVertically()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (settings.focusSessionActive) {
                            "Focus mode pass limit (strict)"
                        } else {
                            "Kitne minute ka pass?"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF98989F)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        passOptions.forEach { min ->
                            val selected = selectedPassMinutes == min
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (selected) Color(0xFF2C2C32) else Color(0xFF141418))
                                    .clickable { selectedPassMinutes = min }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${min}m",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) Color.White else Color(0xFF98989F)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Primary thumb-friendly CTA: Go Back Home (bigger & bolder by design)
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onResist(selectedChip, optionalNote)
                },
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RukoEmerald,
                    contentColor = Color.Black
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isPreview) "Chhod, close preview" else "Chhod, wapas chal",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Secondary subtle CTA: Open with timed pass
            OutlinedButton(
                onClick = { onOpenWithPass(selectedPassMinutes, selectedChip, optionalNote) },
                enabled = isUnlocked,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (isUnlocked) Color(0xFF3A3A40) else Color(0xFF1E1E22)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (isUnlocked) {
                        "Open $appName for $selectedPassMinutes min"
                    } else {
                        "Wait ${remainingSec}s to unlock"
                    },
                    color = if (isUnlocked) Color(0xFFD1D1D6) else Color(0xFF5A5A60),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tiny privacy reassurance footer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = Color(0xFF5A5A60),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "100% on-device · Zero data leaves your phone",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Normal,
                        letterSpacing = 0.sp
                    ),
                    color = Color(0xFF5A5A60),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
