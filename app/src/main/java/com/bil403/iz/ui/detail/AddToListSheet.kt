package com.bil403.iz.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bil403.iz.R
import com.bil403.iz.domain.model.ListChoice
import com.bil403.iz.ui.components.ListNameDialog

/** Filmin hangi listelerde olduğu. Stateless: işaretler Room'dan gelir, dokunuş yukarı gider. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToListSheet(
    choices: List<ListChoice>,
    onToggle: (Long) -> Unit,
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var isCreating by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Text(stringResource(R.string.sheet_title), style = MaterialTheme.typography.titleLarge)
            if (choices.isEmpty()) {
                Text(
                    text = stringResource(R.string.lists_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }
            // Çok liste varsa kendi içinde kayar, "Yeni liste" hep görünür kalır.
            LazyColumn(Modifier.weight(1f, fill = false)) {
                items(choices, key = { it.id }) { choice -> ChoiceRow(choice) { onToggle(choice.id) } }
            }
            TextButton(onClick = { isCreating = true }) {
                Icon(painterResource(R.drawable.ic_plus), contentDescription = null, Modifier.size(18.dp))
                Text(stringResource(R.string.lists_new), Modifier.padding(start = 8.dp))
            }
        }
    }

    if (isCreating) {
        ListNameDialog(
            title = stringResource(R.string.lists_new),
            initialName = "",
            onSave = { name -> onCreate(name); isCreating = false },
            onDismiss = { isCreating = false },
        )
    }
}

/** Satırın tamamı onay kutusudur: ekran okuyucu "ad, işaretli" diye tek öğe okur. */
@Composable
private fun ChoiceRow(choice: ListChoice, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = choice.containsMovie, role = Role.Checkbox, onValueChange = { onToggle() }),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = choice.containsMovie, onCheckedChange = null)
        Column(Modifier.padding(start = 14.dp)) {
            Text(choice.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = stringResource(R.string.lists_count, choice.size),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
