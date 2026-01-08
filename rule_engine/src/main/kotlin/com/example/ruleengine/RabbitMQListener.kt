package com.example.ruleengine

import com.fasterxml.jackson.databind.ObjectMapper
import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import org.springframework.amqp.rabbit.annotation.Queue
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component

@Component
class RabbitMQListener(
    private val ruleEngineService: RuleEngineService,
    private val objectMapper: ObjectMapper,
    meterRegistry: MeterRegistry
) {

    private val processed: Counter = meterRegistry.counter("iot_messages_processed_total", "status", "success")
    private val failed: Counter = meterRegistry.counter("iot_messages_processed_total", "status", "error")
    private val alertsInstant: Counter = meterRegistry.counter("iot_alerts_triggered_total", "rule_type", "instant")
    private val alertsContinuous: Counter = meterRegistry.counter("iot_alerts_triggered_total", "rule_type", "continuous")

    @RabbitListener(queuesToDeclare = [Queue(name = "device_data_queue", durable = "true")])
    fun receiveMessage(message: String) {
        try {
            val deviceData = objectMapper.readValue(message, DeviceData::class.java)
            val result = ruleEngineService.process(deviceData)
            
            if (result.instantTriggered) alertsInstant.increment()
            if (result.continuousTriggered) alertsContinuous.increment()
            
            processed.increment()
        } catch (e: Exception) {
            failed.increment()
            println("Error processing message: ${e.message}")
            // Throwing exception to trigger DLQ/Retry mechanism if configured
            throw e
        }
    }
}