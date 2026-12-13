package dev.kmo238.dividendmanager.api

import dev.kmo238.dividendmanager.domain.Holding
import dev.kmo238.dividendmanager.repository.HoldingRepository
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("api/holdings")
class HoldingController(private val holdingRepository: HoldingRepository) {
    @GetMapping
    fun list(): List<HoldingResponse> = holdingRepository.findAll().map {
        HoldingResponse(it.id, it.code, it.name, it.shares)
    }

    @PostMapping
    fun create(@Valid @RequestBody request: HoldingCreateRequest): ResponseEntity<HoldingResponse> {

        if (holdingRepository.existsByCode(request.code)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build()
        }
        val holding = Holding().apply {
            code = request.code
            name = request.name
            shares = request.shares
        }
        val saved = holdingRepository.save(holding)
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(HoldingResponse(saved.id, saved.code, saved.name, saved.shares))
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody request: HoldingUpdateRequest
    ): ResponseEntity<HoldingResponse> {
        val holding: Holding = holdingRepository.findById(id)
            .orElse(null) ?: return ResponseEntity.notFound().build()
        if (holdingRepository.existsByCodeAndIdNot(request.code, id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build()
        }
        holding.code = request.code
        holding.name = request.name
        holding.shares = request.shares
        val saved = holdingRepository.save(holding)
        return ResponseEntity.ok(
            HoldingResponse(saved.id, saved.code, saved.name, saved.shares)
        )
    }
}