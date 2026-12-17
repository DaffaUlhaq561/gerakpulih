package com.example.gerakpulih.di


import android.content.Context
import com.example.gerakpulih.BuildConfig
import com.example.gerakpulih.data.fake.FakePoseRepository
import com.example.gerakpulih.data.local.AppDatabase
import com.example.gerakpulih.data.local.DataStoreUserPreferencesRepository
import com.example.gerakpulih.data.remote.PoseApi
import com.example.gerakpulih.data.repository.DefaultSessionRepository
import com.example.gerakpulih.data.repository.HuggingFacePoseRepository
import com.example.gerakpulih.data.repository.PoseRepository
import com.example.gerakpulih.data.repository.SessionRepository
import com.example.gerakpulih.data.repository.UserPreferencesRepository

class AppContainer(context: Context) {
    private val database = AppDatabase.create(context)

    val poseRepository: PoseRepository =
        if (BuildConfig.USE_FAKE_POSE) FakePoseRepository() else HuggingFacePoseRepository(PoseApi.create())

    val sessionRepository: SessionRepository = DefaultSessionRepository(database.sessionDao())

    val userPreferencesRepository: UserPreferencesRepository = DataStoreUserPreferencesRepository(context)
}