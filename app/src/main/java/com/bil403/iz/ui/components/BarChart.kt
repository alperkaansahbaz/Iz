package com.bil403.iz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bil403.iz.ui.theme.IzTheme

/** Grafikteki bir sütun. [description] hem dokununca gösterilir hem ekran okuyucuya okunur. */
data class Bar(val label: String, val value: Int, val description: String)

private val PlotHeight = 112.dp

/**
 * Tek serili sütun grafiği. Kütüphane yok: sütunlar Row/Box ile çizilir, hepsi sıfırdan başlar
 * ve aynı ölçeği kullanır. Başlık serinin adını söylediği için ayrıca lejant gerekmez.
 */
@Composable
fun BarChart(title: String, bars: List<Bar>, modifier: Modifier = Modifier) {
    // Hangi sütuna dokunulduğu salt görsel bir bilgi: ViewModel'e çıkmaz (Hafta 3: UI Behavior).
    var selected by rememberSaveable(title) { mutableStateOf<Int?>(null) }
    val max = bars.maxOfOrNull { it.value } ?: 0
    // Her sütuna sayı yazmak kalabalık: sadece en yüksek (ya da seçili) sütun etiketlenir.
    val labeled = selected ?: bars.indexOfFirst { it.value == max && max > 0 }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = bars.getOrNull(labeled)?.description.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    bars.forEachIndexed { index, bar ->
                        BarColumn(
                            bar = bar,
                            height = if (max == 0) 0.dp else PlotHeight * (bar.value.toFloat() / max),
                            showValue = index == labeled,
                            dimmed = selected != null && index != selected,
                            onClick = { selected = if (selected == index) null else index },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                Row(Modifier.fillMaxWidth().padding(top = 4.dp).clearAndSetSemantics {}) {
                    bars.forEach { bar ->
                        Text(
                            text = bar.label,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/** Dokunma alanı sütunun tamamı: kısa sütunlara da rahat basılır. */
@Composable
private fun BarColumn(
    bar: Bar,
    height: Dp,
    showValue: Boolean,
    dimmed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier
            .height(PlotHeight + 20.dp)
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .clearAndSetSemantics { contentDescription = bar.description },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))
        if (showValue) {
            Text(
                text = bar.value.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
        Box(
            Modifier
                .fillMaxWidth(0.6f)
                .height(height)
                .background(
                    color = if (dimmed) color.copy(alpha = 0.4f) else color,
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
                ),
        )
    }
}

@Preview
@Composable
private fun BarChartPreview() {
    IzTheme {
        BarChart("PUAN DAĞILIMI", List(10) { Bar(formatStars(it + 1), it % 4, "${formatStars(it + 1)} yıldız") })
    }
}
