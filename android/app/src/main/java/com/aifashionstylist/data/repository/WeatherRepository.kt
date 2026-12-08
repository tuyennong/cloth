package com.aifashionstylist.data.repository

import com.aifashionstylist.core.network.ApiExecutor
import com.aifashionstylist.core.network.FashionApi
import com.aifashionstylist.data.model.Weather

class WeatherRepository(
    private val api: FashionApi,
    private val executor: ApiExecutor,
) {
    suspend fun current(
        location: String? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        plannedTime: String? = null,
    ): Result<Weather> = executor.call {
        api.currentWeather(location, latitude, longitude, plannedTime)
    }

    suspend fun forecast(
        location: String? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        plannedTime: String? = null,
    ): Result<Weather> = executor.call {
        api.weatherForecast(location, latitude, longitude, plannedTime)
    }
}
