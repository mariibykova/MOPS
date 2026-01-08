package com.example.iotcontroller

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class IotControllerApplication

fun main(args: Array<String>) {
    runApplication<IotControllerApplication>(*args)
}