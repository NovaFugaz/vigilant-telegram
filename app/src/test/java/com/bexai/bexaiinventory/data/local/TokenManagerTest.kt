package com.bexai.bexaiinventory.data.local

import android.content.Context
import android.content.SharedPreferences
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class TokenManagerTest {

    private val context = mockk<Context>()
    private val sharedPreferences = mockk<SharedPreferences>()
    private val editor = mockk<SharedPreferences.Editor>()

    @BeforeEach
    fun setUp() {
        every { context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE) } returns sharedPreferences
        every { sharedPreferences.edit() } returns editor
        every { editor.putString(any(), any()) } returns editor
        every { editor.remove(any()) } returns editor
        every { editor.apply() } returns Unit
    }

    @Test
    fun `saveToken guarda el token en SharedPreferences`() {
        val tokenManager = TokenManager(context)
        tokenManager.saveToken("my-token")

        verify { editor.putString("jwt_token", "my-token") }
        verify { editor.apply() }
    }

    @Test
    fun `getToken obtiene el token de SharedPreferences`() {
        every { sharedPreferences.getString("jwt_token", null) } returns "my-token"

        val tokenManager = TokenManager(context)
        tokenManager.getToken() shouldBe "my-token"
    }

    @Test
    fun `clearToken elimina el token`() {
        val tokenManager = TokenManager(context)
        tokenManager.clearToken()

        verify { editor.remove("jwt_token") }
        verify { editor.apply() }
    }
}
