package com.example.memories.feature.feature_other.domain.model

sealed interface DeletionStatus {
    data object Idle : DeletionStatus
    data class InProgress(val deletedMedia: Int = 0, val totalMedia: Int = 0) : DeletionStatus
    data object Success : DeletionStatus

    /** Nothing but the first [deletedMedia] files is gone, so trying again is safe. */
    data class Error(val deletedMedia: Int = 0, val totalMedia: Int = 0) : DeletionStatus
}
