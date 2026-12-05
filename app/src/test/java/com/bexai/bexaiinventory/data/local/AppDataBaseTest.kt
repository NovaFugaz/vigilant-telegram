package com.bexai.bexaiinventory.data.local

import android.content.Context
import io.kotest.matchers.shouldNotBe
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test

class AppDataBaseTest {

    @Test
    fun `test getDatabase with mock Context`() {
        val mockContext = mockk<Context>(relaxed = true)
        val mockAppContext = mockk<Context>(relaxed = true)
        every { mockContext.applicationContext } returns mockAppContext

        val db = AppDataBase.getDatabase(mockContext)
        db shouldNotBe null
    }
}
