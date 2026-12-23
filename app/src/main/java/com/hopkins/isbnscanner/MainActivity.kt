package com.hopkins.isbnscanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hopkins.isbnscanner.ui.nav.Navigation
import com.hopkins.isbnscanner.ui.theme.ISBNScannerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ISBNScannerTheme {
                Navigation()
            }
        }
    }
}
