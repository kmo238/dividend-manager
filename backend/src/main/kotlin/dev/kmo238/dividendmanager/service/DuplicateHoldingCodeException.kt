package dev.kmo238.dividendmanager.service

class DuplicateHoldingCodeException(val code: String) :
    RuntimeException() {
    override val message: String
        get() = "銘柄コードがすでに登録されています: code=$code"
}