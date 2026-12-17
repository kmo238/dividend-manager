package dev.kmo238.dividendmanager.api

import dev.kmo238.dividendmanager.domain.Holding
import dev.kmo238.dividendmanager.service.HoldingService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/holdings")
class HoldingController(private val holdingService: HoldingService) {
    @GetMapping
    fun list(): List<HoldingResponse> = holdingService.list().map {
        it.toResponse()
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): HoldingResponse = holdingService.get(id).toResponse()

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: HoldingCreateRequest): HoldingResponse =
        holdingService.create(request.code, request.name, request.shares).toResponse()

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody request: HoldingUpdateRequest
    ): HoldingResponse = holdingService.update(id, request.code, request.name, request.shares).toResponse()

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) {
        holdingService.delete(id)
    }

    private fun Holding.toResponse(): HoldingResponse =
        HoldingResponse(id, code, name, shares)
}