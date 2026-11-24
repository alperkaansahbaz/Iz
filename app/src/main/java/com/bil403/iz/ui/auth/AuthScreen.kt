package com.bil403.iz.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bil403.iz.R
import com.bil403.iz.domain.AccountForm
import com.bil403.iz.domain.FieldError
import com.bil403.iz.domain.model.AccountResult
import com.bil403.iz.ui.components.TicketShape
import com.bil403.iz.ui.theme.IzTheme

/** STATEFUL kapsayıcı. [onDone] verilirse (misafirin hesap açması) iş bitince çağrılır. */
@Composable
fun AuthScreen(
    isUpgrade: Boolean = false,
    onDone: () -> Unit = {},
    viewModel: AuthViewModel = viewModel(
        key = "auth-$isUpgrade",
        factory = AuthViewModel.factory(isUpgrade),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.reset() }
    LaunchedEffect(state.isDone) { if (state.isDone) onDone() }

    AuthContent(
        state = state,
        isUpgrade = isUpgrade,
        onModeChange = viewModel::onModeChange,
        onClaimChange = viewModel::onClaimChange,
        onSubmit = viewModel::submit,
        onGuest = viewModel::continueAsGuest,
        onCancel = onDone,
    )
}

@Composable
fun AuthContent(
    state: AuthUiState,
    isUpgrade: Boolean,
    onModeChange: (AuthMode) -> Unit,
    onClaimChange: (Boolean) -> Unit,
    onSubmit: (AccountForm) -> Unit,
    onGuest: () -> Unit,
    onCancel: () -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                BrandTicket()
                if (isUpgrade) {
                    Text(
                        text = stringResource(R.string.auth_upgrade_body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    ModeSwitch(state.mode, onModeChange)
                }
                AccountFields(state, onClaimChange, onSubmit)
                TextButton(
                    onClick = if (isUpgrade) onCancel else onGuest,
                    enabled = !state.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(if (isUpgrade) R.string.action_cancel else R.string.auth_guest))
                }
                Text(
                    text = stringResource(R.string.auth_local_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** Uygulamanın kimliği: koçanında "İZ" yazan büyük bilet. */
@Composable
private fun BrandTicket() {
    val shape = remember { TicketShape(112.dp, 9.dp) }
    val perforation = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(116.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.primary)
            .drawBehind {
                val x = 112.dp.toPx()
                drawLine(
                    color = perforation,
                    start = Offset(x, 14.dp.toPx()),
                    end = Offset(x, size.height - 14.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx())),
                )
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(112.dp), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
        Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 18.dp),
        )
    }
}

@Composable
private fun ModeSwitch(mode: AuthMode, onModeChange: (AuthMode) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        AuthMode.entries.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == mode,
                onClick = { onModeChange(option) },
                shape = SegmentedButtonDefaults.itemShape(index, AuthMode.entries.size, MaterialTheme.shapes.small),
            ) {
                Text(stringResource(if (option == AuthMode.LOGIN) R.string.auth_login else R.string.auth_register))
            }
        }
    }
}

/**
 * Form alanları. Şifreler remember ile tutulur, rememberSaveable ile DEĞİL: kalıcı durum diske
 * yazılabilir, şifre oraya düz metin olarak düşmemeli. Bedeli: ekran dönünce şifre yeniden yazılır.
 */
@Composable
private fun AccountFields(
    state: AuthUiState,
    onClaimChange: (Boolean) -> Unit,
    onSubmit: (AccountForm) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var repeat by remember { mutableStateOf("") }
    val isRegister = state.mode == AuthMode.REGISTER
    val submit = { onSubmit(AccountForm(name, username, password, repeat)) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (isRegister) {
            FormField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.auth_name),
                error = stringResource(R.string.auth_error_name).takeIf { FieldError.NAME_INVALID in state.fieldErrors },
                capitalization = KeyboardCapitalization.Words,
            )
        }
        FormField(
            value = username,
            onValueChange = { username = it },
            label = stringResource(R.string.auth_username),
            error = stringResource(R.string.auth_error_username)
                .takeIf { FieldError.USERNAME_INVALID in state.fieldErrors },
        )
        PasswordField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.auth_password),
            error = stringResource(R.string.auth_error_password)
                .takeIf { FieldError.PASSWORD_SHORT in state.fieldErrors },
            isLast = !isRegister,
            onDone = submit,
        )
        if (isRegister) {
            PasswordField(
                value = repeat,
                onValueChange = { repeat = it },
                label = stringResource(R.string.auth_password_repeat),
                error = stringResource(R.string.auth_error_mismatch)
                    .takeIf { FieldError.PASSWORD_MISMATCH in state.fieldErrors },
                isLast = true,
                onDone = submit,
            )
            if (state.canClaimGuest) ClaimGuestRow(state.claimGuest, onClaimChange)
        }
        state.formError?.let { error ->
            Text(
                text = stringResource(error.messageRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Button(
            onClick = submit,
            enabled = !state.isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = MaterialTheme.shapes.small,
        ) {
            if (state.isBusy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text(stringResource(if (isRegister) R.string.auth_register_action else R.string.auth_login))
        }
    }
}

@Composable
private fun ClaimGuestRow(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(checked, role = Role.Checkbox, onValueChange = onChange)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(stringResource(R.string.auth_claim_guest), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(
            capitalization = capitalization,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Next,
        ),
    )
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    isLast: Boolean,
    onDone: () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        trailingIcon = {
            TextButton(onClick = { visible = !visible }) {
                Text(stringResource(if (visible) R.string.auth_hide else R.string.auth_show))
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = if (isLast) ImeAction.Done else ImeAction.Next,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
    )
}

private fun AccountResult.messageRes(): Int = when (this) {
    AccountResult.USERNAME_TAKEN -> R.string.auth_error_taken
    AccountResult.INVALID_CREDENTIALS -> R.string.auth_error_credentials
    AccountResult.SUCCESS -> R.string.app_name      // Başarıda hata metni gösterilmez
}

@Preview
@Composable
private fun AuthPreview() {
    IzTheme {
        AuthContent(
            state = AuthUiState(mode = AuthMode.REGISTER, canClaimGuest = true),
            isUpgrade = false,
            onModeChange = {}, onClaimChange = {}, onSubmit = {}, onGuest = {}, onCancel = {},
        )
    }
}
