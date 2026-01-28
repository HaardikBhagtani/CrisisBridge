package com.haardik.crisisbridge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.haardik.crisisbridge.ui.theme.CrisisBridgeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CrisisBridgeTheme {
                CrisisBridgeApp()
            }
        }
    }
}
