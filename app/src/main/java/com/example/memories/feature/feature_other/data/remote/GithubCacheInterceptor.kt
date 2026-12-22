package com.example.memories.feature.feature_other.data.remote

import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Reuses saved GitHub responses for up to an hour, and for any age when the network fails. */
class GithubCacheInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val request = if (original.header("Cache-Control") == null) {
            original.newBuilder().cacheControl(REUSE_FOR_AN_HOUR).build()
        } else {
            original
        }

        return try {
            chain.proceed(request)
        } catch (e: IOException) {
            val saved = chain.proceed(
                original.newBuilder().cacheControl(CacheControl.FORCE_CACHE).build()
            )
            if (!saved.isSuccessful) {
                // Nothing saved: rethrow so the screen can still tell offline from a timeout.
                saved.close()
                throw e
            }
            saved
        }
    }

    private companion object {
        val REUSE_FOR_AN_HOUR: CacheControl = CacheControl.Builder()
            .maxStale(1, TimeUnit.HOURS)
            .build()
    }
}
