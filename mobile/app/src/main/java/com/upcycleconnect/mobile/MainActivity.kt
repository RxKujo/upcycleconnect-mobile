package com.upcycleconnect.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.upcycleconnect.mobile.ui.navigation.AppNavGraph
import com.upcycleconnect.mobile.ui.theme.UpcycleConnectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UpcycleConnectTheme {
                AppNavGraph()
            }
        }
    }
}
