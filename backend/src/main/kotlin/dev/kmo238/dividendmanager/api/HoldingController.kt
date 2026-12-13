package dev.kmo238.dividendmanager.api

import dev.kmo238.dividendmanager.repository.HoldingRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("api/holdings")
class HoldingController(private val holdingRepository: HoldingRepository) {
    @GetMapping
    fun list(): List<HoldingResponse> = holdingRepository.findAll().map {
        HoldingResponse(it.id, it.code, it.name, it.shares)
    }
}