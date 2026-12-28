package com.fluxbank.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fluxbank.app.ui.navigation.AppNavigation
import com.fluxbank.app.ui.theme.FluxBankTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FluxBankTheme {
                AppNavigation()
            }
        }
    }
}
