package com.example.frontdesk.model

// perKzt is how much of this currency 1 KZT buys
data class CurrencyRate(val code: String, val perKzt: Double) {
    val kztPerUnit: Double
        get() = 1 / perKzt

    fun fromKzt(amount: Int): Double = amount * perKzt
}

// updatedAt is null when the server didn't say when the rates were updated
data class ExchangeRates(val rates: List<CurrencyRate>, val updatedAt: Long?)
