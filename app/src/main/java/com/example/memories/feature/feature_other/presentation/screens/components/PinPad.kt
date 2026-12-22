package com.example.memories.feature.feature_other.presentation.screens.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.memories.R
import com.example.memories.ui.theme.MemoriesTheme

/** Digits 1 to 9, then 0 and a delete key. */
@Composable
fun PinPad(
    modifier: Modifier = Modifier,
    onDigitClick: (Int) -> Unit = {},
    onBackSpaceClick: () -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        for (row in 0 until 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (col in 1..3) {
                    PinKey(
                        modifier = Modifier.weight(1f),
                        digit = row * 3 + col,
                        onClick = onDigitClick
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Spacer(modifier = Modifier.weight(1f))
            PinKey(modifier = Modifier.weight(1f), digit = 0, onClick = onDigitClick)
            PinKey(
                modifier = Modifier.weight(1f),
                onClick = { onBackSpaceClick() },
                iconRes = R.drawable.ic_backspace,
                contentDescription = "Delete last digit"
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PinPadPreview() {
    MemoriesTheme {
        PinPad()
    }
}
