package com.example.ruleengine

import com.fasterxml.jackson.databind.ObjectMapper
import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component

@Component
class RabbitMQListener(
    private val ruleEngineService: RuleEngineService,
    private val objectMapper: ObjectMapper,
    meterRegistry: MeterRegistry
) {

    private val processed: Counter = meterRegistry.counter("rule_engine_messages_processed_total")
    private val failed: Counter = meterRegistry.counter("rule_engine_messages_failed_total")

    @RabbitListener(queues = ["device_data_queue"])
    fun receiveMessage(message: String) {
        try {
            val deviceData = objectMapper.readValue(message, DeviceData::class.java)
            ruleEngineService.process(deviceData)
            processed.increment()
        } catch (e: Exception) {
            failed.increment()
            println("Error processing message: ${e.message}")
        }
    }
}