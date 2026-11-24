package com.bil403.iz.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.bil403.iz.ui.components.StubShape
import com.bil403.iz.ui.components.perforationColor
import com.bil403.iz.ui.theme.IzTheme

private val EdgeNotch = 6.dp
private val CouponNotch = 5.dp

/**
 * Alt menü: dört kuponlu bir bilet şeridi, seçili kupon koparılmış gibi yukarı kalkar.
 * STATELESS bir bileşen (Hafta 2: Stateless vs. Stateful):
 *  - Hangi sekmenin seçili olduğunu kendisi bilmez, dışarıdan [selected] parametresiyle alır (State Down).
 *  - Tıklanınca kendisi gezinme yapmaz, olayı [onSelect] lambda'sıyla yukarı fırlatır (Events Up).
 * Bu sayede NavController'dan habersizdir, @Preview'da tek başına çizilebilir.
 */
@Composable
fun IzBottomBar(
    selected: TopLevelDestination?,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = TopLevelDestination.entries
    val paper = MaterialTheme.colorScheme.background
    val perforation = perforationColor()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            // Kupon sınırları: üst kenarda çentik, altında koparma çizgisi.
            .drawBehind {
                val cell = size.width / tabs.size
                val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
                for (i in 1 until tabs.size) {
                    val x = cell * i
                    // Yarım daire: tam daire çizilseydi üst yarısı içeriğin üstüne taşardı.
                    val r = EdgeNotch.toPx()
                    drawArc(paper, 0f, 180f, useCenter = true, Offset(x - r, -r), Size(r * 2, r * 2))
                    drawLine(
                        color = perforation,
                        start = Offset(x, EdgeNotch.toPx() + 4.dp.toPx()),
                        end = Offset(x, size.height),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = dash,
                    )
                }
            }
            .heightIn(min = 68.dp)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { tab ->
            Coupon(tab, isSelected = tab == selected, onClick = { onSelect(tab) })
        }
    }
}

@Composable
private fun RowScope.Coupon(tab: TopLevelDestination, isSelected: Boolean, onClick: () -> Unit) {
    val shape = remember { StubShape(CouponNotch) { size -> size.height / 2 } }
    val lift by animateDpAsState(
        targetValue = if (isSelected) (-4).dp else 0.dp,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow),
        label = "kalkma",
    )
    val container by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0f),
        label = "zemin",
    )
    val content by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "icerik",
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .offset { IntOffset(0, lift.roundToPx()) }      // Yerleşim aşamasında okunur
            .clip(shape)
            .background(container)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(painterResource(tab.icon), contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
            Text(
                text = stringResource(tab.label),
                style = MaterialTheme.typography.labelMedium,
                color = content,
                maxLines = 1,
            )
        }
    }
}

@Preview(name = "Alt menü · açık")
@Composable
private fun IzBottomBarLightPreview() {
    IzTheme(darkTheme = false) { IzBottomBar(selected = TopLevelDestination.DIARY, onSelect = {}) }
}

@Preview(name = "Alt menü · koyu")
@Composable
private fun IzBottomBarDarkPreview() {
    IzTheme(darkTheme = true) { IzBottomBar(selected = TopLevelDestination.DIARY, onSelect = {}) }
}
