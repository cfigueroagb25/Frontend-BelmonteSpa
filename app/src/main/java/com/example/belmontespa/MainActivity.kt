package com.example.belmontespa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.belmontespa.ui.BelmonteApp
import com.example.belmontespa.ui.theme.BelmonteTheme
import com.example.belmontespa.ui.BelmonteViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PantallaPrincipal()
        }
    }
}

@Composable
private fun PantallaPrincipal(vm: BelmonteViewModel = viewModel()) {
    BelmonteTheme {
        Surface { BelmonteApp(vm) }
    }
}
