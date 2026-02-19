package org.example.apidemo.market.application

import org.example.apidemo.market.api.dto.CandleResponse
import org.example.apidemo.market.domain.model.CandleInterval
import org.example.apidemo.market.domain.model.PriceTick

interface MarketDataService {
    fun getCurrentTick(): PriceTick?
    fun getCandles(interval: CandleInterval, limit: Int): CandleResponse
}
