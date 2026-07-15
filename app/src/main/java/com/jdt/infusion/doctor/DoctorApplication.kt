package com.jdt.infusion.doctor

import android.app.Application
import com.jdt.infusion.doctor.data.repository.MockRealtimeDataSource
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class DoctorApplication : Application() {

    @Inject
    lateinit var mockRealtimeDataSource: MockRealtimeDataSource

    override fun onCreate() {
        super.onCreate()
        mockRealtimeDataSource.startSimulation()
    }
}
