package com.expiryhub.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expiryhub.app.domain.model.*
import java.time.format.DateTimeFormatter
import java.time.Duration
import java.time.LocalDateTime
import kotlinx.coroutines.delay
import coil.compose.AsyncImage
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun HomeScreen(padding: PaddingValues, onAdd: () -> Unit, onEdit: (String) -> Unit, vm: HomeViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle(); var filters by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().padding(padding)) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp,16.dp,16.dp,96.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("ExpiryHub", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold); Text("Everything important, before it expires", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusCard("Expired",state.expired,MaterialTheme.colorScheme.error,Modifier.weight(1f))
                StatusCard("Soon",state.soon,MaterialTheme.colorScheme.tertiary,Modifier.weight(1f))
                StatusCard("Active",state.active,MaterialTheme.colorScheme.primary,Modifier.weight(1f)) } }
            item { OutlinedTextField(state.query.text, vm::search, Modifier.fillMaxWidth(), placeholder={Text("Search name or note")},
                leadingIcon={Icon(Icons.Outlined.Search,null)}, trailingIcon={IconButton({filters=!filters}){Icon(Icons.Outlined.Tune,null)}} ,singleLine=true) }
            item { AnimatedVisibility(filters) { FilterPanel(state.query, vm::category, vm::status, vm::sort) } }
            when { state.loading -> item { Box(Modifier.fillParentMaxHeight(.5f), contentAlignment=Alignment.Center){CircularProgressIndicator()} }
                state.error != null -> item { MessageState(Icons.Outlined.ErrorOutline,"Unable to load",state.error!!) }
                state.items.isEmpty() -> item { MessageState(Icons.Outlined.Inventory2,"No items yet","Add an item or change your filters") }
                else -> items(state.items,key={it.id}) { item -> ItemCard(item,state.datePattern,{onEdit(item.id)},{vm.delete(item)}) } }
        }
        FloatingActionButton(onAdd, Modifier.align(Alignment.BottomEnd).padding(20.dp)) { Icon(Icons.Outlined.Add,"Add item") }
    }
}

@Composable private fun StatusCard(label:String,count:Int,color:androidx.compose.ui.graphics.Color,modifier:Modifier){ Card(modifier){Column(Modifier.padding(12.dp)){Text(count.toString(),style=MaterialTheme.typography.headlineSmall,color=color,fontWeight=FontWeight.Bold);Text(label,style=MaterialTheme.typography.labelMedium)}}}
@Composable private fun FilterPanel(q: com.expiryhub.app.domain.usecase.ItemQuery, category:(Category?)->Unit,status:(ItemStatus?)->Unit,sort:(ItemSort)->Unit){
    var catMenu by remember{ mutableStateOf(false)}; var statusMenu by remember{ mutableStateOf(false)}; var sortMenu by remember{ mutableStateOf(false)}
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
        Box{FilterChip(q.category!=null,{catMenu=true},{Text(q.category?.title?:"Category")});DropdownMenu(catMenu,{catMenu=false}){DropdownMenuItem({Text("All")},{category(null);catMenu=false});Category.entries.forEach{c->DropdownMenuItem({Text(c.title)},{category(c);catMenu=false})}}}
        Box{FilterChip(q.status!=null,{statusMenu=true},{Text(q.status?.name?.replace('_',' ')?:"Status")});DropdownMenu(statusMenu,{statusMenu=false}){DropdownMenuItem({Text("All")},{status(null);statusMenu=false});ItemStatus.entries.forEach{s->DropdownMenuItem({Text(s.name.replace('_',' '))},{status(s);statusMenu=false})}}}
        Box{AssistChip({sortMenu=true},{Text("Sort")},leadingIcon={Icon(Icons.Outlined.Sort,null)});DropdownMenu(sortMenu,{sortMenu=false}){ItemSort.entries.forEach{s->DropdownMenuItem({Text(s.name.replace('_',' '))},{sort(s);sortMenu=false})}}}
    }
}
@Composable private fun ItemCard(item:ExpiryItem,datePattern:String,onEdit:()->Unit,onDelete:()->Unit){ var menu by remember{mutableStateOf(false)}; Card(onClick=onEdit,Modifier.fillMaxWidth()){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){
    if(item.photoPath!=null)AsyncImage(item.photoPath,null,Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)),contentScale=ContentScale.Crop) else Icon(when(item.category){Category.FOOD->Icons.Outlined.Restaurant;Category.MEDICINE->Icons.Outlined.Medication;Category.COSMETICS->Icons.Outlined.Spa;Category.VEHICLE_INSURANCE->Icons.Outlined.DirectionsCar;else->Icons.Outlined.Inventory2},null,Modifier.size(32.dp),tint=MaterialTheme.colorScheme.primary)
    Column(Modifier.weight(1f).padding(horizontal=16.dp)){Text(item.name,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis);Text(item.customCategory?:item.category.title,style=MaterialTheme.typography.bodySmall);Text(item.expiryDate.format(DateTimeFormatter.ofPattern(datePattern)) + (item.expiryDateTime?.let{" • "+it.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))}?:""),color=when(item.status()){ItemStatus.EXPIRED->MaterialTheme.colorScheme.error;ItemStatus.EXPIRING_SOON->MaterialTheme.colorScheme.tertiary;else->MaterialTheme.colorScheme.primary});item.expiryDateTime?.let{Countdown(it)}}
    Box{IconButton({menu=true}){Icon(Icons.Outlined.MoreVert,null)};DropdownMenu(menu,{menu=false}){DropdownMenuItem({Text("Delete")},{menu=false;onDelete()},leadingIcon={Icon(Icons.Outlined.Delete,null)})}}
}}}
@Composable private fun Countdown(expiry:LocalDateTime){var now by remember{mutableStateOf(LocalDateTime.now())};LaunchedEffect(expiry){while(true){now=LocalDateTime.now();delay(1_000)}};val d=Duration.between(now,expiry);val past=d.isNegative;val seconds=kotlin.math.abs(d.seconds);val text=when{seconds>=86400->"${seconds/86400} days remaining";seconds>=3600->"${seconds/3600}h ${(seconds%3600)/60}m remaining";seconds>=60->"${seconds/60}m ${seconds%60}s remaining";else->"${seconds}s remaining"};Text(if(past)"Expired ${text.removeSuffix(" remaining")} ago" else text,style=MaterialTheme.typography.labelMedium,color=if(past)MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)}
@Composable private fun MessageState(icon:androidx.compose.ui.graphics.vector.ImageVector,title:String,body:String){Column(Modifier.fillMaxWidth().padding(48.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(icon,null,Modifier.size(56.dp),tint=MaterialTheme.colorScheme.primary);Spacer(Modifier.height(12.dp));Text(title,fontWeight=FontWeight.Bold);Text(body,color=MaterialTheme.colorScheme.onSurfaceVariant)}}
