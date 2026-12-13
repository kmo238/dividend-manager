package dev.kmo238.dividendmanager.repository

import dev.kmo238.dividendmanager.domain.Holding
import org.springframework.data.jpa.repository.JpaRepository

interface HoldingRepository : JpaRepository<Holding, Long> {
    fun existsByCode(code: String): Boolean
    fun existsByCodeAndIdNot(code: String, id: Long): Boolean
}