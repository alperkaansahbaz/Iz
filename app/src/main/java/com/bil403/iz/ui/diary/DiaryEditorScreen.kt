package com.bil403.iz.ui.diary

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bil403.iz.R
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.ui.common.LoadingView
import com.bil403.iz.ui.common.ObserveAsEvents
import com.bil403.iz.ui.components.PosterImage
import com.bil403.iz.ui.components.StarRating
import com.bil403.iz.ui.components.formatStars
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DateFormat: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale.forLanguageTag("tr-TR"))

/**
 * STATEFUL kapsayıcı. [onClose]: kaydetmeden kapat. [onFinished]: güncellendi/silindi, sonuç alttaki
 * ekrana bırakılır. [onAdded]: damga animasyonu bitti.
 */
@Composable
fun DiaryEditorScreen(
    onClose: () -> Unit,
    onFinished: (EditorResult) -> Unit,
    onAdded: () -> Unit,
    viewModel: DiaryEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Güncellendi/silindi: tek seferlik olay, ekran bir kez kapanır (Hafta 7: ViewModel güdümlü gezinme).
    // Sonuç, Günlük ekranında bildirim (ve silmede "Geri al") olarak görünsün diye geri taşınır.
    ObserveAsEvents(viewModel.events) { event ->
        val result = EditorResult.from(event)
        if (result != null) onFinished(result) else onClose()
    }

    val ticket = state.stamped
    val movie = state.movie
    when {
        ticket != null -> StampOverlay(ticket, onFinished = onAdded)
        movie == null -> LoadingView()
        else -> EditorForm(
            state = state,
            movie = movie,
            onClose = onClose,
            onDateChange = viewModel::onDateChange,
            onRatingChange = viewModel::onRatingChange,
            onRewatchChange = viewModel::onRewatchChange,
            onSave = viewModel::save,
            onDelete = viewModel::delete,
        )
    }
}

/** Form. İnceleme metni burada tutulur: her tuşta ViewModel'e gidip gelmez, imleç takılmaz. */
@Composable
private fun EditorForm(
    state: DiaryEditorUiState,
    movie: Movie,
    onClose: () -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onRatingChange: (Int?) -> Unit,
    onRewatchChange: (Boolean) -> Unit,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
) {
    var review by rememberSaveable { mutableStateOf(state.initialReview) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    // Kaydedilmemiş değişiklik varsa geri tuşu ekranı kapatmaz, önce sorar (Hafta 7: BackHandler).
    // enabled = false iken geri tuşu normal çalışır: değişiklik yoksa soru sormanın anlamı yok.
    val hasChanges = state.hasChanges(review)
    val requestClose = { if (hasChanges) showDiscardDialog = true else onClose() }
    BackHandler(enabled = hasChanges && !state.isBusy) { showDiscardDialog = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        EditorHeader(movie, state.isNew, onClose = requestClose)

        LabeledField(stringResource(R.string.editor_date)) {
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
            ) { Text(state.watchedOn.format(DateFormat)) }
        }

        LabeledField(stringResource(R.string.editor_rating)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StarRating(state.ratingHalf, starSize = 44.dp, onRatingChange = onRatingChange)
                Text(
                    text = state.ratingHalf?.let(::formatStars).orEmpty(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        LabeledField(stringResource(R.string.editor_review)) {
            OutlinedTextField(
                value = review,
                onValueChange = { review = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                placeholder = { Text(stringResource(R.string.editor_review_hint)) },
                shape = MaterialTheme.shapes.small,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
        }

        // Satırın tamamı dokunulabilir: küçük kutuyu tutturmak gerekmez.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(state.isRewatch, role = Role.Checkbox, onValueChange = onRewatchChange)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = state.isRewatch, onCheckedChange = null)
            Text(stringResource(R.string.editor_rewatch), style = MaterialTheme.typography.bodyLarge)
        }

        Button(
            onClick = { onSave(review) },
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
        ) { Text(stringResource(if (state.isNew) R.string.editor_add else R.string.editor_update)) }

        if (!state.isNew) {
            TextButton(onClick = { showDeleteDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.editor_delete), color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showDatePicker) {
        WatchedDatePicker(
            selected = state.watchedOn,
            today = state.today,
            onConfirm = { date -> onDateChange(date); showDatePicker = false },
            onDismiss = { showDatePicker = false },
        )
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.editor_delete_title)) },
            text = { Text(stringResource(R.string.editor_delete_body)) },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; onDelete() }) {
                    Text(stringResource(R.string.editor_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.editor_discard_title)) },
            text = { Text(stringResource(R.string.editor_discard_body)) },
            confirmButton = {
                TextButton(onClick = { showDiscardDialog = false; onClose() }) {
                    Text(stringResource(R.string.editor_discard_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.editor_discard_keep))
                }
            },
        )
    }
}

@Composable
private fun EditorHeader(movie: Movie, isNew: Boolean, onClose: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PosterImage(movie.title, movie.posterPath, Modifier.width(56.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(if (isNew) R.string.editor_title_new else R.string.editor_title_edit),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(movie.title, style = MaterialTheme.typography.titleLarge)
        }
        IconButton(onClick = onClose) {
            Icon(painterResource(R.drawable.ic_close), stringResource(R.string.action_back))
        }
    }
}

/** Slot API: içerik dışarıdan lambda olarak verilir (Hafta 2: Kalıtım yerine kompozisyon). */
@Composable
private fun LabeledField(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box { content() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WatchedDatePicker(
    selected: LocalDate,
    today: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    // Takvim bileşeni tarihleri UTC milisaniye olarak tutar; dönüşümler de UTC ile yapılır,
    // yoksa Türkiye saatinde bir gün kayma olurdu.
    val todayMillis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = selected.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= todayMillis
            override fun isSelectableYear(year: Int) = year <= today.year
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = pickerState.selectedDateMillis != null,
                onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onConfirm(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                },
            ) { Text(stringResource(R.string.action_ok)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    ) {
        DatePicker(state = pickerState, showModeToggle = false)
    }
}
