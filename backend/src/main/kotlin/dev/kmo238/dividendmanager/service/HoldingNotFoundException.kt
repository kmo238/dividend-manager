package dev.kmo238.dividendmanager.service

class HoldingNotFoundException(val id: Long) : RuntimeException() {
    override val message: String
        get() = "保有銘柄が見つかりません: id=$id"
}