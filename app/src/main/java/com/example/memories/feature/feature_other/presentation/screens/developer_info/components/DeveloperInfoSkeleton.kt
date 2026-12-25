package com.example.memories.feature.feature_other.presentation.screens.developer_info.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.memories.core.presentation.components.ShimmerBox

/** Placeholders shaped like the loaded profile and project cards. */
@Composable
fun DeveloperInfoSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        ProfileSurface {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
                    ShimmerBox(Modifier.size(68.dp, 68.dp), radius = 24.dp)
                    Column(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        ShimmerBox(Modifier.size(130.dp, 14.dp))
                        ShimmerBox(Modifier.size(200.dp, 11.dp))
                        ShimmerBox(Modifier.size(150.dp, 11.dp))
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row {
                    repeat(2) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ShimmerBox(Modifier.size(70.dp, 17.dp))
                            ShimmerBox(Modifier.size(54.dp, 10.dp))
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        ShimmerBox(Modifier.align(Alignment.Start).size(94.dp, 11.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShimmerBox(Modifier.size(112.dp, 15.dp))
                ShimmerBox(Modifier.size(270.dp, 11.dp))
                ShimmerBox(Modifier.size(210.dp, 11.dp))
                ShimmerBox(Modifier.size(140.dp, 11.dp))
            }
        }
    }
}
