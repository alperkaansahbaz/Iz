package com.bil403.iz.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Açık tema: "Bilet Koçanı"
private val TicketColorScheme = lightColorScheme(
    primary = TicketRed,
    onPrimary = Color.White,
    // secondary/tertiary'yi de tanımlıyoruz: boş bırakılırsa Material varsayılan MORU kullanır
    // (ör. seçili sekme yazısı). Paletin dışına sızan renk kalmasın.
    secondary = TicketRedDeep,
    onSecondary = Color.White,
    tertiary = TicketRedDeep,
    onTertiary = Color.White,
    secondaryContainer = TicketRedSoft,
    onSecondaryContainer = TicketRedDeep,
    background = TicketPaper,
    onBackground = TicketInk,
    surface = TicketPaper,
    onSurface = TicketInk,
    surfaceVariant = TicketChip,
    onSurfaceVariant = TicketInkMuted,
    surfaceContainerLowest = TicketStock,
    surfaceContainerLow = TicketBar,
    surfaceContainer = TicketBar,
    surfaceContainerHigh = TicketStock,
    surfaceContainerHighest = TicketChip,
    inverseSurface = TicketInk,         // Bildirim çubuğu
    inverseOnSurface = TicketStock,
    inversePrimary = TicketRedSoft,
    primaryContainer = TicketRedSoft,
    onPrimaryContainer = TicketRedDeep,
    outline = TicketLine,
    outlineVariant = TicketLine,
    error = ErrorRed,
)

// Koyu tema: "Gece Seansı" (aynı yapı, A yönünün renkleri)
private val NightColorScheme = darkColorScheme(
    primary = NightGold,
    onPrimary = NightOnGold,
    secondary = NightGoldBright,
    onSecondary = NightOnGold,
    tertiary = NightGoldBright,
    onTertiary = NightOnGold,
    secondaryContainer = NightGoldSoft,
    onSecondaryContainer = NightGoldBright,
    background = NightVelvet,
    onBackground = NightIvory,
    surface = NightVelvet,
    onSurface = NightIvory,
    surfaceVariant = NightChip,
    onSurfaceVariant = NightIvoryMuted,
    surfaceContainerLowest = NightBar,
    surfaceContainerLow = NightBar,
    surfaceContainer = NightBar,
    surfaceContainerHigh = NightSeat,
    surfaceContainerHighest = NightChip,
    inverseSurface = NightIvory,        // Bildirim çubuğu
    inverseOnSurface = NightVelvet,
    inversePrimary = NightGoldSoft,
    primaryContainer = NightGoldSoft,
    onPrimaryContainer = NightGoldBright,
    outline = NightLine,
    outlineVariant = NightLine,
    error = ErrorRedNight,
)

/** Keskin köşeler: kâğıt bilet hissi. Material'ın varsayılan yuvarlak köşelerini bilerek küçülttük. */
private val IzShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(3.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(12.dp),
)

/**
 * Uygulamanın teması. Telefon karanlık moda geçince [isSystemInDarkTheme] true döner,
 * Compose recomposition ile tüm ekranları yeni renklerle yeniden çizer (Hafta 2: UI = f(State)).
 *
 * Şablondaki "dynamic color" (Android 12+ duvar kağıdından renk alma) bilerek kaldırıldı:
 * açık olsaydı bilet kırmızısı ve altın yerine kullanıcının duvar kağıdı renkleri gelirdi,
 * uygulamanın kimliği kaybolurdu.
 */
@Composable
fun IzTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) NightColorScheme else TicketColorScheme,
        typography = IzTypography,
        shapes = IzShapes,
        content = content,
    )
}
