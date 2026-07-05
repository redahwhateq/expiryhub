package com.expiryhub.app

import android.os.Bundle
import android.app.KeyguardManager
import android.content.Context
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.expiryhub.app.data.settings.ThemeMode
import com.expiryhub.app.notification.ReminderWorker
import com.expiryhub.app.ui.ExpiryHubApp
import com.expiryhub.app.ui.settings.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderWorker.schedule(this)
        setContent {
            val vm: SettingsViewModel = hiltViewModel()
            val settings by vm.settingsOrNull.collectAsState()
            if (settings == null) { Surface(Modifier.fillMaxSize()) { Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() } }; return@setContent }
            val currentSettings = settings!!
            val dark = when(currentSettings.theme) { ThemeMode.DARK -> true; ThemeMode.LIGHT -> false; ThemeMode.SYSTEM -> isSystemInDarkTheme() }
            val colors = if (dark) darkColorScheme(primary = Color(0xFF54DBC8), secondary = Color(0xFFB1CCC6))
                else lightColorScheme(primary = Color(0xFF006A60), secondary = Color(0xFF4A635E), tertiary = Color(0xFF456179))
            MaterialTheme(colorScheme = colors, typography = Typography()) {
                AppLockGate(enabled = currentSettings.appLock, activity = this,
                    onUnavailable = { vm.appLock(false) }) { ExpiryHubApp(vm) }
            }
        }
    }
}

@Composable
private fun AppLockGate(enabled: Boolean, activity: MainActivity, onUnavailable: () -> Unit, content: @Composable () -> Unit) {
    var unlocked by rememberSaveable { mutableStateOf(!enabled) }
    var message by remember { mutableStateOf<String?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    fun requestAuthentication() = activity.authenticate(
        onSuccess = { unlocked = true; message = null },
        onError = { message = it },
    )
    LaunchedEffect(enabled) {
        unlocked = !enabled
        if (enabled && activity.canAuthenticateForAppLock()) requestAuthentication()
        else if (enabled) { unlocked = true; onUnavailable() }
    }
    DisposableEffect(lifecycleOwner, enabled) {
        val observer = LifecycleEventObserver { _, event ->
            if (enabled && event == Lifecycle.Event.ON_STOP) unlocked = false
            if (enabled && event == Lifecycle.Event.ON_START && !unlocked) requestAuthentication()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    if (!enabled || unlocked) content() else Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Icon(Icons.Outlined.Fingerprint, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(20.dp)); Text("ExpiryHub is locked", style = MaterialTheme.typography.headlineSmall)
            Text(message ?: "Authenticate with biometrics or your device screen lock", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp)); Button(::requestAuthentication) { Text("Unlock") }
        }
    }
}

private fun MainActivity.authenticate(onSuccess: () -> Unit, onError: (String) -> Unit) {
    val authenticators = if (android.os.Build.VERSION.SDK_INT >= 30)
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
    else BiometricManager.Authenticators.BIOMETRIC_WEAK
    val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()
        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) = onError(errString.toString())
    })
    val builder = BiometricPrompt.PromptInfo.Builder().setTitle("Unlock ExpiryHub").setSubtitle("Use biometrics or your device screen lock")
    if (android.os.Build.VERSION.SDK_INT >= 30) builder.setAllowedAuthenticators(authenticators)
    else builder.setDeviceCredentialAllowed(true)
    prompt.authenticate(builder.build())
}

fun MainActivity.canAuthenticateForAppLock(): Boolean = if (android.os.Build.VERSION.SDK_INT >= 30) {
    BiometricManager.from(this).canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
    ) == BiometricManager.BIOMETRIC_SUCCESS
} else {
    (getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager).isDeviceSecure ||
        BiometricManager.from(this).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
}
