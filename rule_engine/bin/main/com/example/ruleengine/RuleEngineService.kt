package com.example.ruleengine

import org.springframework.stereotype.Service
import java.util.concurrent.ConcurrentHashMap

@Service
class RuleEngineService {

    private val deviceHistory = ConcurrentHashMap<String, MutableList<DeviceData>>()

    fun process(data: DeviceData) {
        checkInstantRule(data)
        checkContinuousRule(data)
    }

    private fun checkInstantRule(data: DeviceData) {
        if (data.deviceId == "42" && data.fieldA > 5) {
            println("Instant Rule Triggered: Device ${data.deviceId} has fieldA > 5 (${data.fieldA})")
        }
    }

    private fun checkContinuousRule(data: DeviceData) {
        if (data.deviceId == "42") {
            val history = deviceHistory.computeIfAbsent(data.deviceId) { mutableListOf() }
            history.add(data)
            
            // Keep only last 10 records
            if (history.size > 10) {
                history.removeAt(0)
            }

            if (history.size == 10) {
                val allGreaterThan5 = history.all { it.fieldA > 5 }
                if (allGreaterThan5) {
                    println("Continuous Rule Triggered: Device ${data.deviceId} has fieldA > 5 for last 10 packets")
                }
            }
        }
    }
}