package com.example.iotcontroller

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

import org.springframework.data.mongodb.core.index.CompoundIndex
import org.springframework.data.mongodb.core.index.CompoundIndexes

@Document(collection = "device_data")
@CompoundIndexes(
    CompoundIndex(name = "device_timestamp_idx", def = "{'deviceId': 1, 'timestamp': 1}")
)
data class DeviceData(
    @Id
    val id: String? = null,
    val deviceId: String,
    val fieldA: Double,
    val timestamp: Long
)