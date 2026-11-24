package com.bil403.iz

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bil403.iz.ui.IzApp
import com.bil403.iz.ui.theme.IzTheme
import java.util.Locale

/**
 * Uygulamanın tek Activity'si. Bütün ekranlar Compose ile, bu Activity'nin içinde çizilir.
 * Burada hiç iş mantığı yok: sadece temayı kurar ve kök Composable'ı başlatır.
 */
class MainActivity : ComponentActivity() {

    /**
     * Uygulama tek dilli (Türkçe). Telefon İngilizce olsa bile takvim gibi hazır
     * Material bileşenleri de Türkçe görünsün diye yalnızca dil ayarı ezilir.
     */
    override fun attachBaseContext(newBase: Context) {
        val config = Configuration().apply {
            fontScale = 0f      // 0 = dokunma: kullanıcının yazı boyutu tercihi korunur
            setLocale(Locale.forLanguageTag("tr-TR"))
        }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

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
