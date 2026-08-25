package com.gphy.toolshed.loan.domain

import com.gphy.toolshed.lib.Id
import java.util.UUID

@ConsistentCopyVisibility
data class LoanId private constructor(private val value: String) : Id() {
    override fun toString(): String {
        return value
    }

    companion object {
        fun new(): LoanId {
            return LoanId(UUID.randomUUID().toString())
        }

        fun fromString(value: String): LoanId {
            return LoanId(value)
        }
    }
}
