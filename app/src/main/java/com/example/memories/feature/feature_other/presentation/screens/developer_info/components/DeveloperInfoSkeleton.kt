package com.example.memories.feature.feature_other.presentation.screens.developer_info.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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
                    SkeletonBlock(width = 68.dp, height = 68.dp, radius = 24.dp)
                    Column(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        SkeletonBlock(width = 130.dp, height = 14.dp)
                        SkeletonBlock(width = 200.dp, height = 11.dp)
                        SkeletonBlock(width = 150.dp, height = 11.dp)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row {
                    repeat(2) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SkeletonBlock(width = 70.dp, height = 17.dp)
                            SkeletonBlock(width = 54.dp, height = 10.dp)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        SkeletonBlock(width = 94.dp, height = 11.dp, modifier = Modifier.align(Alignment.Start))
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
                SkeletonBlock(width = 112.dp, height = 15.dp)
                SkeletonBlock(width = 270.dp, height = 11.dp)
                SkeletonBlock(width = 210.dp, height = 11.dp)
                SkeletonBlock(width = 140.dp, height = 11.dp)
            }
        }
        Spacer(modifier = Modifier.height(30.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
            Text(
                text = "Fetching developer info",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SkeletonBlock(
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    radius: Dp = height / 2,
    color: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .background(color, RoundedCornerShape(radius))
    )
}
