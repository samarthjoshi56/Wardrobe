package com.samarthjoshi.wardrobe.data
import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface WardrobeDao {
 @Query("SELECT * FROM items WHERE isArchived=0 ORDER BY updatedAt DESC") fun observeItems():Flow<List<WardrobeItem>>
 @Query("SELECT * FROM items WHERE id=:id LIMIT 1") suspend fun getItem(id:String):WardrobeItem?
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun upsertItem(item:WardrobeItem)
 @Delete suspend fun deleteItem(item:WardrobeItem)
 @Query("SELECT * FROM collections ORDER BY isBuiltIn DESC,name COLLATE NOCASE") fun observeCollections():Flow<List<WardrobeCollection>>
 @Insert(onConflict=OnConflictStrategy.IGNORE) suspend fun insertCollection(collection:WardrobeCollection)
 @Query("DELETE FROM collections WHERE name=:name AND isBuiltIn=0") suspend fun deleteCollection(name:String)
 @Query("SELECT * FROM outfits ORDER BY createdAt DESC") fun observeOutfits():Flow<List<Outfit>>
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun upsertOutfit(outfit:Outfit)
 @Query("SELECT * FROM activity ORDER BY timestamp DESC LIMIT 200") fun observeActivity():Flow<List<ActivityEntry>>
 @Insert suspend fun addActivity(entry:ActivityEntry)
 @Query("SELECT COUNT(*) FROM items WHERE isArchived=0") fun observeCount():Flow<Int>
}
@Database(entities=[WardrobeItem::class,WardrobeCollection::class,Outfit::class,ActivityEntry::class],version=1,exportSchema=true)
abstract class WardrobeDatabase:RoomDatabase(){
 abstract fun dao():WardrobeDao
 companion object{
  @Volatile private var INSTANCE:WardrobeDatabase?=null
  fun get(context:Context):WardrobeDatabase=INSTANCE?: synchronized(this){
   INSTANCE?:Room.databaseBuilder(context.applicationContext,WardrobeDatabase::class.java,"wardrobe.db").build().also{INSTANCE=it}
  }
 }
}
