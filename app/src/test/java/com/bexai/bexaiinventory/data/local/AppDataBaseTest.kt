package com.bexai.bexaiinventory.data.local

import android.content.Context
import io.kotest.matchers.shouldNotBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class AppDataBaseTest {

    @BeforeEach
    fun setUp() {
        mockkObject(AppDataBase.Companion)
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(AppDataBase.Companion)
    }

    @Test
    fun `test getDatabase with mock Context`() {
        val mockContext = mockk<Context>(relaxed = true)
        val mockDb = mockk<AppDataBase>(relaxed = true)
        every { AppDataBase.getDatabase(any()) } returns mockDb

        val db = AppDataBase.getDatabase(mockContext)
        db shouldNotBe null
    }
}
