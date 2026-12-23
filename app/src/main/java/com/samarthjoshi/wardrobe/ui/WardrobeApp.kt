package com.samarthjoshi.wardrobe.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.samarthjoshi.wardrobe.WardrobeViewModel
import com.samarthjoshi.wardrobe.data.*
import com.samarthjoshi.wardrobe.recommendation.WardrobeRecommender
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

private val Paper=Color(0xFFFAF9F6);private val Ink=Color(0xFF191919);private val Muted=Color(0xFF77736D);private val Soft=Color(0xFFF0EEE9);private val Rule=Color(0xFFE9E6E0)
@Composable fun WardrobeTheme(content:@Composable ()->Unit){MaterialTheme(colorScheme=lightColorScheme(primary=Ink,onPrimary=Color.White,background=Paper,onBackground=Ink,surface=Color.White,onSurface=Ink,secondary=Muted,outline=Rule),typography=Typography(headlineLarge=androidx.compose.ui.text.TextStyle(fontSize=31.sp,fontWeight=FontWeight.SemiBold,letterSpacing=(-1).sp),headlineMedium=androidx.compose.ui.text.TextStyle(fontSize=24.sp,fontWeight=FontWeight.SemiBold),titleLarge=androidx.compose.ui.text.TextStyle(fontSize=18.sp,fontWeight=FontWeight.SemiBold),bodyLarge=androidx.compose.ui.text.TextStyle(fontSize=15.sp),bodyMedium=androidx.compose.ui.text.TextStyle(fontSize=13.sp)),content=content)}
private enum class Tab(val title:String){HOME("Home"),COLLECTIONS("Collections"),OUTFITS("Outfits"),ACTIVITY("Activity"),SETTINGS("Settings")}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun WardrobeApp(vm:WardrobeViewModel){
 val wardrobeItems by vm.items.collectAsState();val collections by vm.collections.collectAsState();val outfits by vm.outfits.collectAsState();val activity by vm.activity.collectAsState();val count by vm.count.collectAsState();val message by vm.message.collectAsState()
 var tab by remember{mutableStateOf(Tab.HOME)};var search by remember{mutableStateOf("")};var collection by remember{mutableStateOf("All")};var editor by remember{mutableStateOf(false)};var editing by remember{mutableStateOf<WardrobeItem?>(null)};var detail by remember{mutableStateOf<WardrobeItem?>(null)};var addCollection by remember{mutableStateOf(false)};var addOutfit by remember{mutableStateOf(false)};var pendingImage by remember{mutableStateOf<Uri?>(null)}
 val context=LocalContext.current;val snack=remember{SnackbarHostState()}
 LaunchedEffect(message){message?.let{snack.showSnackbar(it);vm.clearMessage()}}
 val gallery=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null){pendingImage=uri;editor=true}}
 var cameraFile by remember{mutableStateOf<File?>(null)}
 val camera=rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()){ok->if(ok){pendingImage=cameraFile?.let{Uri.fromFile(it)};editor=true}}
 Scaffold(containerColor=Paper,snackbarHost={SnackbarHost(snack)},bottomBar={NavigationBar(containerColor=Color.White,tonalElevation=0.dp){
  val icons=listOf(Icons.Rounded.Home,Icons.Rounded.GridView,Icons.Rounded.Checkroom,Icons.Rounded.History,Icons.Rounded.Settings)
  Tab.entries.forEachIndexed{index,t->NavigationBarItem(selected=tab==t,onClick={tab=t},icon={Icon(icons[index],null)},label={Text(t.title,fontSize=10.sp)},colors=NavigationBarItemDefaults.colors(selectedIconColor=Ink,selectedTextColor=Ink,indicatorColor=Soft,unselectedIconColor=Muted))}
 }},floatingActionButton={if(tab==Tab.HOME||tab==Tab.COLLECTIONS)ExtendedFloatingActionButton(onClick={editing=null;pendingImage=null;editor=true},containerColor=Ink,contentColor=Color.White,shape=RoundedCornerShape(18.dp)){Icon(Icons.Rounded.Add,null);Spacer(Modifier.width(8.dp));Text("Add item")}}){padding->
  when(tab){Tab.HOME->HomeScreen(wardrobeItems,count,search,{search=it},{detail=it},{tab=Tab.COLLECTIONS});Tab.COLLECTIONS->CollectionsScreen(wardrobeItems,collections,collection,{collection=it},search,{search=it},{detail=it},{addCollection=true});Tab.OUTFITS->OutfitsScreen(outfits,wardrobeItems,{addOutfit=true},vm::rank,vm::learnPreference,vm.preferenceFeedbackCount);Tab.ACTIVITY->ActivityScreen(activity);Tab.SETTINGS->SettingsScreen(wardrobeItems,outfits,collections.size)}
 }
 if(editor)ItemEditor(editing,collections,pendingImage,{editor=false;editing=null;pendingImage=null},{gallery.launch("image/*")},{
  val dir=File(context.cacheDir,"camera").apply{mkdirs()};val file=File(dir,"capture-"+System.currentTimeMillis()+".jpg");cameraFile=file
  camera.launch(FileProvider.getUriForFile(context,context.packageName+".files",file))
 }){n,c,cat,b,col,d,t->vm.save(editing?.id,n,c,cat,b,col,d,t,pendingImage,editing?.imagePath?:""){editor=false;editing=null;pendingImage=null}}
 detail?.let{item->ItemDetail(item,{detail=null},{editing=item;detail=null;pendingImage=null;editor=true},{vm.favorite(item);detail=null},{vm.worn(item);detail=null},{vm.archive(item);detail=null},{vm.delete(item);detail=null})}
 if(addCollection)NameDialog("New collection","Collection name",{addCollection=false}){vm.addCollection(it);addCollection=false}
 if(addOutfit)OutfitDialog(wardrobeItems,{addOutfit=false}){n,ids,notes->vm.outfit(n,ids,notes);addOutfit=false}
}
@Composable private fun Header(title:String,subtitle:String?=null){Column(Modifier.fillMaxWidth().padding(start=22.dp,end=22.dp,top=24.dp,bottom=16.dp)){Text(title,style=MaterialTheme.typography.headlineLarge);subtitle?.let{Spacer(Modifier.height(4.dp));Text(it,color=Muted,style=MaterialTheme.typography.bodyMedium)}}}
@Composable private fun SearchBox(value:String,onChange:(String)->Unit){Row(Modifier.fillMaxWidth().padding(horizontal=20.dp).clip(RoundedCornerShape(14.dp)).background(Soft).padding(horizontal=14.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Rounded.Search,null,tint=Muted,modifier=Modifier.size(19.dp));Spacer(Modifier.width(9.dp));Box(Modifier.weight(1f)){if(value.isEmpty())Text("Search your collection",color=Muted);BasicTextField(value,onChange,singleLine=true,modifier=Modifier.fillMaxWidth())};if(value.isNotEmpty())IconButton(onClick={onChange("")},modifier=Modifier.size(22.dp)){Icon(Icons.Rounded.Close,null,tint=Muted)}}}
@Composable private fun Stat(label:String,value:String,modifier:Modifier=Modifier){Column(modifier.clip(RoundedCornerShape(15.dp)).background(Color.White).padding(13.dp)){Text(value,style=MaterialTheme.typography.headlineMedium);Text(label,color=Muted,fontSize=11.sp)}}
@Composable private fun HomeScreen(wardrobeItems:List<WardrobeItem>,count:Int,query:String,onQuery:(String)->Unit,onItem:(WardrobeItem)->Unit,onAll:()->Unit){
 val filtered=wardrobeItems.filter{it.name.contains(query,true)||it.category.contains(query,true)||it.tags.contains(query,true)||it.brand.contains(query,true)}
 LazyColumn(contentPadding=PaddingValues(bottom=24.dp)){item{Header("Your collection","A considered place for everything you own.")};item{Row(Modifier.fillMaxWidth().padding(horizontal=20.dp),horizontalArrangement=Arrangement.spacedBy(9.dp)){Stat("Items",count.toString(),Modifier.weight(1f));Stat("Favorites",wardrobeItems.count{it.isFavorite}.toString(),Modifier.weight(1f));Stat("Collections",wardrobeItems.map{it.collection}.distinct().size.toString(),Modifier.weight(1f))}};item{Spacer(Modifier.height(20.dp));SearchBox(query,onQuery);Spacer(Modifier.height(20.dp))};item{Row(Modifier.fillMaxWidth().padding(horizontal=22.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("Recently added",style=MaterialTheme.typography.titleLarge);TextButton(onClick=onAll){Text("View all",color=Muted)}}};if(filtered.isEmpty())item{EmptyState("Your collection starts here","Add clothing, accessories, electronics, or almost any object. Everything stays on this phone.")}else items(filtered.take(8),key={it.id}){ItemCard(it,onItem)}}
}
@Composable private fun CollectionsScreen(wardrobeItems:List<WardrobeItem>,collections:List<WardrobeCollection>,selected:String,onSelected:(String)->Unit,query:String,onQuery:(String)->Unit,onItem:(WardrobeItem)->Unit,onAdd:()->Unit){
 val filtered=wardrobeItems.filter{(selected=="All"||it.collection==selected)&&(it.name.contains(query,true)||it.category.contains(query,true)||it.tags.contains(query,true)||it.brand.contains(query,true))}
 LazyColumn(contentPadding=PaddingValues(bottom=24.dp)){item{Header("Collections","Organize everything you own.")};item{SearchBox(query,onQuery);Spacer(Modifier.height(14.dp))};item{LazyRow(contentPadding=PaddingValues(horizontal=20.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){item{FilterChip(selected=="All",{onSelected("All")},label={Text("All")})};items(collections,key={it.name}){c->FilterChip(selected==c.name,{onSelected(c.name)},label={Text(c.name)})};item{AssistChip(onClick=onAdd,label={Text("New +")})}};Spacer(Modifier.height(18.dp))};if(filtered.isEmpty())item{EmptyState("Nothing here yet","Add an item or select another collection.")}else{item{Text(if(selected=="All")"All items" else selected,Modifier.padding(horizontal=22.dp),style=MaterialTheme.typography.titleLarge)};items(filtered,key={it.id}){ItemCard(it,onItem)}}}
}
@Composable private fun ItemCard(item:WardrobeItem,onClick:(WardrobeItem)->Unit){Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=5.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).clickable{onClick(item)}.padding(10.dp),verticalAlignment=Alignment.CenterVertically){if(item.imagePath.isNotBlank())AsyncImage(File(item.imagePath),null,Modifier.size(78.dp).clip(RoundedCornerShape(11.dp)),contentScale=ContentScale.Crop)else Box(Modifier.size(78.dp).clip(RoundedCornerShape(11.dp)).background(Soft),contentAlignment=Alignment.Center){Icon(Icons.Rounded.Inventory2,null,tint=Muted)};Column(Modifier.weight(1f).padding(horizontal=13.dp)){Text(item.name,fontWeight=FontWeight.SemiBold,maxLines=1);Text(listOf(item.collection,item.category).filter{it.isNotBlank()}.joinToString(" · "),color=Muted,fontSize=12.sp,maxLines=1);if(item.brand.isNotBlank())Text(item.brand,color=Muted,fontSize=11.sp)};if(item.isFavorite)Icon(Icons.Rounded.Favorite,null,tint=Color(0xFFB45C56),modifier=Modifier.size(18.dp));Icon(Icons.Rounded.ChevronRight,null,tint=Muted)}}
@Composable private fun EmptyState(title:String,body:String){Column(Modifier.fillMaxWidth().padding(horizontal=36.dp,vertical=48.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(Icons.Rounded.Inventory2,null,tint=Color(0xFFB5B0A7),modifier=Modifier.size(38.dp));Spacer(Modifier.height(14.dp));Text(title,style=MaterialTheme.typography.titleLarge);Spacer(Modifier.height(6.dp));Text(body,color=Muted,fontSize=13.sp,lineHeight=19.sp)}}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun ItemEditor(initial:WardrobeItem?,collections:List<WardrobeCollection>,preview:Uri?,onDismiss:()->Unit,onGallery:()->Unit,onCamera:()->Unit,onSave:(String,String,String,String,String,String,String)->Unit){
 var name by remember(initial){mutableStateOf(initial?.name?:"")};var collection by remember(initial,collections){mutableStateOf(initial?.collection?:collections.firstOrNull()?.name?:"Clothing")};var category by remember(initial){mutableStateOf(initial?.category?:"")};var brand by remember(initial){mutableStateOf(initial?.brand?:"")};var color by remember(initial){mutableStateOf(initial?.color?:"")};var description by remember(initial){mutableStateOf(initial?.description?:"")};var tags by remember(initial){mutableStateOf(initial?.tags?:"")};var expanded by remember{mutableStateOf(false)}
 AlertDialog(onDismissRequest=onDismiss,title={Text(if(initial==null)"Add an item" else "Edit item",style=MaterialTheme.typography.headlineMedium)},text={Column(Modifier.fillMaxWidth().heightIn(max=560.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)){if(preview!=null)AsyncImage(preview,null,Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(13.dp)),contentScale=ContentScale.Crop)else if(initial?.imagePath?.isNotBlank()==true)AsyncImage(File(initial.imagePath),null,Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(13.dp)),contentScale=ContentScale.Crop);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedButton(onClick=onCamera,modifier=Modifier.weight(1f)){Icon(Icons.Rounded.CameraAlt,null);Spacer(Modifier.width(4.dp));Text("Camera")};OutlinedButton(onClick=onGallery,modifier=Modifier.weight(1f)){Icon(Icons.Rounded.PhotoLibrary,null);Spacer(Modifier.width(4.dp));Text("Gallery")}};Field("Name *",name){name=it};ExposedDropdownMenuBox(expanded=expanded,onExpandedChange={expanded=!expanded}){OutlinedTextField(collection,{},Modifier.fillMaxWidth().menuAnchor(),readOnly=true,label={Text("Collection")},trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(expanded)});ExposedDropdownMenu(expanded,{expanded=false}){collections.forEach{c->DropdownMenuItem(text={Text(c.name)},onClick={collection=c.name;expanded=false})}}};Field("Category",category){category=it};Field("Brand",brand){brand=it};Field("Color",color){color=it};Field("Tags (comma separated)",tags){tags=it};Field("Description / notes",description,false){description=it}}},confirmButton={TextButton(onClick={onSave(name,collection,category,brand,color,description,tags)},enabled=name.isNotBlank()){Text("Save")}},dismissButton={TextButton(onClick=onDismiss){Text("Cancel")}})
}
@Composable private fun Field(label:String,value:String,single:Boolean=true,onChange:(String)->Unit){OutlinedTextField(value,onChange,Modifier.fillMaxWidth(),label={Text(label)},singleLine=single,minLines=if(single)1 else 2)}
@Composable private fun ItemDetail(item:WardrobeItem,onClose:()->Unit,onEdit:()->Unit,onFavorite:()->Unit,onWear:()->Unit,onArchive:()->Unit,onDelete:()->Unit){
 var more by remember{mutableStateOf(false)}
 AlertDialog(onDismissRequest=onClose,title={Text(item.name,style=MaterialTheme.typography.headlineMedium)},text={Column(Modifier.verticalScroll(rememberScrollState())){if(item.imagePath.isNotBlank())AsyncImage(File(item.imagePath),null,Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(14.dp)),contentScale=ContentScale.Crop);Spacer(Modifier.height(10.dp));Text(listOf(item.collection,item.category,item.brand,item.color).filter{it.isNotBlank()}.joinToString(" · "),color=Muted);if(item.description.isNotBlank())Text(item.description,Modifier.padding(top=9.dp));if(item.tags.isNotBlank())Text("Tags: "+item.tags,Modifier.padding(top=8.dp),color=Muted);Text("Worn "+item.wearCount+" times",Modifier.padding(top=8.dp),color=Muted)}},confirmButton={TextButton(onClick=onEdit){Text("Edit")}},dismissButton={Row{TextButton(onClick=onFavorite){Text(if(item.isFavorite)"Unfavorite" else "Favorite")};TextButton(onClick=onWear){Text("Wear")};TextButton(onClick={more=true}){Text("More")}}})
 if(more)AlertDialog(onDismissRequest={more=false},title={Text("Manage item")},text={Text("Archive this item or permanently delete it.")},confirmButton={TextButton(onClick=onArchive){Text("Archive")}},dismissButton={Row{TextButton(onClick=onDelete){Text("Delete")};TextButton(onClick={more=false}){Text("Cancel")}}})
}
@Composable private fun OutfitsScreen(
    outfits:List<Outfit>,
    wardrobeItems:List<WardrobeItem>,
    onCreate:()->Unit,
    rank:(FloatArray)->Float,
    onFeedback:(FloatArray,Boolean)->Unit,
    feedbackCount:Int
) {
    var occasion by remember { mutableStateOf("Everyday") }
    var expanded by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    val suggestions = remember(wardrobeItems, occasion, refresh) {
        WardrobeRecommender.recommend(wardrobeItems, occasion, rank)
    }
    LazyColumn(contentPadding=PaddingValues(bottom=28.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item { Header("Outfit studio","Recommendations from the clothes you own.") }
        item {
            Column(Modifier.padding(horizontal=20.dp).clip(RoundedCornerShape(18.dp)).background(Color.White).padding(16.dp)) {
                Text("What is the occasion?",fontWeight=FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Box {
                    OutlinedButton(onClick={expanded=true},modifier=Modifier.fillMaxWidth()) {
                        Text(occasion,Modifier.weight(1f))
                        Icon(Icons.Rounded.ExpandMore,null)
                    }
                    DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) {
                        WardrobeRecommender.occasions.forEach { value -> DropdownMenuItem(text={Text(value)},onClick={occasion=value;expanded=false}) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Recommendations run on this phone. Your feedback adjusts the compact personal ranking model.",color=Muted,fontSize=12.sp)
                Text("Personal feedback learned: $feedbackCount",color=Muted,fontSize=11.sp)
            }
        }
        if (suggestions.isEmpty()) {
            item { EmptyState("Not enough clothing details yet","Add at least one top and one bottom. Set Category to Shirt, T-shirt, Jeans, Trousers or Kurta. Add footwear for more complete outfits.") }
        } else {
            item { Text("Suggested combinations",Modifier.padding(horizontal=22.dp),style=MaterialTheme.typography.titleLarge) }
            items(suggestions.size) { index ->
                val suggestion=suggestions[index]
                Card(Modifier.fillMaxWidth().padding(horizontal=20.dp),colors=CardDefaults.cardColors(containerColor=Color.White)) {
                    Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()) {
                            Text("Combination ${index+1}",fontWeight=FontWeight.SemiBold)
                            Text("${(suggestion.score*100).toInt()}% match",color=Muted,fontSize=12.sp)
                        }
                        suggestion.items.forEach { item ->
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                if(item.imagePath.isNotBlank()) AsyncImage(File(item.imagePath),null,Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)),contentScale=ContentScale.Crop)
                                else Box(Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(Soft),contentAlignment=Alignment.Center){Icon(Icons.Rounded.Checkroom,null,tint=Muted)}
                                Column(Modifier.weight(1f).padding(start=10.dp)) {
                                    Text(item.name,fontWeight=FontWeight.Medium)
                                    Text(listOf(item.category,item.color).filter{it.isNotBlank()}.joinToString(" · "),color=Muted,fontSize=11.sp)
                                }
                            }
                        }
                        Text(suggestion.explanation,color=Muted,fontSize=12.sp)
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick={onFeedback(suggestion.features,true);refresh++}) { Icon(Icons.Rounded.ThumbUp,null);Spacer(Modifier.width(4.dp));Text("Like") }
                            TextButton(onClick={onFeedback(suggestion.features,false);refresh++}) { Icon(Icons.Rounded.ThumbDown,null);Spacer(Modifier.width(4.dp));Text("Not for me") }
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick={onFeedback(suggestion.features,true);refresh++}) { Text("Wore it") }
                        }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal=20.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                Text("Saved outfits",style=MaterialTheme.typography.titleLarge)
                TextButton(onClick=onCreate){Icon(Icons.Rounded.Add,null);Text("Create")}
            }
        }
        if(outfits.isEmpty()) item { Text("Save combinations you want to keep.",Modifier.padding(horizontal=22.dp),color=Muted,fontSize=12.sp) }
        items(outfits,key={it.id}) { outfit ->
            val names=outfit.itemIds.split(",").mapNotNull{id->wardrobeItems.find{it.id==id}?.name}
            Column(Modifier.fillMaxWidth().padding(horizontal=20.dp).clip(RoundedCornerShape(14.dp)).background(Color.White).padding(15.dp)) {
                Text(outfit.name,fontWeight=FontWeight.SemiBold)
                Text(names.joinToString(" · "),color=Muted,fontSize=12.sp)
                if(outfit.notes.isNotBlank()) Text(outfit.notes,color=Muted,fontSize=12.sp)
            }
        }
    }
}
@Composable private fun OutfitDialog(wardrobeItems:List<WardrobeItem>,onDismiss:()->Unit,onSave:(String,List<String>,String)->Unit){var name by remember{mutableStateOf("")};var notes by remember{mutableStateOf("")};val selected=remember{mutableStateListOf<String>()};AlertDialog(onDismissRequest=onDismiss,title={Text("Create outfit")},text={Column(Modifier.heightIn(max=440.dp).verticalScroll(rememberScrollState())){Field("Outfit name",name){name=it};Field("Notes",notes,false){notes=it};Spacer(Modifier.height(8.dp));wardrobeItems.filter{it.collection in listOf("Clothing","Footwear","Accessories")}.forEach{item->Row(verticalAlignment=Alignment.CenterVertically){Checkbox(selected.contains(item.id),{if(it)selected.add(item.id)else selected.remove(item.id)});Text(item.name)}}}},confirmButton={TextButton(onClick={onSave(name,selected.toList(),notes)},enabled=name.isNotBlank()&&selected.isNotEmpty()){Text("Save")}},dismissButton={TextButton(onClick=onDismiss){Text("Cancel")}})}
@Composable private fun ActivityScreen(activity:List<ActivityEntry>){LazyColumn(contentPadding=PaddingValues(bottom=24.dp)){item{Header("Activity","A local history of your collection.")};if(activity.isEmpty())item{EmptyState("No activity yet","Items you add, edit, wear, or archive appear here.")};items(activity,key={it.id}){e->Column(Modifier.fillMaxWidth().padding(horizontal=22.dp,vertical=10.dp)){Row{Text(e.action,fontWeight=FontWeight.SemiBold);Spacer(Modifier.width(8.dp));Text(e.itemName,color=Muted)};Text(SimpleDateFormat("dd MMM yyyy, hh:mm a",Locale.getDefault()).format(Date(e.timestamp)),color=Muted,fontSize=11.sp);HorizontalDivider(color=Rule)}}}}
@Composable private fun SettingsScreen(items:List<WardrobeItem>,outfits:List<Outfit>,collectionCount:Int){
 val active=items.filter{!it.isArchived}
 val totalWears=active.sumOf{it.wearCount}
 val favoriteCount=active.count{it.isFavorite}
 val categoryCounts=active.filter{it.category.isNotBlank()}.groupingBy{it.category.trim().replaceFirstChar{ch->ch.uppercase()}}.eachCount().entries.sortedByDescending{it.value}.take(4)
 val mostWorn=active.filter{it.wearCount>0}.maxByOrNull{it.wearCount}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
  Header("Settings","Your wardrobe stays on this device.")
  Column(Modifier.padding(horizontal=20.dp).clip(RoundedCornerShape(18.dp)).background(Color.White).padding(18.dp)){
   Text("Your wardrobe",fontWeight=FontWeight.SemiBold)
   Spacer(Modifier.height(7.dp))
   Text("\${active.size} active items · $collectionCount collections · \${outfits.size} saved outfits",color=Muted)
   Spacer(Modifier.height(12.dp))
   Text("No account. No cloud sync. No remote analytics.",color=Muted,fontSize=12.sp)
  }
  Spacer(Modifier.height(16.dp))
  Text("WARDROBE INSIGHTS",Modifier.padding(horizontal=22.dp),color=Muted,fontSize=11.sp,fontWeight=FontWeight.SemiBold)
  Spacer(Modifier.height(8.dp))
  Row(Modifier.fillMaxWidth().padding(horizontal=20.dp),horizontalArrangement=Arrangement.spacedBy(9.dp)){
   Stat("Total wears",totalWears.toString(),Modifier.weight(1f))
   Stat("Favorites",favoriteCount.toString(),Modifier.weight(1f))
   Stat("Outfits",outfits.size.toString(),Modifier.weight(1f))
  }
  Spacer(Modifier.height(12.dp))
  Column(Modifier.fillMaxWidth().padding(horizontal=20.dp).clip(RoundedCornerShape(18.dp)).background(Color.White).padding(18.dp)){
   Text("Most worn item",fontWeight=FontWeight.SemiBold)
   Spacer(Modifier.height(6.dp))
   Text(mostWorn?.let{"\${it.name} · \${it.wearCount} wears"}?:"No wear history yet",color=Muted,fontSize=13.sp)
   Spacer(Modifier.height(14.dp))
   Text("Your categories",fontWeight=FontWeight.SemiBold)
   Spacer(Modifier.height(8.dp))
   if(categoryCounts.isEmpty()) Text("Add category details to see your wardrobe breakdown.",color=Muted,fontSize=12.sp)
   else categoryCounts.forEach{entry->
    Row(Modifier.fillMaxWidth().padding(vertical=5.dp),horizontalArrangement=Arrangement.SpaceBetween){
     Text(entry.key,color=Ink,fontSize=13.sp)
     Text("\${entry.value} items",color=Muted,fontSize=12.sp)
    }
    Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(8.dp)).background(Soft)){
     Box(Modifier.fillMaxWidth(entry.value.toFloat()/active.size.coerceAtLeast(1)).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(Ink))
    }
   }
  }
  Spacer(Modifier.height(12.dp))
  Column(Modifier.padding(horizontal=20.dp).clip(RoundedCornerShape(18.dp)).background(Color.White).padding(18.dp)){
   Text("Privacy",fontWeight=FontWeight.SemiBold)
   Text("Your items, photos, activity and recommendation feedback are stored locally. This app does not need an account or network access.",color=Muted,fontSize=12.sp,lineHeight=18.sp)
  }
  Spacer(Modifier.height(18.dp))
  Text("WARDROBE · VERSION 1.0.0",Modifier.padding(horizontal=22.dp),color=Muted,fontSize=11.sp)
  Spacer(Modifier.height(28.dp))
 }
}
@Composable private fun NameDialog(title:String,label:String,onDismiss:()->Unit,onSave:(String)->Unit){var value by remember{mutableStateOf("")};AlertDialog(onDismissRequest=onDismiss,title={Text(title)},text={Field(label,value){value=it}},confirmButton={TextButton(onClick={onSave(value)},enabled=value.isNotBlank()){Text("Create")}},dismissButton={TextButton(onClick=onDismiss){Text("Cancel")}})}
