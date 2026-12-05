package com.bexai.bexaiinventory.data.remote.interceptor

import com.bexai.bexaiinventory.data.local.TokenManager
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.Request
import org.junit.jupiter.api.Test

class AuthInterceptorTest {

    private val tokenManager = mockk<TokenManager>()

    @Test
    fun `intercept agrega encabezado Authorization cuando el token es valido`() {
        every { tokenManager.getToken() } returns "test-bearer-token"
        val chain = mockk<Interceptor.Chain>()
        val request = Request.Builder().url("https://api.bexai.com/v1/test").build()
        every { chain.request() } returns request

        val slot = slot<Request>()
        every { chain.proceed(capture(slot)) } returns mockk()

        AuthInterceptor(tokenManager).intercept(chain)

        slot.captured.header("Authorization") shouldBe "Bearer test-bearer-token"
    }

    @Test
    fun `intercept no agrega encabezado Authorization cuando el token es nulo o vacio`() {
        every { tokenManager.getToken() } returns null
        val chain = mockk<Interceptor.Chain>()
        val request = Request.Builder().url("https://api.bexai.com/v1/test").build()
        every { chain.request() } returns request

        val slot = slot<Request>()
        every { chain.proceed(capture(slot)) } returns mockk()

        AuthInterceptor(tokenManager).intercept(chain)

        slot.captured.header("Authorization") shouldBe null
    }
}
