package com.bil403.iz.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.bil403.iz.R
import com.bil403.iz.domain.model.isValidListName

/** Formlu pencere. Ayarlar ve listeler ortak kullanır; içerik slot olarak gelir. */
@Composable
fun FormDialog(
    title: String,
    confirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isBusy: Boolean = false,
    confirmEnabled: Boolean = true,
    isDestructive: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isBusy && confirmEnabled) {
                Text(confirm, color = if (isDestructive) MaterialTheme.colorScheme.error else Color.Unspecified)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

/** Liste açma ve ad değiştirme. Ad geçerli olana kadar "Kaydet" kapalıdır. */
@Composable
fun ListNameDialog(title: String, initialName: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    // rememberSaveable: ekran dönünce yazılan ad kaybolmaz.
    var name by rememberSaveable { mutableStateOf(initialName) }
    FormDialog(
        title = title,
        confirm = stringResource(R.string.action_save),
        onConfirm = { onSave(name) },
        onDismiss = onDismiss,
        confirmEnabled = isValidListName(name),
    ) {
        FormField(
            value = name,
            onValueChange = { name = it },
            label = stringResource(R.string.lists_name),
            // Boş kutu hata değildir, kullanıcı henüz yazmamıştır.
            error = stringResource(R.string.lists_name_error).takeIf { name.isNotEmpty() && !isValidListName(name) },
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
        )
    }
}
