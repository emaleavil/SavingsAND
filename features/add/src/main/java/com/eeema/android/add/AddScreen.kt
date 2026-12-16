package com.eeema.android.add

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eeema.android.components.effect.LaunchEffectHandler
import com.eeema.android.domain.model.CurrencyInfo
import com.eeema.android.domain.model.TransactionDate
import com.eeema.android.domain.model.TransactionType
import com.eeema.android.theme.SavingsTheme
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.text.DateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
internal fun AddScreen(
    onClose: () -> Unit,
) {
    val viewModel = koinViewModel<AddEntryViewModel>()
    AddEntryContent(
        state = viewModel.state.collectAsStateWithLifecycle().value,
        onEvent = viewModel::onEvent,
        onClose = onClose,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEntryContent(
    state: AddEntryUiState,
    onEvent: (AddEntryUiEvent) -> Unit,
    onClose: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_entry_title)) },
                navigationIcon = {
                    IconButton(onClick = onClose, enabled = !state.isSaving) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.add_entry_close),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .imePadding(),
            ) {
                Button(
                    onClick = { onEvent(AddEntryUiEvent.OnSaveClicked) },
                    enabled = state.isValid,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = Color.White,
                            strokeCap = StrokeCap.Square,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(text = stringResource(R.string.add_entry_save))
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TypeSelector(
                selected = state.type,
                enabled = !state.isSaving,
                onTypeSelected = { onEvent(AddEntryUiEvent.OnTypeChanged(it)) },
            )

            OutlinedTextField(
                value = state.description,
                onValueChange = { onEvent(AddEntryUiEvent.OnDescriptionChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.add_entry_description_label)) },
                placeholder = { Text(stringResource(R.string.add_entry_description_hint)) },
                singleLine = true,
                enabled = !state.isSaving,
                isError = state.descriptionError != null,
                supportingText = {
                    state.descriptionError?.let { error ->
                        Text(stringResource(error.messageRes()))
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )

            OutlinedTextField(
                value = state.amountInput,
                onValueChange = { onEvent(AddEntryUiEvent.OnAmountChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.add_entry_amount_label)) },
                singleLine = true,
                enabled = !state.isSaving,
                isError = state.amountError != null,
                prefix = { Text(state.currency.symbol) },
                supportingText = {
                    state.amountError?.let { error ->
                        Text(stringResource(error.messageRes()))
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                ),
            )

            DateField(
                selectedDate = state.selectedDate,
                error = state.dateError,
                enabled = !state.isSaving,
                onClick = { onEvent(AddEntryUiEvent.OnDateClicked) },
            )
        }
    }

    if (state.isDatePickerOpen) {
        val maxDateMillis = remember { lastDayOfCurrentMonthUtcMillis() }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.selectedDate?.toUtcStartOfDayMillis(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= maxDateMillis
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { onEvent(AddEntryUiEvent.OnDateDismissed) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            onEvent(AddEntryUiEvent.OnDateSelected(selectedMillis.toTransactionDate()))
                        } else {
                            onEvent(AddEntryUiEvent.OnDateDismissed)
                        }
                    },
                ) {
                    Text(stringResource(R.string.add_entry_date_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(AddEntryUiEvent.OnDateDismissed) }) {
                    Text(stringResource(R.string.add_entry_date_cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    LaunchEffectHandler(
        effect = state.effect,
        onEffect = { effect ->
            when (effect) {
                is AddEntryUiEffect.ShowError -> scope.launch {
                    snackbarHostState.showSnackbar(context.getString(effect.error.messageRes))
                }

                AddEntryUiEffect.Close -> onClose()
                null -> Unit
            }
        },
        onConsumeEffect = { onEvent(AddEntryUiEvent.OnConsumeEffect) },
    )
}

@Composable
private fun TypeSelector(
    selected: TransactionType,
    enabled: Boolean,
    onTypeSelected: (TransactionType) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterChip(
            selected = selected == TransactionType.EXPENSE,
            onClick = { onTypeSelected(TransactionType.EXPENSE) },
            enabled = enabled,
            label = { Text(stringResource(R.string.add_entry_type_expense)) },
        )
        FilterChip(
            selected = selected == TransactionType.INCOME,
            onClick = { onTypeSelected(TransactionType.INCOME) },
            enabled = enabled,
            label = { Text(stringResource(R.string.add_entry_type_income)) },
        )
    }
}

@Composable
private fun DateField(
    selectedDate: TransactionDate?,
    error: AddEntryFieldError?,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val dateText = selectedDate?.format() ?: stringResource(R.string.add_entry_date_placeholder)
    val interactionSource = remember { MutableInteractionSource() }
    LaunchedEffect(interactionSource, enabled) {
        interactionSource.interactions.collect { interaction ->
            if (enabled && interaction is PressInteraction.Release) {
                onClick()
            }
        }
    }
    OutlinedTextField(
        value = dateText,
        onValueChange = {},
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        enabled = enabled,
        label = { Text(stringResource(R.string.add_entry_date_label)) },
        isError = error != null,
        supportingText = {
            error?.let { Text(stringResource(it.messageRes())) }
        },
        trailingIcon = {
            IconButton(onClick = onClick, enabled = enabled) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = stringResource(R.string.add_entry_date_label),
                )
            }
        },
        interactionSource = interactionSource,
    )
}

private fun AddEntryFieldError.messageRes(): Int = when (this) {
    AddEntryFieldError.DescriptionRequired -> R.string.add_entry_description_error_empty
    AddEntryFieldError.DescriptionTooLong -> R.string.add_entry_description_error_too_long
    AddEntryFieldError.AmountRequired -> R.string.add_entry_amount_error_required
    AddEntryFieldError.AmountInvalid -> R.string.add_entry_amount_error_invalid
    AddEntryFieldError.DateRequired -> R.string.add_entry_date_error_required
}

private fun TransactionDate.format(locale: Locale = Locale.getDefault()): String {
    val calendar = Calendar.getInstance(TimeZone.getDefault()).apply {
        clear()
        set(year, month - 1, day, 0, 0, 0)
    }
    val formatter = DateFormat.getDateInstance(DateFormat.MEDIUM, locale)
    return formatter.format(calendar.time)
}

private fun TransactionDate.toUtcStartOfDayMillis(): Long {
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(year, month - 1, day, 0, 0, 0)
    }.timeInMillis
}

private fun Long.toTransactionDate(): TransactionDate {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = this@toTransactionDate
    }
    return TransactionDate(
        day = calendar.get(Calendar.DAY_OF_MONTH),
        month = calendar.get(Calendar.MONTH) + 1,
        year = calendar.get(Calendar.YEAR),
    )
}

private fun lastDayOfCurrentMonthUtcMillis(): Long {
    val now = Calendar.getInstance(TimeZone.getDefault())
    val lastDay = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(Calendar.YEAR, now.get(Calendar.YEAR))
        set(Calendar.MONTH, now.get(Calendar.MONTH))
        set(Calendar.DAY_OF_MONTH, now.getActualMaximum(Calendar.DAY_OF_MONTH))
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return lastDay.timeInMillis
}

@PreviewLightDark
@Composable
private fun Preview() {
    SavingsTheme {
        AddEntryContent(
            state = AddEntryUiState(
                currency = CurrencyInfo(code = "EUR", symbol = "€", fractionDigits = 2),
            ),
            onEvent = {},
            onClose = {},
        )
    }
}
