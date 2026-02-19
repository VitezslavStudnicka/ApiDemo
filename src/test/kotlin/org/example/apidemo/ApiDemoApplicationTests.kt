package org.example.apidemo

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest(
    properties = [
        "market.bitfinex.enabled=false"
    ]
)
class ApiDemoApplicationTests {

    @Test
    fun contextLoads() {
    }

}
