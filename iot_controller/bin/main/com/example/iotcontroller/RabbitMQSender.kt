package com.example.iotcontroller

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.amqp.core.Queue
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Service

@Configuration
class RabbitMQConfig {
    @Bean
    fun queue(): Queue {
        return Queue("device_data_queue", true)
    }
}

@Service
class RabbitMQSender(
    private val rabbitTemplate: RabbitTemplate,
    private val objectMapper: ObjectMapper
) {
    fun send(deviceData: DeviceData) {
        val message = objectMapper.writeValueAsString(deviceData)
        rabbitTemplate.convertAndSend("device_data_queue", message)
    }
}