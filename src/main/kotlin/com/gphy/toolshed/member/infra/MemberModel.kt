package com.gphy.toolshed.member.infra

import com.gphy.toolshed.member.domain.MemberId
import java.time.Instant

data class MemberModel(
    val id: MemberId,
    val fullName: String,
    val email: String,
    val deletedAt: Instant?,
)
