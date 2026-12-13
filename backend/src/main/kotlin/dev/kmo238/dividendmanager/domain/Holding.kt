package dev.kmo238.dividendmanager.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

@Entity
class Holding {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Column(nullable = false, unique = true, length = 4)
    var code: String = ""

    @Column(nullable = false)
    var name: String = ""

    @Column(nullable = false)
    var shares: Int = 0
}