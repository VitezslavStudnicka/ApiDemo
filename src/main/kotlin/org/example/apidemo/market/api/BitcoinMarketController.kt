package org.example.apidemo.market.api

import org.example.apidemo.market.api.dto.CandleResponse
import org.example.apidemo.market.api.dto.PriceTickResponse
import org.example.apidemo.market.application.MarketDataService
import org.example.apidemo.market.domain.model.CandleInterval
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/market/btc")
class BitcoinMarketController(
    private val marketDataService: MarketDataService
) {
    @GetMapping("/current")
    fun current(): PriceTickResponse {
        val tick = marketDataService.getCurrentTick()
            ?: throw ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "BTC ticker is not available yet"
            )
        return PriceTickResponse(
            symbol = tick.symbol,
            receivedAt = tick.receivedAt,
            bid = tick.bid,
            ask = tick.ask,
            lastPrice = tick.lastPrice,
            volume = tick.volume,
            high = tick.high,
            low = tick.low,
            dailyChange = tick.dailyChange,
            dailyChangeRelative = tick.dailyChangeRelative
        )
    }

    @GetMapping("/candles")
    fun candles(
        @RequestParam interval: String,
        @RequestParam(defaultValue = "100") limit: Int
    ): CandleResponse {
        val parsedInterval = CandleInterval.fromApiValue(interval)
            ?: throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Unsupported interval '$interval'. Supported: 1m, 5m, 15m"
            )
        return marketDataService.getCandles(parsedInterval, limit)
    }
}
