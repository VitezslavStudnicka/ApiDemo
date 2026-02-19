package org.example.apidemo.market.api.dto

import org.example.apidemo.market.domain.model.Candle
import java.math.BigDecimal
import java.time.Instant

data class PriceTickResponse(
    val source: String = "bitfinex",
    val symbol: String,
    val receivedAt: Instant,
    val bid: BigDecimal,
    val ask: BigDecimal,
    val lastPrice: BigDecimal,
    val volume: BigDecimal,
    val high: BigDecimal,
    val low: BigDecimal,
    val dailyChange: BigDecimal,
    val dailyChangeRelative: BigDecimal
)

data class CandleResponse(
    val source: String = "bitfinex",
    val symbol: String = "BTCUSD",
    val interval: String,
    val refreshedAt: Instant,
    val candles: List<Candle>
)
