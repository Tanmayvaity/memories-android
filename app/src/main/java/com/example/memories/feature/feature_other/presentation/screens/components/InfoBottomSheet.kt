package com.example.memories.feature.feature_other.presentation.screens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.ui.theme.Fraunces

/** Sheet with an icon tile, a title and a short text above its [buttons]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoBottomSheet(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    tileColor: Color = MaterialTheme.colorScheme.errorContainer,
    tileContentColor: Color = MaterialTheme.colorScheme.onErrorContainer,
    isCentered: Boolean = false,
    buttons: @Composable ColumnScope.() -> Unit
) {
    val textAlign = if (isCentered) TextAlign.Center else TextAlign.Start
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            horizontalAlignment = if (isCentered) Alignment.CenterHorizontally else Alignment.Start,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(if (isCentered) 58.dp else 46.dp)
                    .background(tileColor, RoundedCornerShape(if (isCentered) 20.dp else 15.dp))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tileContentColor,
                    modifier = Modifier.size(if (isCentered) 27.dp else 21.dp)
                )
            }
            Text(
                text = title,
                fontFamily = Fraunces,
                fontSize = 21.sp,
                lineHeight = 26.sp,
                letterSpacing = 0.sp,
                textAlign = textAlign,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = subtitle,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = textAlign,
                modifier = Modifier.padding(top = 9.dp)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 22.dp),
                content = buttons
            )
        }
    }
}

/** Filled full-width button for the bottom of a sheet. */
@Composable
fun SheetPrimaryButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(text = text, fontWeight = FontWeight.SemiBold)
    }
}
