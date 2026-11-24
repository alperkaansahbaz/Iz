package com.bil403.iz.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bil403.iz.BuildConfig
import com.bil403.iz.R
import com.bil403.iz.domain.FieldError
import com.bil403.iz.domain.model.User
import com.bil403.iz.domain.repository.ThemePreference
import com.bil403.iz.ui.components.FormField
import com.bil403.iz.ui.components.PasswordField
import com.bil403.iz.ui.components.TitleBar
import com.bil403.iz.ui.theme.IzTheme
import java.util.Locale

/** STATEFUL kapsayıcı. */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onUpgradeClick: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current

    // Tek seferlik bildirim. Sıra önemli: önce göster, bitince durumdan sil. Tersi olsaydı message
    // değiştiği an LaunchedEffect iptal olur, bildirim ekrana gelmeden kaybolurdu.
    LaunchedEffect(state.message) {
        state.message?.let { message ->
            snackbar.showSnackbar(resources.getString(message.textRes()))
            viewModel.onMessageShown()
        }
    }

    Box(Modifier.fillMaxSize()) {
        SettingsContent(
            state = state,
            onBack = onBack,
            onUpgradeClick = onUpgradeClick,
            onThemeChange = viewModel::onThemeChange,
            onOpenDialog = viewModel::openDialog,
            onLogout = viewModel::logout,
            onClearCache = viewModel::clearCache,
            onClearHistory = viewModel::clearHistory,
        )
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }

    val user = state.user
    when (state.dialog) {
        SettingsDialog.NAME -> NameDialog(
            state, user?.displayName.orEmpty(), viewModel::saveName, viewModel::closeDialog,
        )
        SettingsDialog.PASSWORD -> PasswordDialog(state, viewModel::changePassword, viewModel::closeDialog)
        SettingsDialog.DELETE -> DeleteDialog(
            state, isGuest = user?.isGuest == true, viewModel::deleteAccount, viewModel::closeDialog,
        )
        null -> Unit
    }
}

/** STATELESS içerik. */
@Composable
fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onUpgradeClick: () -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onOpenDialog: (SettingsDialog) -> Unit,
    onLogout: () -> Unit,
    onClearCache: () -> Unit,
    onClearHistory: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        TitleBar(stringResource(R.string.settings_title), onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Section(stringResource(R.string.settings_appearance)) {
                ThemePicker(state.theme, onThemeChange)
            }
            state.user?.let { user ->
                Section(stringResource(R.string.settings_account)) {
                    AccountRows(user, onUpgradeClick, onOpenDialog, onLogout)
                }
            }
            Section(stringResource(R.string.settings_data)) {
                SettingRow(
                    title = stringResource(R.string.settings_clear_cache),
                    detail = state.cacheBytes?.let { stringResource(R.string.settings_cache_detail, formatMegabytes(it)) },
                    onClick = onClearCache,
                )
                SettingRow(stringResource(R.string.settings_clear_history), onClick = onClearHistory)
            }
            Section(stringResource(R.string.about_title)) { About() }
        }
    }
}

@Composable
private fun AccountRows(
    user: User,
    onUpgradeClick: () -> Unit,
    onOpenDialog: (SettingsDialog) -> Unit,
    onLogout: () -> Unit,
) {
    if (user.isGuest) {
        SettingRow(
            title = stringResource(R.string.profile_upgrade),
            detail = stringResource(R.string.settings_upgrade_detail),
            onClick = onUpgradeClick,
        )
    } else {
        SettingRow(
            title = stringResource(R.string.settings_edit_name),
            detail = user.displayName,
            onClick = { onOpenDialog(SettingsDialog.NAME) },
        )
        SettingRow(
            title = stringResource(R.string.settings_change_password),
            onClick = { onOpenDialog(SettingsDialog.PASSWORD) },
        )
    }
    SettingRow(stringResource(R.string.profile_logout), onClick = onLogout)
    SettingRow(
        title = stringResource(if (user.isGuest) R.string.settings_delete_guest else R.string.settings_delete_account),
        titleColor = MaterialTheme.colorScheme.error,
        onClick = { onOpenDialog(SettingsDialog.DELETE) },
    )
}

/** Slot API: başlık sabit, içeriği çağıran doldurur (Hafta 2: kompozisyon). */
@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.medium,
        ) {
            Column(Modifier.fillMaxWidth(), content = content)
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    detail: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = titleColor)
        detail?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ThemePicker(selected: ThemePreference, onChange: (ThemePreference) -> Unit) {
    SingleChoiceSegmentedButtonRow(
        Modifier
            .fillMaxWidth()
            .padding(12.dp),
    ) {
        ThemePreference.entries.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onChange(option) },
                shape = SegmentedButtonDefaults.itemShape(
                    index, ThemePreference.entries.size, MaterialTheme.shapes.small,
                ),
                icon = {},
            ) { Text(stringResource(option.labelRes())) }
        }
    }
}

@Composable
private fun About() {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.bodyLarge,
        )
        listOf(R.string.about_tmdb, R.string.about_justwatch, R.string.about_fonts).forEach { line ->
            Text(
                text = stringResource(line),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NameDialog(state: SettingsUiState, current: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(current) }
    FormDialog(
        title = stringResource(R.string.settings_edit_name),
        confirm = stringResource(R.string.action_save),
        isBusy = state.isBusy,
        onConfirm = { onSave(name) },
        onDismiss = onDismiss,
    ) {
        FormField(
            value = name,
            onValueChange = { name = it },
            label = stringResource(R.string.auth_name),
            error = stringResource(R.string.auth_error_name).takeIf { FieldError.NAME_INVALID in state.fieldErrors },
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done,
        )
    }
}

@Composable
private fun PasswordDialog(
    state: SettingsUiState,
    onChange: (String, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var current by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var repeat by remember { mutableStateOf("") }
    val submit = { onChange(current, new, repeat) }
    FormDialog(
        title = stringResource(R.string.settings_change_password),
        confirm = stringResource(R.string.action_save),
        isBusy = state.isBusy,
        onConfirm = submit,
        onDismiss = onDismiss,
    ) {
        PasswordField(
            current, { current = it }, stringResource(R.string.settings_current_password),
            error = stringResource(R.string.settings_wrong_password).takeIf { state.wrongPassword },
            isLast = false, onDone = {},
        )
        PasswordField(
            new, { new = it }, stringResource(R.string.settings_new_password),
            error = stringResource(R.string.auth_error_password)
                .takeIf { FieldError.PASSWORD_SHORT in state.fieldErrors },
            isLast = false, onDone = {},
        )
        PasswordField(
            repeat, { repeat = it }, stringResource(R.string.settings_new_password_repeat),
            error = stringResource(R.string.auth_error_mismatch)
                .takeIf { FieldError.PASSWORD_MISMATCH in state.fieldErrors },
            isLast = true, onDone = submit,
        )
    }
}

@Composable
private fun DeleteDialog(
    state: SettingsUiState,
    isGuest: Boolean,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var password by remember { mutableStateOf("") }
    FormDialog(
        title = stringResource(if (isGuest) R.string.settings_delete_guest else R.string.settings_delete_account),
        confirm = stringResource(R.string.settings_delete_confirm),
        isBusy = state.isBusy,
        isDestructive = true,
        onConfirm = { onDelete(password) },
        onDismiss = onDismiss,
    ) {
        Text(stringResource(R.string.settings_delete_body))
        if (!isGuest) {
            PasswordField(
                password, { password = it }, stringResource(R.string.auth_password),
                error = stringResource(R.string.settings_wrong_password).takeIf { state.wrongPassword },
                isLast = true, onDone = { onDelete(password) },
            )
        }
    }
}

@Composable
private fun FormDialog(
    title: String,
    confirm: String,
    isBusy: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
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
            TextButton(onClick = onConfirm, enabled = !isBusy) {
                Text(confirm, color = if (isDestructive) MaterialTheme.colorScheme.error else Color.Unspecified)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@StringRes
private fun ThemePreference.labelRes(): Int = when (this) {
    ThemePreference.SYSTEM -> R.string.theme_system
    ThemePreference.LIGHT -> R.string.theme_light
    ThemePreference.DARK -> R.string.theme_dark
}

@StringRes
private fun SettingsMessage.textRes(): Int = when (this) {
    SettingsMessage.NAME_SAVED -> R.string.message_name_saved
    SettingsMessage.PASSWORD_CHANGED -> R.string.message_password_changed
    SettingsMessage.CACHE_CLEARED -> R.string.message_cache_cleared
    SettingsMessage.HISTORY_CLEARED -> R.string.message_history_cleared
}

private fun formatMegabytes(bytes: Long): String =
    String.format(Locale.forLanguageTag("tr-TR"), "%.1f", bytes / (1024.0 * 1024.0))

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    IzTheme {
        Surface {
            Row {
                SettingsContent(
                    state = SettingsUiState(User(1, "ornek", "Örnek", false), ThemePreference.DARK, 12_000_000),
                    onBack = {}, onUpgradeClick = {}, onThemeChange = {}, onOpenDialog = {},
                    onLogout = {}, onClearCache = {}, onClearHistory = {},
                )
            }
        }
    }
}
