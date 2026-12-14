package com.bil403.iz

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bil403.iz.domain.repository.ThemePreference
import com.bil403.iz.ui.AppViewModel
import com.bil403.iz.ui.IzApp
import com.bil403.iz.ui.SessionState
import com.bil403.iz.ui.theme.IzTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

/**
 * Uygulamanın tek Activity'si. Bütün ekranlar Compose ile, bu Activity'nin içinde çizilir.
 * Burada iş mantığı yok: temayı kurar ve kök Composable'ı başlatır.
 *
 * @AndroidEntryPoint: Hilt'in kapısı. Tek Activity olduğu için bütün Compose ekranları
 * buradan hiltViewModel() ile ViewModel alabilir (Hafta 6: Single Activity + Hilt).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /** Kotlin mülk delegasyonu: ViewModel ekran dönmesinde yeniden yaratılmaz. Fabrikayı Hilt verir. */
    private val appViewModel: AppViewModel by viewModels()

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
        val splash = installSplashScreen()      // super.onCreate'ten ÖNCE çağrılmak zorunda
        super.onCreate(savedInstanceState)
        // Tema ve oturum okunana kadar açılış ekranı kalır: boş kare ya da giriş ekranı bir an görünmez.
        splash.setKeepOnScreenCondition {
            appViewModel.theme.value == null || appViewModel.session.value == SessionState.Loading
        }
        enableEdgeToEdge()      // İçerik durum çubuğunun ve gezinme çubuğunun altına kadar uzansın
        setContent {
            val theme by appViewModel.theme.collectAsStateWithLifecycle()
            val isDark = when (theme) {
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
                ThemePreference.SYSTEM, null -> isSystemInDarkTheme()
            }
            // Saat ve pil simgeleri de uygulamanın temasına uysun: telefon açık, uygulama bordo iken
            // koyu simgeler bordo zeminde görünmezdi.
            LaunchedEffect(isDark) {
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            if (theme != null) {
                IzTheme(darkTheme = isDark) { IzApp(appViewModel) }
            }
        }
    }
}
