package com.example.datasimulator

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class DataSimulatorApplication

fun main(args: Array<String>) {
    runApplication<DataSimulatorApplication>(*args)
}