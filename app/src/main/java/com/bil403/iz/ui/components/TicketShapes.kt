package com.bil403.iz.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

// =============================================================================
// İz'in imzası: bilet biçimi. Dikdörtgenden yarım daireler çıkarılır (Path.op Difference),
// çentiklerin arasına kesik koparma çizgisi çizilir. Bütün bilet kartları buradan beslenir.
// =============================================================================

private val Corner = 4.dp

/** Koparma çizgisi DİKEY: çentikler üst ve alt kenarda. (Günlük koçanı, arama sonucu) */
class TicketShape(private val notchX: Dp, private val notchRadius: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        with(density) {
            val x = if (layoutDirection == LayoutDirection.Ltr) notchX.toPx() else size.width - notchX.toPx()
            notched(size, Corner.toPx(), notchRadius.toPx(), Offset(x, 0f), Offset(x, size.height))
        }
}

/**
 * Koparma çizgisi YATAY: çentikler sol ve sağ kenarda. (Vitrin, trend bileti, alt menü kuponu)
 * [notchY] çizginin yerini bilet boyutundan hesaplar: yazı boyutu büyüse de çizgi yerinde kalır.
 */
class StubShape(private val notchRadius: Dp, private val notchY: (Size) -> Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        with(density) {
            val y = notchY(size)
            notched(size, Corner.toPx(), notchRadius.toPx(), Offset(0f, y), Offset(size.width, y))
        }
}

private fun notched(size: Size, corner: Float, radius: Float, first: Offset, second: Offset): Outline {
    val body = Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(corner))) }
    val notches = Path().apply {
        addOval(Rect(first, radius))
        addOval(Rect(second, radius))
    }
    return Outline.Generic(Path().apply { op(body, notches, PathOperation.Difference) })
}

/** Dikey koparma çizgisi. */
fun Modifier.verticalPerforation(x: Dp, notchRadius: Dp, color: Color): Modifier = drawWithContent {
    drawContent()
    val inset = notchRadius.toPx() + 4.dp.toPx()
    dashedLine(color, Offset(x.toPx(), inset), Offset(x.toPx(), size.height - inset))
}

/** Yatay koparma çizgisi. Yeri [StubShape] ile aynı kuraldan gelir. */
fun Modifier.horizontalPerforation(notchRadius: Dp, color: Color, y: (Size) -> Float): Modifier = drawWithContent {
    drawContent()
    val inset = notchRadius.toPx() + 4.dp.toPx()
    dashedLine(color, Offset(inset, y(size)), Offset(size.width - inset, y(size)))
}

private fun DrawScope.dashedLine(color: Color, start: Offset, end: Offset) = drawLine(
    color = color,
    start = start,
    end = end,
    strokeWidth = 1.5.dp.toPx(),
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
)
