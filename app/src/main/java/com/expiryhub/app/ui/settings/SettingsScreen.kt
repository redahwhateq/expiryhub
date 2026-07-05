package com.expiryhub.app.ui.settings

import android.Manifest
import android.os.Build
import android.app.KeyguardManager
import android.content.Context
import androidx.biometric.BiometricManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expiryhub.app.data.settings.ThemeMode

@Composable
fun SettingsScreen(padding:PaddingValues,vm:SettingsViewModel,onPrivacy:()->Unit,onTerms:()->Unit,onAbout:()->Unit){
    val context=LocalContext.current
    val s by vm.settings.collectAsStateWithLifecycle();val message by vm.message.collectAsStateWithLifecycle();var themeMenu by remember{mutableStateOf(false)};var dateMenu by remember{mutableStateOf(false)};var deleteDialog by remember{mutableStateOf(false)}
    var exportCsv by remember{mutableStateOf(false)};var lockUnavailable by remember{mutableStateOf(false)}
    val create=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(if(exportCsv)"text/csv" else "application/json")){it?.let{u->vm.export(u,exportCsv)}}
    val open=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){it?.let(vm::import)}
    val notificationPermission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->vm.notifications(granted)}
    message?.let{LaunchedEffect(it){vm.clearMessage()}}
    if(deleteDialog)AlertDialog({deleteDialog=false},{TextButton({vm.deleteAll();deleteDialog=false}){Text("Delete",color=MaterialTheme.colorScheme.error)}},dismissButton={TextButton({deleteDialog=false}){Text("Cancel")}},title={Text("Delete all data?")},text={Text("This cannot be undone. Export a backup first if needed.")})
    if(lockUnavailable)AlertDialog({lockUnavailable=false},{TextButton({lockUnavailable=false}){Text("OK")}},title={Text("Screen lock required")},text={Text("Set up a fingerprint, face unlock, PIN, pattern, or password in Android settings first.")})
    LazyColumn(Modifier.fillMaxSize().padding(padding),contentPadding=PaddingValues(16.dp,16.dp,16.dp,32.dp)){
        item{Text("Settings",style=MaterialTheme.typography.headlineMedium);Spacer(Modifier.height(16.dp));Section("Appearance")}
        item{Box{SettingRow(Icons.Outlined.DarkMode,"Theme",s.theme.name,onClick={themeMenu=true});DropdownMenu(themeMenu,{themeMenu=false}){ThemeMode.entries.forEach{v->DropdownMenuItem({Text(v.name.lowercase().replaceFirstChar(Char::uppercase))},{vm.theme(v);themeMenu=false})}}}}
        item{SettingRow(Icons.Outlined.Language,"Language","System (device language)",onClick={}) }
        item{Box{SettingRow(Icons.Outlined.DateRange,"Date format",s.datePattern,onClick={dateMenu=true});DropdownMenu(dateMenu,{dateMenu=false}){listOf("dd MMM yyyy","dd/MM/yyyy","MM/dd/yyyy","yyyy-MM-dd").forEach{v->DropdownMenuItem({Text(v)},{vm.date(v);dateMenu=false})}}}}
        item{Section("Privacy");SwitchRow("Biometric or device lock",s.appLock){enabled->
            val available=if(Build.VERSION.SDK_INT>=30)BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)==BiometricManager.BIOMETRIC_SUCCESS else (context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager).isDeviceSecure||BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)==BiometricManager.BIOMETRIC_SUCCESS
            if(!enabled||available)vm.appLock(enabled) else lockUnavailable=true}}
        item{Section("Reminders");SwitchRow("Enable notifications",s.notifications){enabled->if(enabled&&Build.VERSION.SDK_INT>=33)notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) else vm.notifications(enabled)}}
        items(listOf(30,14,7,1,0)){day->SwitchRow(if(day==0)"On expiry day" else "$day day${if(day==1)"" else "s"} before",day in s.reminderDays){vm.reminder(day,it)}}
        item{SwitchRow("About 1 hour before",60 in s.reminderMinutes){vm.minuteReminder(60,it)}}
        item{SwitchRow("About 30 minutes before",30 in s.reminderMinutes){vm.minuteReminder(30,it)}}
        item{SwitchRow("After expiry",s.notifyAfter,vm::after);Section("Local backup")}
        item{SettingRow(Icons.Outlined.Upload,"Export JSON","Portable full backup",onClick={exportCsv=false;create.launch("expiryhub-backup.json")})}
        item{SettingRow(Icons.Outlined.TableView,"Export CSV","Spreadsheet-compatible",onClick={exportCsv=true;create.launch("expiryhub-items.csv")})}
        item{SettingRow(Icons.Outlined.Download,"Import JSON or CSV","Replaces current items",onClick={open.launch(arrayOf("application/json","text/csv","text/plain"))})}
        item{SettingRow(Icons.Outlined.DeleteForever,"Delete all data","Permanent",{deleteDialog=true},true);Section("Information")}
        item{SettingRow(Icons.Outlined.PrivacyTip,"Privacy policy","Stored on-device only",onPrivacy)}
        item{SettingRow(Icons.Outlined.Gavel,"Terms of use","Reminder tool terms",onTerms)}
        item{SettingRow(Icons.Outlined.Info,"About ExpiryHub","Version 1.0.0",onAbout)}
    }
}
@Composable private fun Section(text:String){Text(text,style=MaterialTheme.typography.titleSmall,color=MaterialTheme.colorScheme.primary,modifier=Modifier.padding(top=20.dp,bottom=8.dp))}
@Composable private fun SettingRow(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,subtitle:String,onClick:()->Unit,danger:Boolean=false){Row(Modifier.fillMaxWidth().clickable(onClick=onClick).padding(vertical=12.dp),verticalAlignment=Alignment.CenterVertically){Icon(icon,null,tint=if(danger)MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant);Column(Modifier.weight(1f).padding(horizontal=16.dp)){Text(title,color=if(danger)MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface);Text(subtitle,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)};Icon(Icons.Outlined.ChevronRight,null)}}
@Composable private fun SwitchRow(title:String,checked:Boolean,onChange:(Boolean)->Unit){Row(Modifier.fillMaxWidth().padding(vertical=8.dp),verticalAlignment=Alignment.CenterVertically){Text(title,Modifier.weight(1f));Switch(checked,onChange)}}
