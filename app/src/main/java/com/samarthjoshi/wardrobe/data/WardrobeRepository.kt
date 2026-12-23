package com.samarthjoshi.wardrobe.data
import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID
import com.samarthjoshi.wardrobe.recommendation.DominantColorAnalyzer
import kotlinx.coroutines.flow.Flow
class WardrobeRepository(private val context:Context,private val dao:WardrobeDao){
 val items: Flow<List<WardrobeItem>> = dao.observeItems()
 val collections: Flow<List<WardrobeCollection>> = dao.observeCollections()
 val outfits: Flow<List<Outfit>> = dao.observeOutfits()
 val activity: Flow<List<ActivityEntry>> = dao.observeActivity()
 val count: Flow<Int> = dao.observeCount()
 suspend fun seed(){listOf("Clothing","Footwear","Accessories","Electronics","Personal Items","Other").forEach{dao.insertCollection(WardrobeCollection(it,isBuiltIn=true))}}
 suspend fun save(id:String?,name:String,collection:String,category:String,brand:String,color:String,description:String,tags:String,image:Uri?,oldPath:String){
  require(name.isNotBlank()){"Enter an item name."}
  val old=id?.let{dao.getItem(it)}
  val path=if(image!=null)copyImage(image)else oldPath
  val detectedColor=if(color.isBlank() && path.isNotBlank()) runCatching { DominantColorAnalyzer.detect(File(path)) }.getOrNull().orEmpty() else color.trim()
  val item=WardrobeItem(old?.id?:UUID.randomUUID().toString(),name.trim(),collection,category.trim(),brand.trim(),detectedColor,description.trim(),tags.trim(),imagePath=path,isFavorite=old?.isFavorite?:false,createdAt=old?.createdAt?:System.currentTimeMillis())
  if(old!=null && old.imagePath.isNotBlank() && old.imagePath!=path) File(old.imagePath).delete()
  dao.upsertItem(item)
  dao.addActivity(ActivityEntry(UUID.randomUUID().toString(),item.id,item.name,if(old==null)"Added" else "Updated"))
 }
 private fun copyImage(uri:Uri):String{
  val dir=File(context.filesDir,"images").apply{mkdirs()}
  val target=File(dir,UUID.randomUUID().toString()+".jpg")
  val input=if(uri.scheme=="file")File(requireNotNull(uri.path)).inputStream()else context.contentResolver.openInputStream(uri)
  requireNotNull(input){"Cannot read selected image."}.use{source->target.outputStream().use{source.copyTo(it)}}
  return target.absolutePath
 }
 suspend fun favorite(i:WardrobeItem){dao.upsertItem(i.copy(isFavorite=!i.isFavorite,updatedAt=System.currentTimeMillis()))}
 suspend fun archive(i:WardrobeItem){dao.upsertItem(i.copy(isArchived=true));log(i,"Archived")}
 suspend fun delete(i:WardrobeItem){dao.deleteItem(i);if(i.imagePath.isNotBlank())File(i.imagePath).delete();log(i,"Deleted")}
 suspend fun addCollection(name:String){require(name.isNotBlank()){"Enter a collection name."};dao.insertCollection(WardrobeCollection(name.trim()))}
 suspend fun saveOutfit(name:String,ids:List<String>,notes:String){require(name.isNotBlank()&&ids.isNotEmpty());dao.upsertOutfit(Outfit(UUID.randomUUID().toString(),name.trim(),ids.joinToString(","),notes))}
 suspend fun worn(i:WardrobeItem){dao.upsertItem(i.copy(lastWornAt=System.currentTimeMillis(),wearCount=i.wearCount+1));log(i,"Worn")}
 private suspend fun log(i:WardrobeItem,a:String){dao.addActivity(ActivityEntry(UUID.randomUUID().toString(),i.id,i.name,a))}
}
