package org.example.apidemo

import com.github.dockerjava.api.model.ExposedPort
import com.github.dockerjava.api.model.HostConfig
import com.github.dockerjava.api.model.Ports
import org.example.apidemo.market.infrastructure.persistence.BtcCandle1mEntity
import org.example.apidemo.market.infrastructure.persistence.BtcCandle1mRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.math.BigDecimal
import java.time.Instant

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
    properties = [
        "spring.autoconfigure.exclude=",
        "spring.docker.compose.enabled=false",
        "market.bitfinex.enabled=false"
    ]
)
class PostgresTestcontainersIntegrationTest {

    @Autowired
    private lateinit var repository: BtcCandle1mRepository

    @Test
    fun shouldPersistAndLoadCandleThroughRepository() {
        repository.deleteAll()
        val openTime = Instant.parse("2026-02-14T10:59:00Z")

        repository.save(
            BtcCandle1mEntity(
                openTime = openTime,
                openPrice = BigDecimal("100000.00"),
                highPrice = BigDecimal("100050.00"),
                lowPrice = BigDecimal("99950.00"),
                closePrice = BigDecimal("100010.00"),
                volume = BigDecimal("12.3456789000")
            )
        )

        val loaded = repository.findById(openTime).orElseThrow()
        assertBigDecimalEquals("100000.00", loaded.openPrice)
        assertBigDecimalEquals("100050.00", loaded.highPrice)
        assertBigDecimalEquals("99950.00", loaded.lowPrice)
        assertBigDecimalEquals("100010.00", loaded.closePrice)
        assertBigDecimalEquals("12.3456789000", loaded.volume)
        assertNotNull(loaded.createdAt)
        assertNotNull(loaded.updatedAt)
    }

    @Test
    fun shouldPrintPostgresConnectionInfo() {
        println("Testcontainers PostgreSQL JDBC URL: ${postgres.jdbcUrl}")
        println("Testcontainers PostgreSQL host: ${postgres.host}")
        println("Testcontainers PostgreSQL mappedPort(5432): ${postgres.getMappedPort(5432)}")
        println("Testcontainers PostgreSQL database: ${postgres.databaseName}")
        println("Testcontainers PostgreSQL username: ${postgres.username}")
        println("Testcontainers PostgreSQL password: ${postgres.password}")
    }

    private fun assertBigDecimalEquals(expected: String, actual: BigDecimal) {
        assertEquals(0, BigDecimal(expected).compareTo(actual))
    }

    companion object {
        @Container
        @JvmStatic
        val postgres: PostgreSQLContainer = PostgreSQLContainer("postgres:16-alpine")
            .withDatabaseName("apidemo")
            .withUsername("test")
            .withPassword("test")
            .withCreateContainerCmdModifier { cmd ->
                cmd.withHostConfig(
                    (cmd.hostConfig ?: HostConfig()).withPortBindings(
                        Ports(ExposedPort.tcp(5432), Ports.Binding.bindPort(55432))
                    )
                )
            }

        @DynamicPropertySource
        @JvmStatic
        fun registerDatasourceProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url") { postgres.jdbcUrl }
            registry.add("spring.datasource.username") { postgres.username }
            registry.add("spring.datasource.password") { postgres.password }
            registry.add("spring.datasource.driver-class-name") { postgres.driverClassName }
        }
    }
}
