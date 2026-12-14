package com.bil403.iz.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bil403.iz.R
import com.bil403.iz.ui.common.headerHeight
import com.bil403.iz.ui.common.posterColumns
import com.bil403.iz.ui.common.readableWidth
import com.bil403.iz.ui.theme.IzTheme

// =============================================================================
// İskelet ekranlar: dönen çember yerine gelecek içeriğin silüeti. Veri gelince yerleşim
// zıplamaz, çünkü kutular gerçek kartlarla aynı ölçüde.
// =============================================================================

/** Nefes alan kapsayıcı. Ekran okuyucu tek tek kutuları değil, yalnızca "Yükleniyor"u duyar. */
@Composable
private fun SkeletonScreen(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val pulse = rememberInfiniteTransition(label = "iskelet")
    val alpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "opaklik",
    )
    val description = stringResource(R.string.loading)
    Box(
        modifier
            .fillMaxSize()
            .clipToBounds()
            // Lambda biçimi: değer yalnızca ÇİZİM aşamasında okunur, her karede recomposition olmaz.
            .graphicsLayer { this.alpha = alpha }
            .clearAndSetSemantics { contentDescription = description }
            // Sığmayan satır ezilmesin: içerik kendi boyunda ölçülür, taşan kısım kırpılır.
            .wrapContentHeight(Alignment.Top, unbounded = true),
    ) { content() }
}

@Composable
private fun Bone(modifier: Modifier) {
    Spacer(
        modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

@Composable
private fun LineBone(width: Dp, height: Dp = 14.dp) = Bone(Modifier.width(width).height(height))

/** Gerçek ızgara ile aynı sütun sayısı: veri gelince afişler yerinde belirir. */
@Composable
private fun PosterRowBones() {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = posterColumns(maxWidth, PosterSpacing)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PosterSpacing)) {
            repeat(columns) { Bone(Modifier.weight(1f).aspectRatio(2f / 3f)) }
        }
    }
}

private val PosterSpacing = 10.dp

@Composable
fun DiscoverSkeleton() = SkeletonScreen {
    Column(
        Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LineBone(170.dp, 56.dp) // marka başlığı (BrandHeader) kadar yer tutar, yüklenince sayfa zıplamaz
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { repeat(4) { LineBone(76.dp, 32.dp) } }
        // Vitrin sayfası en fazla 400 dp (FeaturedPager): iskelet de geniş ekranda büyümesin.
        Bone(Modifier.widthIn(max = 400.dp).fillMaxWidth(0.94f).aspectRatio(4f / 3f))
        LineBone(110.dp)
        PosterRowBones()
    }
}

@Composable
fun PosterGridSkeleton() = SkeletonScreen {
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(4) { PosterRowBones() }
    }
}

@Composable
fun TicketListSkeleton() = SkeletonScreen {
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(6) { Bone(Modifier.fillMaxWidth().height(116.dp)) }
    }
}

@Composable
fun DetailSkeleton() = SkeletonScreen {
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Detay ekranıyla aynı kurallar: başlık tavanda durur, içerik okunur genişlikte.
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            Bone(Modifier.fillMaxWidth().height(headerHeight(maxWidth)))
        }
        Column(
            Modifier.readableWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Bone(Modifier.fillMaxWidth().height(164.dp))
            Bone(Modifier.fillMaxWidth().height(48.dp))
            repeat(3) { Bone(Modifier.fillMaxWidth().height(14.dp)) }
            LineBone(180.dp)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DiscoverSkeletonPreview() {
    IzTheme { DiscoverSkeleton() }
}
