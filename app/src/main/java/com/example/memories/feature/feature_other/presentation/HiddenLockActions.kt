package com.example.memories.feature.feature_other.presentation

import com.example.memories.feature.feature_other.domain.model.LockMethod

/** What HiddenLockPrompt needs to check the lock; the defaults, for previews, never unlock. */
class HiddenLockActions(
    val getLockToAsk: suspend (skipIfUnlocked: Boolean) -> LockMethod? = { null },
    val isPinCorrect: suspend (pin: String) -> Boolean = { false },
    val onLockPassed: () -> Unit = {}
)
