package com.example.iotcontroller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class DeviceDataController(
    private val repository: DeviceDataRepository,
    private val rabbitMQSender: RabbitMQSender
) {

    @PostMapping("/data")
    fun receiveData(@RequestBody data: DeviceData): ResponseEntity<String> {
        // Save to MongoDB
        repository.save(data)
        
        // Send to RabbitMQ
        rabbitMQSender.send(data)
        
        return ResponseEntity.ok("Data received and processed")
    }
}