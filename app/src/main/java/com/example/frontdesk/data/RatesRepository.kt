package com.example.frontdesk.data

import com.example.frontdesk.data.remote.ExchangeRateApi
import com.example.frontdesk.model.CurrencyRate
import com.example.frontdesk.model.ExchangeRates
import retrofit2.HttpException

// Currencies guests ask about most, shown at the top in this order
private val popularCurrencies = listOf("USD", "EUR", "RUB", "CNY", "GBP", "TRY", "KGS", "UZS", "AED", "KRW", "JPY")

class RatesRepository(private val api: ExchangeRateApi) {
    // Throws IOException (no connection), HttpException (bad status) or
    // IllegalStateException (the response is empty, an error or has no usable rates)
    suspend fun getRates(): ExchangeRates {
        val http = api.getLatest("KZT")
        if (!http.isSuccessful) throw HttpException(http)
        val response = checkNotNull(http.body()) { "The rates service sent an empty response" }
        check(response.result == "success" && response.baseCode == "KZT") { "The rates service returned an error" }

        // Missing, zero or broken rates are skipped instead of shown as nonsense
        val all = response.rates.orEmpty()
            .filterKeys { it != "KZT" }
            .mapNotNull { (code, perKzt) -> perKzt?.takeIf { it > 0 && it.isFinite() }?.let { CurrencyRate(code, it) } }
        check(all.isNotEmpty()) { "The rates service sent no rates" }

        val (popular, others) = all.partition { it.code in popularCurrencies }
        return ExchangeRates(
            rates = popular.sortedBy { popularCurrencies.indexOf(it.code) } + others.sortedBy { it.code },
            updatedAt = response.lastUpdateUnix?.let { it * 1000 },
        )
    }
}
