package com.example.memories.feature.feature_remote_sync.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UsernameValidatorTest {

    @Test
    fun validHandles_pass() {
        listOf("tan", "tanmay.v", "tanmay_97", "a.b_c", "x".repeat(20)).forEach {
            assertTrue(it, UsernameValidator.isValid(it))
        }
    }

    @Test
    fun tooShortOrTooLong_fail() {
        assertNotNull(UsernameValidator.validate("ab"))
        assertNotNull(UsernameValidator.validate("x".repeat(21)))
    }

    @Test
    fun disallowedCharacters_fail() {
        listOf("Tanmay", "tan may", "tan-may", "tan@may", "तनमय").forEach {
            assertFalse(it, UsernameValidator.isValid(it))
        }
    }

    @Test
    fun leadingOrTrailingDot_fails() {
        assertFalse(UsernameValidator.isValid(".tanmay"))
        assertFalse(UsernameValidator.isValid("tanmay."))
    }

    @Test
    fun normalize_lowercasesAndDropsWhitespace() {
        assertEquals("tanmayv", UsernameValidator.normalize(" Tanmay V "))
    }
}
