package com.example.memories.feature.feature_remote_sync.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.memories.core.domain.model.LocalRetention
import com.example.memories.core.domain.model.RetentionUnit
import com.example.memories.feature.feature_feed.presentation.history.components.AnimatedSegmentedRow
import com.example.memories.ui.theme.MemoriesTheme

private const val MAX_CUSTOM_AMOUNT = 999

private enum class RetentionOption { FOREVER, ONE_MONTH, THREE_MONTHS, SIX_MONTHS, CUSTOM, NEVER }

private fun LocalRetention.toOption(): RetentionOption = when (this) {
    LocalRetention.Forever -> RetentionOption.FOREVER
    LocalRetention.Never -> RetentionOption.NEVER
    LocalRetention.OneMonth -> RetentionOption.ONE_MONTH
    LocalRetention.ThreeMonths -> RetentionOption.THREE_MONTHS
    LocalRetention.SixMonths -> RetentionOption.SIX_MONTHS
    is LocalRetention.Keep -> RetentionOption.CUSTOM
}

/** Short form for the settings row, e.g. "Forever", "3 months", "45 days". */
fun LocalRetention.label(): String = when (this) {
    LocalRetention.Forever -> "Forever"
    LocalRetention.Never -> "Never"
    is LocalRetention.Keep -> periodLabel(amount, unit)
}

private fun periodLabel(amount: Int, unit: RetentionUnit): String {
    val word = when (unit) {
        RetentionUnit.DAYS -> "day"
        RetentionUnit.WEEKS -> "week"
        RetentionUnit.MONTHS -> "month"
    }
    return "$amount $word${if (amount == 1) "" else "s"}"
}

/**
 * Lets the user choose how long memories stay on this device. Presets save as they are; Custom
 * needs a valid amount (1–999) before Save is enabled.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalRetentionSheet(
    current: LocalRetention,
    onSave: (LocalRetention) -> Unit,
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
) {
    var selected by rememberSaveable { mutableStateOf(current.toOption()) }
    val currentCustom = (current as? LocalRetention.Keep)?.takeIf { current.toOption() == RetentionOption.CUSTOM }
    var customAmount by rememberSaveable { mutableStateOf(currentCustom?.amount?.toString() ?: "") }
    var customUnit by rememberSaveable { mutableStateOf(currentCustom?.unit ?: RetentionUnit.DAYS) }

    val customValue = customAmount.toIntOrNull()?.takeIf { it in 1..MAX_CUSTOM_AMOUNT }
    val result: LocalRetention? = when (selected) {
        RetentionOption.FOREVER -> LocalRetention.Forever
        RetentionOption.ONE_MONTH -> LocalRetention.OneMonth
        RetentionOption.THREE_MONTHS -> LocalRetention.ThreeMonths
        RetentionOption.SIX_MONTHS -> LocalRetention.SixMonths
        RetentionOption.CUSTOM -> customValue?.let { LocalRetention.Keep(it, customUnit) }
        RetentionOption.NEVER -> LocalRetention.Never
    }

    RemoteSyncSheet(onDismiss = onDismiss, sheetState = sheetState) {
        SheetHeading(
            title = "Keep memories on this device",
            description = "Once a memory is synced, this decides how long its copy stays on the phone.",
        )
        Column(
            modifier = Modifier
                .padding(top = 18.dp)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RetentionOptionRow(
                title = "Forever",
                description = "Never remove memories from this device",
                isSelected = selected == RetentionOption.FOREVER,
                onSelect = { selected = RetentionOption.FOREVER },
            )
            listOf(
                RetentionOption.ONE_MONTH to LocalRetention.OneMonth,
                RetentionOption.THREE_MONTHS to LocalRetention.ThreeMonths,
                RetentionOption.SIX_MONTHS to LocalRetention.SixMonths,
            ).forEach { (option, preset) ->
                RetentionOptionRow(
                    title = "Keep ${preset.label()}",
                    description = "Remove synced memories older than ${preset.label()}",
                    isSelected = selected == option,
                    onSelect = { selected = option },
                )
            }
            RetentionOptionRow(
                title = "Never",
                description = "Removed once synced",
                isSelected = selected == RetentionOption.NEVER,
                onSelect = { selected = RetentionOption.NEVER },
            )
            RetentionOptionRow(
                title = "Custom",
                description = customValue?.let { "Keep ${periodLabel(it, customUnit)}" }
                    ?: "Choose your own period",
                isSelected = selected == RetentionOption.CUSTOM,
                onSelect = { selected = RetentionOption.CUSTOM },
            )
        }
        AnimatedVisibility(visible = selected == RetentionOption.CUSTOM) {
            CustomPeriodInput(
                amount = customAmount,
                onAmountChange = { input ->
                    customAmount = input.filter(Char::isDigit).take(3)
                },
                isAmountError = customAmount.isNotEmpty() && customValue == null,
                unit = customUnit,
                onUnitChange = { customUnit = it },
                modifier = Modifier.padding(top = 10.dp),
            )
        }
        Button(
            onClick = { result?.let(onSave) },
            enabled = result != null,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .padding(top = 20.dp)
                .fillMaxWidth()
                .height(54.dp),
        ) {
            Text(text = "Save", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RetentionOptionRow(
    title: String,
    description: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = isSelected,
        onClick = onSelect,
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        border = if (isSelected) BorderStroke(2.dp, colors.primary)
        else BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { role = Role.RadioButton },
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            RadioButton(selected = isSelected, onClick = null)
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CustomPeriodInput(
    amount: String,
    onAmountChange: (String) -> Unit,
    isAmountError: Boolean,
    unit: RetentionUnit,
    onUnitChange: (RetentionUnit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val indicatorPosition by animateFloatAsState(
        targetValue = unit.ordinal.toFloat(),
        label = "retentionUnitIndicator",
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = amount,
            onValueChange = onAmountChange,
            singleLine = true,
            isError = isAmountError,
            placeholder = { Text(text = "30") },
            textStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceContainerLow,
                unfocusedContainerColor = colors.surfaceContainerLow,
                errorContainerColor = colors.surfaceContainerLow,
                unfocusedBorderColor = colors.outline,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .width(86.dp)
                .semantics { contentDescription = "Custom period amount" },
        )
        AnimatedSegmentedRow(
            selectedIndex = unit.ordinal,
            options = listOf("Days", "Weeks", "Months"),
            onSelect = { onUnitChange(RetentionUnit.entries[it]) },
            pagerPosition = indicatorPosition,
            modifier = Modifier
                .weight(1f)
                // As tall as the text field next to it.
                .height(56.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun LocalRetentionSheetPreview() {
    MemoriesTheme {
        LocalRetentionSheet(current = LocalRetention.ThreeMonths, onSave = {}, onDismiss = {})
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun LocalRetentionSheetCustomPreview() {
    MemoriesTheme {
        LocalRetentionSheet(
            current = LocalRetention.Keep(45, RetentionUnit.DAYS),
            onSave = {},
            onDismiss = {},
        )
    }
}
