package org.example.apidemo.market.infrastructure.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "btc_candles_1m", schema = "market")
class BtcCandle1mEntity(
    @Id
    @Column(name = "open_time", nullable = false)
    var openTime: Instant = Instant.EPOCH,

    @Column(name = "open_price", nullable = false, precision = 20, scale = 8)
    var openPrice: BigDecimal = BigDecimal.ZERO,

    @Column(name = "high_price", nullable = false, precision = 20, scale = 8)
    var highPrice: BigDecimal = BigDecimal.ZERO,

    @Column(name = "low_price", nullable = false, precision = 20, scale = 8)
    var lowPrice: BigDecimal = BigDecimal.ZERO,

    @Column(name = "close_price", nullable = false, precision = 20, scale = 8)
    var closePrice: BigDecimal = BigDecimal.ZERO,

    @Column(name = "volume", nullable = false, precision = 28, scale = 10)
    var volume: BigDecimal = BigDecimal.ZERO,

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    var createdAt: Instant? = null,

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    var updatedAt: Instant? = null
)
