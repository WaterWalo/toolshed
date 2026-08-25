package com.gphy.toolshed.member.domain

import com.gphy.toolshed.lib.Id
import java.util.UUID

@ConsistentCopyVisibility
data class MemberId private constructor(private val value: String) : Id() {
    override fun toString(): String {
        return value
    }

    companion object {
        fun new(): MemberId {
            return MemberId(UUID.randomUUID().toString())
        }

        fun fromString(value: String): MemberId {
            return MemberId(value)
        }
    }
}
