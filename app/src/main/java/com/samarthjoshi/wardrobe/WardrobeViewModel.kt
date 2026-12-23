package com.samarthjoshi.wardrobe
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.samarthjoshi.wardrobe.data.*
import com.samarthjoshi.wardrobe.recommendation.QuantizedPreferenceModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
class WardrobeViewModel(app:Application):AndroidViewModel(app){
 private val repo=WardrobeRepository(app,WardrobeDatabase.get(app).dao())
 private val preferenceModel=QuantizedPreferenceModel(app)
 fun rank(features:FloatArray):Float=preferenceModel.score(features)
 fun learnPreference(features:FloatArray,liked:Boolean){preferenceModel.learn(features,liked);_message.value=if(liked)"Preference learned" else "Feedback saved"}
 val preferenceFeedbackCount:Int get()=preferenceModel.feedbackCount()
 val items=repo.items.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val collections=repo.collections.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val outfits=repo.outfits.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val activity=repo.activity.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
 val count=repo.count.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),0)
 private val _message=MutableStateFlow<String?>(null);val message=_message.asStateFlow()
 init{viewModelScope.launch{repo.seed()}}
 fun save(id:String?,n:String,c:String,cat:String,b:String,col:String,d:String,t:String,u:Uri?,p:String,onDone:()->Unit)=viewModelScope.launch{
  runCatching{repo.save(id,n,c,cat,b,col,d,t,u,p)}.onSuccess{_message.value="Item saved";onDone()}.onFailure{_message.value=it.message}
 }
 fun addCollection(n:String)=viewModelScope.launch{runCatching{repo.addCollection(n)}.onFailure{_message.value=it.message}}
 fun favorite(i:WardrobeItem)=viewModelScope.launch{repo.favorite(i)}
 fun archive(i:WardrobeItem)=viewModelScope.launch{repo.archive(i)}
 fun delete(i:WardrobeItem)=viewModelScope.launch{repo.delete(i)}
 fun worn(i:WardrobeItem)=viewModelScope.launch{repo.worn(i)}
 fun outfit(n:String,ids:List<String>,notes:String)=viewModelScope.launch{runCatching{repo.saveOutfit(n,ids,notes)}.onFailure{_message.value=it.message}}
 fun clearMessage(){_message.value=null}
}
