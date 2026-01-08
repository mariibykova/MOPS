package com.example.iotcontroller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry

@RestController
class DeviceDataController(
    private val repository: DeviceDataRepository,
    private val rabbitMQSender: RabbitMQSender,
    meterRegistry: MeterRegistry
) {

    private val receivedAccepted: Counter = meterRegistry.counter("iot_telemetry_received_total", "status", "accepted")
    private val receivedRejected: Counter = meterRegistry.counter("iot_telemetry_received_total", "status", "rejected")
    private val receivedDuplicate: Counter = meterRegistry.counter("iot_telemetry_received_total", "status", "duplicate")

    @PostMapping("/data")
    fun receiveData(@RequestBody data: DeviceData): ResponseEntity<String> {
        // Validation
        if (data.deviceId.isBlank() || data.fieldA < -1000000 || data.fieldA > 1000000) {
            receivedRejected.increment()
            return ResponseEntity.badRequest().body("Invalid data")
        }

        // Deduplication
        if (repository.existsByDeviceIdAndTimestamp(data.deviceId, data.timestamp)) {
            receivedDuplicate.increment()
            return ResponseEntity.status(409).body("Duplicate packet")
        }

        // Save to MongoDB
        repository.save(data)
        
        // Send to RabbitMQ
        rabbitMQSender.send(data)
        
        receivedAccepted.increment()
        return ResponseEntity.ok("Data received and processed")
    }
}