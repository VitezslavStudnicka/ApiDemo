package org.example.apidemo.market.infrastructure.bitfinex

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.annotation.PostConstruct
import jakarta.annotation.PreDestroy
import org.example.apidemo.market.api.dto.CandleResponse
import org.example.apidemo.market.application.MarketDataService
import org.example.apidemo.market.domain.model.Candle
import org.example.apidemo.market.domain.model.CandleInterval
import org.example.apidemo.market.domain.model.PriceTick
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import java.math.BigDecimal
import java.net.URI
import java.net.http.HttpClient
import java.net.http.WebSocket
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

@Service
class BitfinexMarketDataService(
    private val objectMapper: ObjectMapper,
    @Value("\${market.bitfinex.enabled:true}") private val enabled: Boolean,
    @Value("\${market.bitfinex.ticker-log-dump-ms:5000}") private val tickerLogDumpMs: Long
) : MarketDataService {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val restClient = RestClient.builder()
        .baseUrl("https://api-pub.bitfinex.com/v2")
        .build()
    private val httpClient = HttpClient.newHttpClient()

    private val currentTick = AtomicReference<PriceTick?>()
    private val candles = ConcurrentHashMap<CandleInterval, List<Candle>>()
    private val refreshedAt = ConcurrentHashMap<CandleInterval, Instant>()
    private val tickerChannelId = AtomicInteger(-1)
    private val websocketRef = AtomicReference<WebSocket?>()
    private val tickLogBuffer = ConcurrentLinkedQueue<PriceTick>()

    @PostConstruct
    fun initialize() {
        if (!enabled) {
            logger.info("Bitfinex market data is disabled by configuration")
            return
        }
        refreshCandles()
        connectTickerWebSocket()
    }

    @Scheduled(fixedDelayString = "\${market.bitfinex.candles-refresh-ms:15000}")
    fun refreshCandles() {
        if (!enabled) {
            return
        }
        CandleInterval.entries.forEach { interval ->
            runCatching {
                fetchCandles(interval)
            }.onFailure { ex ->
                logger.warn("Failed to refresh {} candles: {}", interval.bitfinexCode, ex.message)
            }
        }
    }

    override fun getCurrentTick(): PriceTick? = currentTick.get()

    override fun getCandles(interval: CandleInterval, limit: Int): CandleResponse {
        val safeLimit = limit.coerceIn(1, 500)
        val snapshot = candles[interval].orEmpty().takeLast(safeLimit)
        return CandleResponse(
            interval = interval.bitfinexCode,
            refreshedAt = refreshedAt[interval] ?: Instant.EPOCH,
            candles = snapshot
        )
    }

    @Scheduled(fixedDelayString = "\${market.bitfinex.ticker-log-dump-ms:10000}")
    fun dumpTickerLogBatch() {
        if (!enabled || tickerLogDumpMs <= 0) {
            return
        }
        val batch = mutableListOf<PriceTick>()
        while (true) {
            val item = tickLogBuffer.poll() ?: break
            batch += item
        }
        if (batch.isEmpty()) {
            return
        }
        logger.info("Bitfinex BTC ticker updates in last {} ms: {}", tickerLogDumpMs, batch.size)
        batch.forEach { tick ->
            logger.info(
                "BTC tick ts={} bid={} ask={} last={} vol={} high={} low={} change={} changeRel={}",
                tick.receivedAt,
                tick.bid,
                tick.ask,
                tick.lastPrice,
                tick.volume,
                tick.high,
                tick.low,
                tick.dailyChange,
                tick.dailyChangeRelative
            )
        }
    }

    @PreDestroy
    fun shutdown() {
        websocketRef.getAndSet(null)?.sendClose(WebSocket.NORMAL_CLOSURE, "shutdown")
    }

    private fun fetchCandles(interval: CandleInterval) {
        val body = restClient.get()
            .uri { builder ->
                builder
                    .path("/candles/trade:${interval.bitfinexCode}:tBTCUSD/hist")
                    .queryParam("limit", 500)
                    .queryParam("sort", 1)
                    .build()
            }
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body(String::class.java)
            ?: return

        val parsed = objectMapper.readTree(body)
        if (!parsed.isArray) {
            return
        }

        val updated = parsed.mapNotNull { row ->
            rowToCandle(row)
        }
        candles[interval] = updated
        refreshedAt[interval] = Instant.now()
    }

    private fun connectTickerWebSocket() {
        runCatching {
            httpClient.newWebSocketBuilder()
                .buildAsync(URI.create("wss://api-pub.bitfinex.com/ws/2"), TickerListener())
                .join()
        }.onFailure { ex ->
            logger.warn("Failed to connect Bitfinex ticker websocket: {}", ex.message)
        }
    }

    private fun updateTick(payload: JsonNode) {
        if (!payload.isArray || payload.size() < 10) {
            return
        }
        val tick = PriceTick(
            symbol = "BTCUSD",
            bid = payload[0].decimalValue(),
            ask = payload[2].decimalValue(),
            lastPrice = payload[6].decimalValue(),
            volume = payload[7].decimalValue(),
            high = payload[8].decimalValue(),
            low = payload[9].decimalValue(),
            dailyChange = payload[4].decimalValue(),
            dailyChangeRelative = payload[5].decimalValue(),
            receivedAt = Instant.now()
        )
        currentTick.set(tick)
        tickLogBuffer.add(tick)
    }

    private fun rowToCandle(row: JsonNode): Candle? {
        if (!row.isArray || row.size() < 6) {
            return null
        }
        return Candle(
            timestamp = Instant.ofEpochMilli(row[0].longValue()),
            open = row[1].decimalValue(),
            close = row[2].decimalValue(),
            high = row[3].decimalValue(),
            low = row[4].decimalValue(),
            volume = row[5].decimalValue()
        )
    }

    private inner class TickerListener : WebSocket.Listener {
        override fun onOpen(webSocket: WebSocket) {
            websocketRef.set(webSocket)
            val subscribeMessage = """{"event":"subscribe","channel":"ticker","symbol":"tBTCUSD"}"""
            webSocket.sendText(subscribeMessage, true)
            webSocket.request(1)
        }

        override fun onText(webSocket: WebSocket, data: CharSequence, last: Boolean): CompletionStage<*> {
            if (!last) {
                webSocket.request(1)
                return CompletableFuture.completedFuture(null)
            }
            runCatching {
                val node = objectMapper.readTree(data.toString())
                if (node.isObject) {
                    if (node["event"]?.asText() == "subscribed" && node["channel"]?.asText() == "ticker") {
                        tickerChannelId.set(node["chanId"]?.asInt(-1) ?: -1)
                    }
                    return@runCatching
                }
                if (node.isArray && node.size() >= 2) {
                    val channelId = node[0].asInt(-1)
                    if (channelId != tickerChannelId.get()) {
                        return@runCatching
                    }
                    val value = node[1]
                    if (value.isArray) {
                        updateTick(value)
                    }
                }
            }.onFailure { ex ->
                logger.debug("Failed to parse ticker websocket message: {}", ex.message)
            }
            webSocket.request(1)
            return CompletableFuture.completedFuture(null)
        }

        override fun onError(webSocket: WebSocket, error: Throwable) {
            logger.warn("Bitfinex ticker websocket error: {}", error.message)
            reconnect()
        }

        override fun onClose(webSocket: WebSocket, statusCode: Int, reason: String): CompletionStage<*> {
            reconnect()
            return CompletableFuture.completedFuture(null)
        }

        private fun reconnect() {
            if (!enabled) {
                return
            }
            runCatching { Thread.sleep(2_000) }
            connectTickerWebSocket()
        }
    }
}
