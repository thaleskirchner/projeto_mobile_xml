package com.thales.minhaestante

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.thales.minhaestante.ui.navigation.MinhaEstanteNavDisplay
import com.thales.minhaestante.ui.theme.MinhaEstanteTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val repository = (application as MinhaEstanteApplication).container.bookRepository
        setContent {
            MinhaEstanteTheme {
                MinhaEstanteNavDisplay(repository = repository)
            }
        }
    }
}
