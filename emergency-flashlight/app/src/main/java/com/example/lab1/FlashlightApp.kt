package com.example.lab1
import android.app.Application
import org.koin.core.module.dsl.viewModel
import org.koin.android.ext.koin.androidApplication
import com.example.lab1.presentation.dashboard.FlashlightViewModel
import com.example.lab1.presentation.analytics.AnalyticsViewModel
import com.example.lab1.presentation.settings.SettingsViewModel
import com.example.lab1.data.sensor.SensorReader
import com.example.lab1.data.ble.*
import com.example.lab1.domain.repository.IBleConnector
import com.example.lab1.data.remote.NetworkMonitor
import com.example.lab1.data.actuator.VibrationActuator
import org.koin.core.context.startKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.android.inject
import org.koin.dsl.module
import com.example.lab1.data.local.AppDatabase
import com.example.lab1.data.local.FlashlightSettings
import com.example.lab1.data.remote.CloudApiFactory
import com.example.lab1.domain.repository.SensorRepository
import com.example.lab1.data.repository.DefaultSensorRepository
import com.example.lab1.domain.repository.SettingsRepository
import com.example.lab1.data.logging.DebugLogger
import com.example.lab1.domain.repository.AppLogger
class FlashlightApp : Application() {
    val database: AppDatabase by inject()
    val repository: SensorRepository by inject()
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@FlashlightApp)
            modules(module {
                single { AppDatabase.getInstance(androidContext()) }
                single { CloudApiFactory.create(androidContext()) }
                single<SensorRepository> { DefaultSensorRepository(get(),get<AppDatabase>().sensorDao(),get<AppDatabase>().actuatorEventDao()) }
                single<AppLogger> { DebugLogger() }
                single { FlashlightSettings(androidContext(),get()) }
                single<SettingsRepository> { get<FlashlightSettings>() }
                factory { SensorReader(androidContext()) }
                factory { MockBleScanner() }
                single<IBleConnector> { MockBleConnector() }
                factory { NetworkMonitor(androidContext()) }
                factory { VibrationActuator(androidContext()) }
                viewModel { FlashlightViewModel(androidApplication(),get(),get(),get(),get(),get(),get(),get()) }
                viewModel { AnalyticsViewModel(androidApplication(),get(),get()) }
                viewModel { SettingsViewModel(get(),get()) }
            })
        }
    }
}
