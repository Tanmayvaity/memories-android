package com.example.memories.feature.feature_other

import android.net.Uri
import androidx.concurrent.futures.CallbackToFutureAdapter
import androidx.work.ListenableWorker.Result
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.memories.core.data.data_source.media.MediaManager
import com.example.memories.core.data.data_source.room.Entity.MediaEntity
import com.example.memories.core.data.data_source.room.dao.MediaDao
import com.example.memories.core.data.data_source.room.database.MemoryDatabase
import com.example.memories.feature.feature_other.data.worker.DeleteAllDataWorker
import io.mockk.coEvery
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DeleteAllDataWorkerTest {

    private val first = mockk<Uri>()
    private val second = mockk<Uri>()
    private val mediaDao = mockk<MediaDao>()
    private val mediaManager = mockk<MediaManager>()
    private val db = mockk<MemoryDatabase>(relaxed = true)
    private val workerParams = mockk<WorkerParameters>(relaxed = true) {
        every { progressUpdater.updateProgress(any(), any(), any()) } answers {
            CallbackToFutureAdapter.getFuture { it.set(null) }
        }
    }
    private val worker = DeleteAllDataWorker(
        appContext = mockk(relaxed = true),
        workerParams = workerParams,
        mediaDao = mediaDao,
        mediaManager = mediaManager,
        db = db
    )

    @Before
    fun setUp() {
        mockkStatic(Uri::class)
        every { Uri.parse("first") } returns first
        every { Uri.parse("second") } returns second
        coEvery { mediaDao.getAllMedia() } returns listOf(media("first"), media("second"))
    }

    @After
    fun tearDown() = unmockkStatic(Uri::class)

    @Test
    fun deletesTheFilesBeforeTheDatabase() = runTest {
        coEvery { mediaManager.deleteInternalFile(any()) } returns true

        assertEquals(Result.success(), worker.doWork())

        coVerifyOrder {
            mediaManager.deleteInternalFile(first)
            mediaManager.deleteInternalFile(second)
            db.clearAllTables()
        }
    }

    @Test
    fun keepsTheDatabaseWhenAFileIsLeft() = runTest {
        coEvery { mediaManager.deleteInternalFile(first) } returns false
        coEvery { mediaManager.deleteInternalFile(second) } returns true

        assertEquals(Result.failure(counts(deleted = 1, total = 2)), worker.doWork())

        verify(exactly = 0) { db.clearAllTables() }
    }

    @Test
    fun reportsTheDeletedFilesWhenTheDatabaseFails() = runTest {
        coEvery { mediaManager.deleteInternalFile(any()) } returns true
        every { db.clearAllTables() } throws IllegalStateException()

        assertEquals(Result.failure(counts(deleted = 2, total = 2)), worker.doWork())
    }

    private fun counts(deleted: Int, total: Int) = workDataOf(
        DeleteAllDataWorker.DELETED_MEDIA to deleted,
        DeleteAllDataWorker.TOTAL_MEDIA to total
    )

    private fun media(uri: String) = MediaEntity(
        mediaId = uri,
        memoryId = "memory",
        uri = uri,
        hidden = false,
        favourite = false,
        timeStamp = 0L,
        longitude = null,
        latitude = null
    )
}
