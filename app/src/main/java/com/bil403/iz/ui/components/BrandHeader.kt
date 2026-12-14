package com.bil403.iz.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bil403.iz.R
import com.bil403.iz.ui.theme.IzTheme

/**
 * Ana sayfanın tepesindeki marka: bilet ikonu + "İz" + slogan.
 * İkon, açılış ekranındaki biletle AYNI çizim (ic_splash); burada rengini temadan alır (tint),
 * böylece açılıştan ana sayfaya geçişte aynı işaret görünür.
 */
@Composable
fun BrandHeader(modifier: Modifier = Modifier) {
    Row(
        // Ekran okuyucu bu satırı tek parça "başlık" olarak okur (TalkBack'te başlıklar arası atlanabilir).
        modifier = modifier.semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_splash),
            contentDescription = null, // süs: anlamı yanındaki yazı taşıyor
            tint = MaterialTheme.colorScheme.primary,
            // Çizimin 108 birimlik tuvalinde bilet ortadaki yarıyı kaplar: 56 dp kutu ≈ 28 dp bilet.
            modifier = Modifier.size(56.dp),
        )
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BrandHeaderPreview() {
    IzTheme { BrandHeader() }
}
