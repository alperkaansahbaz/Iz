package com.bil403.iz.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.bil403.iz.ui.theme.IzTheme

/**
 * Alt menü. STATELESS bir bileşen (Hafta 2: Stateless vs. Stateful):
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
    NavigationBar(modifier = modifier) {
        TopLevelDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = destination == selected,
                onClick = { onSelect(destination) },
                icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                label = { Text(stringResource(destination.label)) },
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
