package com.example.memories.feature.feature_other

import com.example.memories.feature.feature_other.domain.model.GithubUserInfo
import com.example.memories.feature.feature_other.presentation.screens.developer_info.components.formatJoinDate
import com.google.gson.Gson
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.util.Locale

class GithubUserInfoTest {

    private val defaultLocale = Locale.getDefault()

    @Before
    fun setUp() = Locale.setDefault(Locale.US)

    @After
    fun tearDown() = Locale.setDefault(defaultLocale)

    @Test
    fun handleAndJoinDateAreReadFromGithubJson() {
        val user = Gson().fromJson(
            """{"id": 1, "login": "Tanmayvaity", "name": null, "created_at": "2023-10-05T10:00:00Z"}""",
            GithubUserInfo::class.java
        )

        assertEquals("Tanmayvaity", user.login)
        assertEquals("2023-10-05T10:00:00Z", user.createdAt)
        assertNull(user.name)
    }

    @Test
    fun joinDateShowsMonthAndYear() {
        assertEquals("Oct 2023", formatJoinDate("2023-10-05T10:00:00Z"))
    }

    @Test
    fun unreadableJoinDateIsNull() {
        assertNull(formatJoinDate("not a date"))
    }
}
