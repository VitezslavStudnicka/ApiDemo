package org.example.apidemo.market.infrastructure.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant

interface BtcCandle1mRepository : JpaRepository<BtcCandle1mEntity, Instant>
