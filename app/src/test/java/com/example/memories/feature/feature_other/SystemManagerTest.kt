package com.example.memories.feature.feature_other

import android.content.Context
import com.example.memories.feature.feature_other.data.repository.data_source.SystemManager
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SystemManagerTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun deleteCacheDataEmptiesEveryCacheFolder() = runTest {
        val cache = folder.newFolder("cache")
        val codeCache = folder.newFolder("code_cache")
        val externalCache = folder.newFolder("external_cache")
        val files = folder.newFolder("files")
        val context = mockk<Context> {
            every { cacheDir } returns cache
            every { codeCacheDir } returns codeCache
            // A missing SD card shows up as a null folder.
            every { externalCacheDirs } returns arrayOf(externalCache, null)
        }
        File(cache, "images").mkdir()
        File(cache, "images/temp.jpg").writeText("12345")
        File(cache, "github").mkdir()
        File(cache, "github/journal").writeText("123")
        File(codeCache, "shader").writeText("12")
        File(externalCache, "preview").writeText("1")
        val memory = File(files, "memory.jpg").apply { writeText("keep") }

        val freed = SystemManager(context).deleteCacheData()

        assertEquals(Result.success(11L), freed)
        listOf(cache, codeCache, externalCache).forEach { dir ->
            assertEquals(emptyList<String>(), dir.list()?.toList())
        }
        assertTrue(memory.exists())
    }
}
