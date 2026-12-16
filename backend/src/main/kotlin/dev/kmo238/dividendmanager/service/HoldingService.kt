package dev.kmo238.dividendmanager.service

import dev.kmo238.dividendmanager.domain.Holding
import dev.kmo238.dividendmanager.repository.HoldingRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class HoldingService(private val holdingRepository: HoldingRepository) {

    fun list(): List<Holding> = holdingRepository.findAll()

    fun get(id: Long): Holding = holdingRepository.findByIdOrNull(id) ?: throw HoldingNotFoundException(id)

    @Transactional
    fun create(code: String, name: String, shares: Int): Holding {
        if (holdingRepository.existsByCode(code)) {
            throw DuplicateHoldingCodeException(code)
        }
        val holding = Holding().apply {
            this.code = code
            this.name = name
            this.shares = shares
        }
        return holdingRepository.save(holding)
    }

    @Transactional
    fun update(id: Long, code: String, name: String, shares: Int): Holding {
        val holding = get(id)
        if (holdingRepository.existsByCodeAndIdNot(code, id)) {
            throw DuplicateHoldingCodeException(code)
        }
        holding.code = code
        holding.name = name
        holding.shares = shares
        return holdingRepository.save(holding)
    }

    @Transactional
    fun delete(id: Long) {
        val holding = get(id)
        holdingRepository.delete(holding)
    }
}