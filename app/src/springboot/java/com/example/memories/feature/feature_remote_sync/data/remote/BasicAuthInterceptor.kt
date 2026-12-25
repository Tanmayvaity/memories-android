package com.example.memories.feature.feature_remote_sync.data.remote

import com.example.memories.feature.feature_remote_sync.data.data_source.SessionDatastore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.Response

/** Signs every request as the saved user, unless the request brings its own credentials. */
class BasicAuthInterceptor(
    private val sessionDatastore: SessionDatastore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.header(AUTHORIZATION) != null) return chain.proceed(request)

        // Blocking is fine here: OkHttp runs this on its own background thread.
        val session = runBlocking { sessionDatastore.session.first() }
        val email = session?.user?.email ?: return chain.proceed(request)
        return chain.proceed(
            request.newBuilder()
                .header(AUTHORIZATION, basicCredentials(email, session.password))
                .build()
        )
    }

    private companion object {
        const val AUTHORIZATION = "Authorization"
    }
}

/** UTF-8 to match Spring; OkHttp's default would break passwords with non-Latin characters. */
fun basicCredentials(email: String, password: String): String =
    Credentials.basic(email, password, Charsets.UTF_8)
