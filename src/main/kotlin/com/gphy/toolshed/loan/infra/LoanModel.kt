package com.gphy.toolshed.loan.infra

import com.gphy.toolshed.item.domain.LoanableItemId
import com.gphy.toolshed.loan.domain.LoanId
import com.gphy.toolshed.loan.domain.LoanStatus
import com.gphy.toolshed.member.domain.MemberId
import java.time.Instant
import java.time.LocalDate

data class LoanModel(
    val id: LoanId,
    val memberId: MemberId,
    val itemId: LoanableItemId,
    val borrowedAt: Instant,
    val dueDate: LocalDate,
    val returnedAt: Instant?,
    val status: LoanStatus,
    val deletedAt: Instant?,
)
