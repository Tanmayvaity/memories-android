package com.example.memories.core.presentation

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector

data class MenuItem(
    val title : String,
    val content : String? = null,
    @DrawableRes val icon : Int,
    val iconContentDescription : String = "",
    // Drawn in the error colors, for actions like Delete.
    val isDestructive : Boolean = false,
    // Draws the icon on a filled tile, for the main action of a sheet.
    val isPrimary : Boolean = false,
    val onClick : () -> Unit = {}
)

data class ContextualMenuItem(
    val title : String,
    val selectedIcon : ImageVector,
    val unselectedIcon : ImageVector,
    val onClick: () -> Unit,
    val selectedIconContentDescription : String,
    val unselectedIconContentDescription : String
)