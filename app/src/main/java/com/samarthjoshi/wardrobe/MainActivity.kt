package com.samarthjoshi.wardrobe
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.samarthjoshi.wardrobe.ui.WardrobeApp
import com.samarthjoshi.wardrobe.ui.WardrobeTheme
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{WardrobeTheme{val vm:WardrobeViewModel=viewModel();WardrobeApp(vm)}}}
}
