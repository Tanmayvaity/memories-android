package com.example.memories.feature.feature_other.presentation.screens.hidden_memory_settings.components

/** What the hidden memories settings only do after the current lock is passed. */
enum class LockedAction(
    val title: String,
    val lockMessage: String
) {
    CHANGE_LOCK_METHOD(
        title = "Change lock method",
        lockMessage = "Confirm it's you to change the lock method."
    ),
    CHANGE_LOCK_DURATION(
        title = "Change lock duration",
        lockMessage = "Confirm it's you to change the lock duration."
    ),
    CHANGE_PIN(
        title = "Set up or change PIN",
        lockMessage = "Confirm it's you to set a new PIN."
    ),
    UNHIDE_ALL(
        title = "Unhide all hidden memories",
        lockMessage = "Confirm it's you to unhide all hidden memories."
    ),
    DELETE_ALL(
        title = "Delete all hidden memories",
        lockMessage = "Confirm it's you to delete all hidden memories."
    )
}
