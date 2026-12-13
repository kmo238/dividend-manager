package dev.kmo238.dividendmanager.api

data class HoldingResponse(
    val id: Long?,
    val code: String,
    val name: String,
    val shares: Int
)
