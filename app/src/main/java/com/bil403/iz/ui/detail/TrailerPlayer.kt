package com.bil403.iz.ui.detail

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

/**
 * Uygulama içi YouTube oynatıcısı. Kütüphane klasik bir View verdiği için
 * [AndroidView] köprüsüyle Compose'un içine yerleştirilir.
 */
@Composable
fun TrailerPlayer(
    videoKey: String,
    onError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnError by rememberUpdatedState(onError)   // Recomposition sonrası güncel lambda çağrılsın

    key(videoKey) {
        AndroidView(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            factory = { context ->
                YouTubePlayerView(context).apply {
                    enableAutomaticInitialization = false
                    lifecycle.addObserver(this)     // Uygulama arka plana geçince video durur
                    initialize(
                        object : AbstractYouTubePlayerListener() {
                            override fun onReady(youTubePlayer: YouTubePlayer) {
                                youTubePlayer.loadVideo(videoKey, 0f)
                            }

                            override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                                currentOnError()
                            }
                        },
                        IFramePlayerOptions.Builder(context).controls(1).rel(0).build(),
                    )
                }
            },
            // Ekrandan çıkınca oynatıcı bellekten temizlenir (Hafta 2: Leave Composition).
            onRelease = { view ->
                lifecycle.removeObserver(view)
                view.release()
            },
        )
    }
}
