package com.paannounce.pro

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.paannounce.pro.ui.PaApp
import com.paannounce.pro.ui.PaTheme

class MainActivity : ComponentActivity() {

    private val vm: PaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A PA terminal should never sleep in the middle of an emergency.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            PaTheme(darkTheme = vm.settings.darkMode) {
                PaApp(vm)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refreshVolume()
    }
}
