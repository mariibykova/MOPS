package com.example.iotcontroller

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "device_data")
data class DeviceData(
    @Id
    val id: String? = null,
    val deviceId: String,
    val fieldA: Double,
    val timestamp: Long
)