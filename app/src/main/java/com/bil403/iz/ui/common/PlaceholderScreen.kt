package com.bil403.iz.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bil403.iz.R
import com.bil403.iz.ui.theme.IzTheme

/**
 * Henüz yazılmamış ekranlar için geçici, stateless bir ekran.
 * Tema renklerini ve yazı tiplerini sınamak için de kullanıyoruz.
 */
@Composable
fun PlaceholderScreen(
    title: String,
    description: String,
    step: Int,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.placeholder_step, step),
                style = MaterialTheme.typography.labelSmall,     // IBM Plex Mono: bilet yazısı
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // Kotlin null güvenliği (Hafta 1): actionLabel null değilse buton çizilir.
            actionLabel?.let { label ->
                Button(onClick = onAction) { Text(label) }
            }
        }
    }
}

@Preview(name = "Yer tutucu · açık", showBackground = true)
@Composable
private fun PlaceholderLightPreview() {
    IzTheme(darkTheme = false) {
        PlaceholderScreen("Günlük", "İzleme kayıtların burada olacak.", step = 5, actionLabel = "Dene")
    }
}

@Preview(name = "Yer tutucu · koyu", showBackground = true)
@Composable
private fun PlaceholderDarkPreview() {
    IzTheme(darkTheme = true) {
        PlaceholderScreen("Günlük", "İzleme kayıtların burada olacak.", step = 5, actionLabel = "Dene")
    }
}
