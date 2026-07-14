package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.AppContent
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main Activity of HomeFit AI.
 * Annotated with [AndroidEntryPoint] to allow Hilt dependency injection inside screens and Compose scopes.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Supports full edge-to-edge drawing
        enableEdgeToEdge()
        
        setContent {
            AppContent()
        }
    }
}
