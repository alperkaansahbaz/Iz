package com.bil403.iz.ui.diary

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bil403.iz.R
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.ui.components.TicketStub
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * İmza animasyonu: bilet aşağıdan gelir, üzerine damga vurulur, bilet hafifçe sarsılır.
 *
 * Animatable değerleri sadece graphicsLayer içinde okunur: her karede yeniden kompozisyon
 * yapılmaz, yalnızca çizim katmanı güncellenir (Hafta 2: Recomposition performansı).
 */
@Composable
fun StampOverlay(ticket: DiaryEntry, onFinished: () -> Unit) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    val haptics = LocalHapticFeedback.current
    val slide = remember { Animatable(1f) }        // 1 = ekranın altında, 0 = yerinde
    val stampScale = remember { Animatable(3f) }
    val stampAlpha = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }

    // LaunchedEffect bir coroutine başlatır: adımlar yukarıdan aşağı, sırayla oynar.
    LaunchedEffect(Unit) {
        slide.animateTo(0f, tween(durationMillis = 450, easing = FastOutSlowInEasing))
        delay(120)
        launch { stampAlpha.animateTo(1f, tween(90)) }
        stampScale.animateTo(1f, tween(durationMillis = 180, easing = FastOutSlowInEasing))
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        shake.snapTo(-3f)
        shake.animateTo(0f, spring(dampingRatio = 0.25f, stiffness = Spring.StiffnessMedium))
        delay(550)
        currentOnFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .graphicsLayer {
                    translationY = slide.value * 900.dp.toPx()
                    rotationZ = shake.value
                },
            contentAlignment = Alignment.CenterEnd,
        ) {
            TicketStub(ticket)
            Text(
                text = stringResource(R.string.diary_stamp),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(end = 18.dp)
                    .graphicsLayer {
                        scaleX = stampScale.value
                        scaleY = stampScale.value
                        alpha = stampAlpha.value
                        rotationZ = -14f
                    }
                    .border(3.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
    }
}
