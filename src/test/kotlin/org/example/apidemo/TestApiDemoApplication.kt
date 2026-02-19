package org.example.apidemo

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
    fromApplication<ApiDemoApplication>().with(TestcontainersConfiguration::class).run(*args)
}
