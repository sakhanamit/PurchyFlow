package com.sugarcane.purchyflow

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.sugarcane.purchyflow.security.BiometricAuthManager
import com.sugarcane.purchyflow.ui.i18n.LanguagePrefs
import com.sugarcane.purchyflow.ui.i18n.LocalAppStrings
import com.sugarcane.purchyflow.ui.i18n.appStringsFor
import com.sugarcane.purchyflow.ui.screens.AppLockScreen
import com.sugarcane.purchyflow.ui.screens.HomeScreen
import com.sugarcane.purchyflow.ui.screens.WelcomeScreen
import com.sugarcane.purchyflow.ui.theme.PurchyFlowTheme
import com.sugarcane.purchyflow.ui.viewmodel.PurchyViewModel
import com.sugarcane.purchyflow.ui.viewmodel.PurchyViewModelFactory
import kotlinx.coroutines.delay

class MainActivity : FragmentActivity() {

    companion object {
        private const val PERMISSIONS_REQUEST_CODE = 1001
    }

    private val viewModel: PurchyViewModel by viewModels {
        val app = application as PurchyApplication
        PurchyViewModelFactory(app.repository)
    }

    private var isAppUnlockedState = mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleIntent(intent)

        val prefs = getSharedPreferences("purchyflow_prefs", Context.MODE_PRIVATE)
        val isBiometricEnabled = BiometricAuthManager.isBiometricLockEnabled(this)
        isAppUnlockedState.value = !isBiometricEnabled

        setContent {
            PurchyFlowTheme {
                val isPermissionGranted by viewModel.isPermissionGranted.collectAsState()
                val hasSmsPermission by viewModel.hasSmsPermission.collectAsState()
                val isNotificationListenerEnabled by viewModel.isNotificationListenerEnabled.collectAsState()
                val showNotificationDisclosure by viewModel.showNotificationDisclosure.collectAsState()
                var hasSeenWelcome by remember {
                    mutableStateOf(prefs.getBoolean("has_seen_welcome", false))
                }
                val isUnlocked by remember { isAppUnlockedState }
                var showSplash by remember { mutableStateOf(true) }
                var currentLanguage by remember { mutableStateOf(LanguagePrefs.getLanguage(this@MainActivity)) }

                LaunchedEffect(Unit) {
                    delay(1150L)
                    showSplash = false
                }

                CompositionLocalProvider(LocalAppStrings provides appStringsFor(currentLanguage)) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!isUnlocked) {
                        AppLockScreen(
                            onUnlockClick = { triggerBiometricUnlock() }
                        )
                    } else if (!hasSeenWelcome) {
                        WelcomeScreen(
                            isPermissionGranted = isPermissionGranted,
                            hasSmsPermission = hasSmsPermission,
                            hasNotificationAccess = isNotificationListenerEnabled,
                            onRequestPermission = { requestRequiredPermissions() },
                            onContinueToHome = {
                                prefs.edit().putBoolean("has_seen_welcome", true).apply()
                                hasSeenWelcome = true
                            }
                        )

                        if (showNotificationDisclosure) {
                            androidx.compose.material3.AlertDialog(
                                onDismissRequest = { viewModel.dismissNotificationDisclosure() },
                                title = {
                                    Text(
                                        text = "Notification Access Disclosure",
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                },
                                text = {
                                    Text(
                                        text = "PurchyFlow uses Notification Access solely to read incoming sugarcane token (CANEDEPTT) and sugar mill weighment alerts so your 2-day deadlines and mill weights are tracked automatically.\n\n" +
                                            "• Strictly Offline: All processing happens on your device with zero internet access.\n" +
                                            "• Zero Retention of Other Alerts: Bank OTPs, personal chats, and non-mill notifications are discarded immediately in memory and never stored or shared.",
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp
                                    )
                                },
                                confirmButton = {
                                    androidx.compose.material3.Button(
                                        onClick = { viewModel.proceedToNotificationSettings(this@MainActivity) },
                                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                            containerColor = com.sugarcane.purchyflow.ui.theme.ModernTonalEmerald
                                        )
                                    ) {
                                        Text("Open Settings", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                    }
                                },
                                dismissButton = {
                                    androidx.compose.material3.TextButton(
                                        onClick = { viewModel.dismissNotificationDisclosure() }
                                    ) {
                                        Text("Not Now")
                                    }
                                }
                            )
                        }
                    } else {
                        HomeScreen(
                            viewModel = viewModel,
                            currentLanguage = currentLanguage,
                            onSelectLanguage = { newLang ->
                                LanguagePrefs.setLanguage(this@MainActivity, newLang)
                                currentLanguage = newLang
                            },
                            onRequestSmsPermission = { requestRequiredPermissions() },
                            onOpenWelcome = { hasSeenWelcome = false }
                        )
                    }

                    AnimatedVisibility(
                        visible = showSplash,
                        exit = fadeOut(animationSpec = tween(durationMillis = 320))
                    ) {
                        LaunchSplashScreen()
                    }
                }
                }
            }
        }

        if (isBiometricEnabled) {
            triggerBiometricUnlock()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.checkPermissions(this)

        if (BiometricAuthManager.isBiometricLockEnabled(this) && !isAppUnlockedState.value) {
            triggerBiometricUnlock()
        }
    }

    private fun triggerBiometricUnlock() {
        if (!BiometricAuthManager.canAuthenticate(this)) {
            isAppUnlockedState.value = true
            return
        }

        BiometricAuthManager.promptAuthentication(
            activity = this,
            title = "Unlock PurchyFlow",
            subtitle = "Authenticate to access sugarcane records",
            onSuccess = {
                isAppUnlockedState.value = true
            },
            onError = { errMsg ->
                Toast.makeText(this, "Authentication failed: $errMsg", Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        intent?.getStringExtra("test_sms")?.let { sms ->
            viewModel.processManualMessage(sms, this)
        }
    }

    private fun requestRequiredPermissions() {
        val permsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            permsToRequest.add(Manifest.permission.READ_SMS)
        }
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }

        if (permsToRequest.isNotEmpty()) {
            androidx.core.app.ActivityCompat.requestPermissions(
                this,
                permsToRequest.toTypedArray(),
                PERMISSIONS_REQUEST_CODE
            )
        } else {
            viewModel.openNotificationDisclosure()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSIONS_REQUEST_CODE) {
            viewModel.checkPermissions(this)
            if (!viewModel.isPermissionGranted.value) {
                viewModel.openNotificationDisclosure()
            }
        }
    }
}

@Composable
private fun LaunchSplashScreen() {
    val logoScale = remember { Animatable(0.84f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
        )
    }
    LaunchedEffect(Unit) {
        contentAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF065F46),
                        Color(0xFF064E3B),
                        Color(0xFF022C22)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .alpha(contentAlpha.value)
                .padding(horizontal = 32.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_purchyflow_logo),
                contentDescription = "PurchyFlow Logo",
                modifier = Modifier
                    .size(116.dp)
                    .scale(logoScale.value)
                    .shadow(20.dp, RoundedCornerShape(28.dp), spotColor = Color(0x66000000))
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.5.dp, Color(0x446EE7B7), RoundedCornerShape(28.dp))
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "PurchyFlow",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Sugarcane Token & Mill Dispatch",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFA7F3D0)
            )
        }

        Text(
            text = "100% Offline • Encrypted Local Ledger",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6EE7B7).copy(alpha = 0.78f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
                .alpha(contentAlpha.value)
        )
    }
}
