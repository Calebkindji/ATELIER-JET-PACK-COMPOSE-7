package com.example.pays.data

import com.example.pays.model.Country
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface CountryApi {
    @GET("all?fields=name,capital,population,flags,continents,cca2")
    suspend fun getAllCountries(): List<Country>

    @GET("region/{region}?fields=name,capital,population,flags,continents,cca2")
    suspend fun getCountriesByRegion(@Path("region") region: String): List<Country>

    object Factory {
        fun create(): CountryApi {
            return Retrofit.Builder()
                .baseUrl("https://restcountries.com/v3.1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(CountryApi::class.java)
        }
    }
}
