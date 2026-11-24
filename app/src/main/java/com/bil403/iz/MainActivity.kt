package com.bil403.iz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bil403.iz.ui.IzApp
import com.bil403.iz.ui.theme.IzTheme

/**
 * Uygulamanın tek Activity'si. Bütün ekranlar Compose ile, bu Activity'nin içinde çizilir.
 * Burada hiç iş mantığı yok: sadece temayı kurar ve kök Composable'ı başlatır.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()      // İçerik durum çubuğunun ve gezinme çubuğunun altına kadar uzansın
        setContent {
            IzTheme {
                IzApp()
            }
        }
    }
}
