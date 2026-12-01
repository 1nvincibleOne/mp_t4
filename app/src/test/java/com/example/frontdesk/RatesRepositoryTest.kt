package com.example.frontdesk

import com.example.frontdesk.data.RatesRepository
import com.example.frontdesk.data.remote.ExchangeRateApi
import com.example.frontdesk.data.remote.RatesResponse
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class RatesRepositoryTest {
    private fun repo(json: String?) = RatesRepository(object : ExchangeRateApi {
        override suspend fun getLatest(base: String): Response<RatesResponse> =
            if (json == null) Response.success<RatesResponse>(204, null) else Response.success(Gson().fromJson(json, RatesResponse::class.java))
    })

    private fun errorOf(json: String?): String? = try {
        runBlocking { repo(json).getRates() }
        null
    } catch (e: IllegalStateException) {
        e.message
    }

    @Test fun emptyBody() = assertEquals("The rates service sent an empty response", errorOf(null))

    @Test fun emptyRates() = assertEquals("The rates service sent no rates", errorOf("""{"result":"success","base_code":"KZT","rates":{}}"""))

    @Test fun errorResult() = assertEquals("The rates service returned an error", errorOf("""{"result":"error","error-type":"unsupported-code"}"""))

    @Test fun nullRateSkippedAndNoTimestamp() = runBlocking {
        val rates = repo("""{"result":"success","base_code":"KZT","rates":{"KZT":1,"USD":null,"EUR":0.002,"XXX":0}}""").getRates()
        assertEquals(listOf("EUR"), rates.rates.map { it.code })
        assertNull(rates.updatedAt)
        assertTrue(rates.rates.first().kztPerUnit > 0)
    }
}
