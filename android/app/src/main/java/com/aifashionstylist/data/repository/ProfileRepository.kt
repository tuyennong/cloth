package com.aifashionstylist.data.repository

import com.aifashionstylist.core.network.ApiExecutor
import com.aifashionstylist.core.network.FashionApi
import com.aifashionstylist.data.model.Measurements
import com.aifashionstylist.data.model.MeasurementsIn
import com.aifashionstylist.data.model.Preferences
import com.aifashionstylist.data.model.PreferencesIn
import com.aifashionstylist.data.model.Profile
import com.aifashionstylist.data.model.ProfileUpdate

class ProfileRepository(
    private val api: FashionApi,
    private val executor: ApiExecutor,
) {
    suspend fun profile(): Result<Profile> = executor.call { api.profile() }

    suspend fun updateProfile(update: ProfileUpdate): Result<Profile> =
        executor.call { api.updateProfile(update) }

    suspend fun preferences(): Result<Preferences> = executor.call { api.preferences() }

    suspend fun updatePreferences(preferences: PreferencesIn): Result<Preferences> =
        executor.call { api.updatePreferences(preferences) }

    suspend fun updateMeasurements(measurements: MeasurementsIn): Result<Measurements> =
        executor.call { api.updateMeasurements(measurements) }
}
