package com.example.memories.feature.feature_other.data.repository

import android.content.Context
import androidx.core.net.toUri
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.await
import androidx.work.workDataOf
import com.example.memories.core.data.data_source.media.MediaManager
import com.example.memories.core.data.data_source.room.dao.MediaDao
import com.example.memories.core.data.data_source.room.dao.MemoryDao
import com.example.memories.core.data.data_source.room.dao.TagDao
import com.example.memories.core.data.data_source.room.database.MemoryDatabase
import com.example.memories.feature.feature_other.data.worker.DeleteAllDataWorker
import com.example.memories.feature.feature_other.domain.model.DeleteAllDataSummary
import com.example.memories.feature.feature_other.domain.model.DeletionStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DeleteAllDataServiceImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val workManager: WorkManager,
    private val memoryDao: MemoryDao,
    private val mediaDao: MediaDao,
    private val tagDao: TagDao,
    private val mediaManager: MediaManager,
    private val db: MemoryDatabase
) {
    suspend fun getSummary(includeHidden: Boolean): DeleteAllDataSummary {
        val media = if (includeHidden) mediaDao.getAllMedia() else mediaDao.getAllVisibleMedia()
        val visibleMemoryCount = memoryDao.getTotalMemoryCount().first()
        val hiddenMemoryCount = memoryDao.getHiddenMemoryCount().first()
        return DeleteAllDataSummary(
            includesHidden = includeHidden,
            memoryCount = visibleMemoryCount + if (includeHidden) hiddenMemoryCount else 0,
            hiddenMemoryCount = hiddenMemoryCount,
            mediaCount = media.size,
            tagCount = if (includeHidden) tagDao.getTagCount() else tagDao.getTagCountWithoutHiddenMemories(),
            databaseBytes = if (includeHidden || hiddenMemoryCount == 0) {
                context.getDatabasePath(db.openHelper.databaseName).length()
            } else null,
            mediaBytes = mediaManager.getInternalFilesSize(media.map { it.uri.toUri() })
        )
    }

    /** Starts the deletion, or follows the one that is already running. */
    fun deleteAllData(includeHidden: Boolean): Flow<DeletionStatus> = flow {
        val request = OneTimeWorkRequestBuilder<DeleteAllDataWorker>()
            .addTag(WORK_NAME)
            .setInputData(workDataOf(DeleteAllDataWorker.INCLUDE_HIDDEN to includeHidden))
            .build()
        // Waits, or the first status could be the one of an earlier deletion.
        workManager.enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.KEEP, request).await()
        emitAll(workInfo.map { it.toStatus() })
    }

    /** Follows a deletion that was started earlier; emits nothing if none is running. */
    fun followRunningDeletion(): Flow<DeletionStatus> = flow {
        val isRunning = workInfo.first()?.state?.isFinished == false
        if (isRunning) emitAll(workInfo.map { it.toStatus() })
    }

    private val workInfo: Flow<WorkInfo?>
        get() = workManager.getWorkInfosForUniqueWorkFlow(WORK_NAME).map { it.firstOrNull() }

    private fun WorkInfo?.toStatus(): DeletionStatus = when (this?.state) {
        WorkInfo.State.SUCCEEDED -> DeletionStatus.Success

        WorkInfo.State.FAILED, WorkInfo.State.CANCELLED -> DeletionStatus.Error(
            deletedMedia = outputData.deletedMedia,
            totalMedia = outputData.totalMedia
        )

        else -> DeletionStatus.InProgress(
            deletedMedia = this?.progress?.deletedMedia ?: 0,
            totalMedia = this?.progress?.totalMedia ?: 0
        )
    }

    private val Data.deletedMedia get() = getInt(DeleteAllDataWorker.DELETED_MEDIA, 0)
    private val Data.totalMedia get() = getInt(DeleteAllDataWorker.TOTAL_MEDIA, 0)

    private companion object {
        const val WORK_NAME = DeleteAllDataWorker.DELETE_ALL_DATA_WORKER
    }
}
