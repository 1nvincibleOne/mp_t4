package com.example.frontdesk

import android.app.Application
import androidx.room.Room
import com.example.frontdesk.data.HotelDatabase
import com.example.frontdesk.data.HotelRepository
import com.example.frontdesk.data.RatesRepository
import com.example.frontdesk.data.remote.ExchangeRateApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Created once when the app starts, so there is only one database and one API client for the whole app
class FrontDeskApplication : Application() {
    val repository: HotelRepository by lazy {
        val database = Room.databaseBuilder(this, HotelDatabase::class.java, "hotel.db").build()
        HotelRepository(database.stayDao())
    }

    val ratesRepository: RatesRepository by lazy {
        val api = Retrofit.Builder()
            .baseUrl("https://open.er-api.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExchangeRateApi::class.java)
        RatesRepository(api)
    }
}
