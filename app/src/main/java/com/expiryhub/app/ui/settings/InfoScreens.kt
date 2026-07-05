package com.expiryhub.app.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable fun PrivacyScreen(back:()->Unit)=InfoPage("Privacy Policy",back,"""ExpiryHub works entirely offline. All item data and optional photos are stored locally on your device.

The app does not send data to any server, and does not sell, share, track, or analyze your data. It has no accounts, advertisements, analytics, or cloud services.

You are responsible for protecting any backup files you export. Exported files may contain the details you entered.

ExpiryHub is a date-reminder tool only. You are responsible for the accuracy of entered information and for acting on reminders. It is not an official document, medical, financial, or identity manager.

Notification permission is used only to show expiry reminders. Photo access is requested only when you choose a photo through the system picker.

Biometric and device-credential authentication is performed by Android. ExpiryHub never receives or stores fingerprint, face, PIN, pattern, or password data.""")
@Composable fun TermsScreen(back:()->Unit)=InfoPage("Terms of Use",back,"""By using ExpiryHub, you agree to use it as a reminder tool only.

You are responsible for entering accurate information, reviewing expiry dates, maintaining exported backups, and taking any required action. Notifications may be delayed or unavailable because of device settings, battery optimization, permissions, or operating-system behavior.

ExpiryHub does not provide medical, legal, insurance, financial, identity, or official-document advice. Do not rely on it as the only record for safety-critical or legally required deadlines.

The app is provided without a guarantee that reminders will always be delivered at an exact time. To the extent permitted by applicable law, the developer is not liable for loss caused by incorrect entries, missed reminders, deleted local data, or unsecured exported backups.

If you do not accept these terms, do not use the app.""")
@Composable fun AboutScreen(back:()->Unit)=InfoPage("About",back,"""ExpiryHub 1.0.0

An offline-first expiry tracker for food, medicine, cosmetics, household products, insurance, warranties, and custom items.

No account. No ads. No tracking. Your data stays yours.""")
@OptIn(ExperimentalMaterial3Api::class) @Composable private fun InfoPage(title:String,back:()->Unit,text:String){Scaffold(topBar={TopAppBar({Text(title)},navigationIcon={IconButton(back){Icon(Icons.Outlined.ArrowBack,null)}})}){p->Text(text,Modifier.padding(p).padding(20.dp).verticalScroll(rememberScrollState()),style=MaterialTheme.typography.bodyLarge)}}
