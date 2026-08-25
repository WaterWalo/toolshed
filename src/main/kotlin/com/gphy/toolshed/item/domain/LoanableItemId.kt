package com.gphy.toolshed.item.domain

import com.gphy.toolshed.lib.Id
import java.util.UUID

@ConsistentCopyVisibility
data class LoanableItemId private constructor(private val value: String) : Id() {
    override fun toString(): String {
        return value
    }

    companion object {
        fun new(): LoanableItemId {
            return LoanableItemId(UUID.randomUUID().toString())
        }

        fun fromString(value: String): LoanableItemId {
            return LoanableItemId(value)
        }
    }
}
