package com.example.iotcontroller

import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface DeviceDataRepository : MongoRepository<DeviceData, String> {
    fun existsByDeviceIdAndTimestamp(deviceId: String, timestamp: Long): Boolean
}