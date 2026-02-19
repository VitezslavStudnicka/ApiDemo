package org.example.apidemo.market.domain.model

import java.math.BigDecimal
import java.time.Instant

enum class CandleInterval(val bitfinexCode: String) {
    M1("1m"),
    M5("5m"),
    M15("15m");

    companion object {
        fun fromApiValue(value: String): CandleInterval? {
            return entries.firstOrNull { it.bitfinexCode.equals(value, ignoreCase = true) }
        }
    }
}

data class PriceTick(
    val symbol: String,
    val bid: BigDecimal,
    val ask: BigDecimal,
    val lastPrice: BigDecimal,
    val volume: BigDecimal,
    val high: BigDecimal,
    val low: BigDecimal,
    val dailyChange: BigDecimal,
    val dailyChangeRelative: BigDecimal,
    val receivedAt: Instant
)

data class Candle(
    val timestamp: Instant,
    val open: BigDecimal,
    val close: BigDecimal,
    val high: BigDecimal,
    val low: BigDecimal,
    val volume: BigDecimal
)
