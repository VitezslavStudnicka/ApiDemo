package org.example.apidemo

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@EnableScheduling
@SpringBootApplication
class ApiDemoApplication

fun main(args: Array<String>) {
    runApplication<ApiDemoApplication>(*args)
}
