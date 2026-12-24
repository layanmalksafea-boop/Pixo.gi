
package com.aistudio.aivideocreator.vdxqtr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.aistudio.aivideocreator.vdxqtr.ui.navigation.PixoNavHost
import com.aistudio.aivideocreator.vdxqtr.ui.theme.PixoGITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PixoGITheme {
                PixoNavHost()
            }
        }
    }
}
