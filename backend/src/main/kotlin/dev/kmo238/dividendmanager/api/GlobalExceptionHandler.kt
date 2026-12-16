package dev.kmo238.dividendmanager.api

import dev.kmo238.dividendmanager.service.DuplicateHoldingCodeException
import dev.kmo238.dividendmanager.service.HoldingNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(HoldingNotFoundException::class)
    fun handleHoldingNotFound(e: HoldingNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(e.message))
    }

    @ExceptionHandler(DuplicateHoldingCodeException::class)
    fun handleDuplicateHoldingCode(e: DuplicateHoldingCodeException): ResponseEntity<ErrorResponse>{
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ErrorResponse(e.message))
    }
}