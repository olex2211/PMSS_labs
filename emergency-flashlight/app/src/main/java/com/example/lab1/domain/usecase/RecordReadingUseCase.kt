package com.example.lab1.domain.usecase

import com.example.lab1.domain.model.SensorReading
import com.example.lab1.domain.repository.SensorRepository

class RecordReadingUseCase(private val repository: SensorRepository) {
    suspend operator fun invoke(reading: SensorReading): Long {
        require(listOf(reading.x, reading.y, reading.z, reading.magnitudeG).all { it.isFinite() })
        require(reading.magnitudeG >= 0 && reading.timestamp >= 0)
        return repository.record(reading)
    }
}
