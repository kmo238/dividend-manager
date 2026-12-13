package dev.kmo238.dividendmanager.api

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Positive

data class HoldingUpdateRequest(
    @field:Pattern(regexp = "^\\d{4}$", message = "codeは4桁の数字")
    val code: String,

    @field:NotBlank
    val name: String,

    @field:Positive
    val shares: Int
)
