package com.example.memories.feature.feature_other.data.worker

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.memories.core.data.data_source.media.MediaManager
import com.example.memories.core.data.data_source.room.dao.MediaDao
import com.example.memories.core.data.data_source.room.database.DatabaseCleaner
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class DeleteAllDataWorker @AssistedInject constructor(
    @Assisted val appContext: Context,
    @Assisted val workerParams: WorkerParameters,
    val mediaDao: MediaDao,
    val mediaManager: MediaManager,
    val databaseCleaner: DatabaseCleaner
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val DELETE_ALL_DATA_WORKER = "DELETE_ALL_DATA_WORKER"
        const val INCLUDE_HIDDEN = "include_hidden"
        const val DELETED_MEDIA = "deleted_media"
        const val TOTAL_MEDIA = "total_media"
        private const val TAG = "DeleteAllDataWorker"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        var deleted = 0
        var total = 0
        // Keeps the hidden memories if the choice is missing, because a deletion can't be undone.
        val includeHidden = inputData.getBoolean(INCLUDE_HIDDEN, false)
        try {
            val media = if (includeHidden) mediaDao.getAllMedia() else mediaDao.getAllVisibleMedia()
            val uris = media.map { it.uri.toUri() }
            total = uris.size
            // Every progress update is a database write, so only report about 100 of them.
            val reportEvery = (total / 100).coerceAtLeast(1)
            setProgress(mediaCounts(deleted, total))
            uris.forEachIndexed { index, uri ->
                if (mediaManager.deleteInternalFile(uri)) deleted++
                if ((index + 1) % reportEvery == 0) setProgress(mediaCounts(deleted, total))
            }
            if (deleted < total) {
                Result.failure(mediaCounts(deleted, total))
            } else {
                // Cleared last: after a failure, "Try again" still needs the file paths.
                if (includeHidden) databaseCleaner.deleteEverything()
                else databaseCleaner.deleteAllExceptHidden()
                Result.success()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "doWork: couldn't delete all data", e)
            Result.failure(mediaCounts(deleted, total))
        }
    }

    private fun mediaCounts(deleted: Int, total: Int): Data =
        workDataOf(DELETED_MEDIA to deleted, TOTAL_MEDIA to total)
}
