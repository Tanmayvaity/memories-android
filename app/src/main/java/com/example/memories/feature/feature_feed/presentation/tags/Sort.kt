package com.example.memories.feature.feature_feed.presentation.tags

import androidx.annotation.DrawableRes
import com.example.memories.R
import com.example.memories.feature.feature_feed.domain.model.FilterOption

enum class SortBy(
    override val title: String,
    override val description: String,
    @DrawableRes override val icon: Int
) : FilterOption {
    Count("Memory count", "Number of memories", R.drawable.ic_count),
    Label("Name", "Alphabetical (A-Z)", R.drawable.ic_language)
}

