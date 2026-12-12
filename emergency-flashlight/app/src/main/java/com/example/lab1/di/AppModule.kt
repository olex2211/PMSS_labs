package com.example.lab1.di

import com.example.lab1.data.actuator.FlashlightController
import com.example.lab1.data.actuator.VibrationActuator
import com.example.lab1.data.ble.*
import com.example.lab1.data.local.AppDatabase
import com.example.lab1.data.local.FlashlightSettings
import com.example.lab1.data.logging.DebugLogger
import com.example.lab1.data.ml.TfliteActivityModel
import com.example.lab1.data.remote.CloudApiFactory
import com.example.lab1.data.remote.NetworkMonitor
import com.example.lab1.data.repository.DefaultSensorRepository
import com.example.lab1.data.sensor.SensorReader
import com.example.lab1.domain.repository.*
import com.example.lab1.domain.usecase.ApplySmartRuleUseCase
import com.example.lab1.domain.usecase.RecordReadingUseCase
import com.example.lab1.presentation.analytics.AnalyticsViewModel
import com.example.lab1.presentation.dashboard.FlashlightViewModel
import com.example.lab1.presentation.settings.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { AppDatabase.getInstance(androidContext()) }
    single { CloudApiFactory.create(androidContext()) }
    single<SensorRepository> {
        val db = get<AppDatabase>()
        DefaultSensorRepository(get(), db.sensorDao(), db.actuatorEventDao())
    }
    single<AppLogger> { DebugLogger() }
    single<SettingsRepository> { FlashlightSettings(androidContext(), get()) }
    factory<SensorSource> { SensorReader(androidContext()) }
    factory<BleScanner> { MockBleScanner() }
    single<IBleConnector> { MockBleConnector() }
    factory<NetworkSource> { NetworkMonitor(androidContext()) }
    factory<HapticActuator> { VibrationActuator(androidContext()) }
    factory<LightActuator> { FlashlightController(androidContext()) }
    single<ActivityModelFactory> {
        val context = androidContext()
        ActivityModelFactory { TfliteActivityModel(context) }
    }
    factory { ApplySmartRuleUseCase() }
    factory { RecordReadingUseCase(get()) }
    viewModelOf(::FlashlightViewModel)
    viewModelOf(::AnalyticsViewModel)
    viewModelOf(::SettingsViewModel)
}
