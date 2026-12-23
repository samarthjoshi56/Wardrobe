package com.samarthjoshi.wardrobe.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName="items")
data class WardrobeItem(
 @PrimaryKey val id:String, val name:String, val collection:String, val category:String="", val brand:String="", val color:String="",
 val description:String="", val tags:String="", val customAttributes:String="", val imagePath:String="", val isFavorite:Boolean=false,
 val isArchived:Boolean=false, val createdAt:Long=System.currentTimeMillis(), val updatedAt:Long=System.currentTimeMillis(),
 val lastWornAt:Long?=null, val wearCount:Int=0, val purchasePrice:Double?=null
)
@Entity(tableName="collections") data class WardrobeCollection(@PrimaryKey val name:String,val createdAt:Long=System.currentTimeMillis(),val isBuiltIn:Boolean=false)
@Entity(tableName="outfits") data class Outfit(@PrimaryKey val id:String,val name:String,val itemIds:String,val notes:String="",val createdAt:Long=System.currentTimeMillis())
@Entity(tableName="activity") data class ActivityEntry(@PrimaryKey val id:String,val itemId:String,val itemName:String,val action:String,val timestamp:Long=System.currentTimeMillis())
