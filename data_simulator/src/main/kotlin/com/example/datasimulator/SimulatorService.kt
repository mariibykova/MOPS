package com.example.datasimulator

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import java.time.Instant
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

@Service
class SimulatorService(
    @Value("\${CONTROLLER_URL:http://localhost:8000}")
    private val controllerUrl: String,
    @Value("\${DEVICE_COUNT:100}")
    private val deviceCount: Int
) {

    private val log = LoggerFactory.getLogger(SimulatorService::class.java)

    private val webClient = WebClient.create()

    private val sentOk = AtomicLong(0)
    private val sentErr = AtomicLong(0)
    private val generated = AtomicLong(0)

    @Scheduled(fixedRateString = "\${MESSAGE_FREQUENCY_MS:1000}")
    fun generateData() {
        generated.addAndGet(deviceCount.toLong())

        for (i in 1..deviceCount) {
            val deviceId = when (i) {
                42 -> "42"
                7 -> "error_device"
                else -> "device-$i"
            }
            val fieldA = Random.nextDouble(0.0, 10.0)
            val data = DeviceData(
                deviceId = deviceId,
                fieldA = fieldA,
                timestamp = Instant.now().toEpochMilli()
            )

            sendData(data)
        }
    }

    /**
     * Periodic log to confirm that generation/sending is happening.
     * This avoids spamming logs for every single device.
     */
    @Scheduled(fixedRate = 10_000)
    fun reportStats() {
        val ok = sentOk.getAndSet(0)
        val err = sentErr.getAndSet(0)
        val gen = generated.getAndSet(0)

        log.info(
            "simulator stats: generated={}, sent_ok={}, sent_error={}, controllerUrl={}",
            gen,
            ok,
            err,
            controllerUrl
        )
    }

    private fun sendData(data: DeviceData) {
        webClient.post()
            .uri("$controllerUrl/data")
            .bodyValue(data)
            .retrieve()
            .bodyToMono(String::class.java)
            .subscribe(
                { sentOk.incrementAndGet() },
                { error ->
                    sentErr.incrementAndGet()
                    log.warn(
                        "Error sending data for device {}: {}",
                        data.deviceId,
                        error.message
                    )
                }
            )
    }
}