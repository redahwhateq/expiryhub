package com.expiryhub.app.ui.edit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expiryhub.app.domain.model.Category
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(onBack:()->Unit, vm:EditViewModel= hiltViewModel()){
    val s by vm.state.collectAsStateWithLifecycle(); val context= LocalContext.current; var categoryMenu by remember{mutableStateOf(false)}
    val photo=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->uri?.let(vm::selectPhoto)}
    LaunchedEffect(s.saved){if(s.saved)onBack()}
    Scaffold(topBar={TopAppBar({Text(if(s.name.isBlank())"Add item" else "Edit item")},navigationIcon={IconButton(onBack){Icon(Icons.Outlined.ArrowBack,null)}})}){padding->
        Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(14.dp)){
            OutlinedTextField(s.name,{v->vm.update{it.copy(name=v)}},Modifier.fillMaxWidth(),label={Text("Item name *")},singleLine=true)
            Box{OutlinedTextField(s.customCategory.takeIf{s.category==Category.OTHER}?:s.category.title,{},Modifier.fillMaxWidth(),readOnly=true,label={Text("Category *")},trailingIcon={IconButton({categoryMenu=true}){Icon(Icons.Outlined.ArrowDropDown,null)}});DropdownMenu(categoryMenu,{categoryMenu=false}){Category.entries.forEach{c->DropdownMenuItem({Text(c.title)},{vm.update{it.copy(category=c)};categoryMenu=false})}}}
            if(s.category==Category.OTHER)OutlinedTextField(s.customCategory,{v->vm.update{it.copy(customCategory=v)}},Modifier.fillMaxWidth(),label={Text("Custom category *")})
            OutlinedTextField(s.expiry.toString(),{},Modifier.fillMaxWidth(),readOnly=true,label={Text("Expiry date *")},trailingIcon={IconButton({val d=s.expiry;DatePickerDialog(context,{_,y,m,day->vm.update{it.copy(expiry=LocalDate.of(y,m+1,day))}},d.year,d.monthValue-1,d.dayOfMonth).show()}){Icon(Icons.Outlined.CalendarMonth,null)}})
            OutlinedTextField(
                value = s.expiryTime?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "Not set",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                label = { Text("Expiry time (optional)") },
                trailingIcon = {
                    Row {
                        if (s.expiryTime != null) IconButton(onClick = { vm.update { it.copy(expiryTime = null) } }) {
                            Icon(Icons.Outlined.Clear, "Clear time")
                        }
                        IconButton(onClick = {
                            val time = s.expiryTime ?: LocalTime.of(23, 59)
                            TimePickerDialog(context, { _, hour, minute ->
                                vm.update { it.copy(expiryTime = LocalTime.of(hour, minute)) }
                            }, time.hour, time.minute, true).show()
                        }) { Icon(Icons.Outlined.Schedule, "Choose time") }
                    }
                },
            )
            OutlinedTextField(s.quantity,{v->vm.update{it.copy(quantity=v.filter(Char::isDigit))}},Modifier.fillMaxWidth(),label={Text("Quantity (optional)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
            OutlinedTextField(s.note,{v->vm.update{it.copy(note=v)}},Modifier.fillMaxWidth(),label={Text("Note (optional)")},minLines=3)
            OutlinedButton({photo.launch("image/*")},Modifier.fillMaxWidth()){Icon(Icons.Outlined.Image,null);Spacer(Modifier.width(8.dp));Text(if(s.photoPath==null)"Choose photo (optional)" else "Replace photo")}
            if(s.photoPath!=null)TextButton(vm::removePhoto,Modifier.fillMaxWidth()){Icon(Icons.Outlined.Delete,null);Spacer(Modifier.width(8.dp));Text("Remove photo")}
            s.error?.let{Text(it,color=MaterialTheme.colorScheme.error)}
            Button(vm::save,Modifier.fillMaxWidth(),enabled=!s.loading){if(s.loading)CircularProgressIndicator(Modifier.size(20.dp),strokeWidth=2.dp) else {Icon(Icons.Outlined.Save,null);Spacer(Modifier.width(8.dp));Text("Save")}}
        }
    }
}
