package com.cao.dap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        CapyMode.init(this)
        PetChoice.init(this)
        setContent {
            DapTheme {
                App()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Pet.onAppOpen(this)
    }
}
