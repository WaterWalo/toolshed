package com.gphy.toolshed.loan.domain

import com.gphy.toolshed.item.domain.LoanableItemId
import com.gphy.toolshed.member.domain.MemberId
import java.time.Clock
import java.time.Instant
import java.time.LocalDate

data class Loan(
    val id: LoanId,
    val memberId: MemberId,
    val itemId: LoanableItemId,
    val borrowedAt: Instant,
    val dueDate: LocalDate,
    val returnedAt: Instant?,
    val status: LoanStatus,
) {
    init {
        require(returnedAt == null || !returnedAt.isBefore(borrowedAt)) {
            "A loan cannot be returned before it was borrowed."
        }

        require((status == LoanStatus.RETURNED) == (returnedAt != null)) {
            "A returned loan must carry a return date, and only a returned loan may carry one."
        }
    }

    fun isOverdueOn(date: LocalDate): Boolean {
        if (status == LoanStatus.RETURNED) {
            return false
        }

        return date.isAfter(dueDate)
    }

    fun markReturned(clock: Clock): Loan {
        return copy(
            returnedAt = Instant.now(clock),
            status = LoanStatus.RETURNED,
        )
    }

    companion object {
        const val LOAN_PERIOD_IN_DAYS = 14L

        fun create(
            clock: Clock,
            memberId: MemberId,
            itemId: LoanableItemId,
        ): Loan {
            val borrowedAt = Instant.now(clock)
            val dueDate = LocalDate.now(clock).plusDays(LOAN_PERIOD_IN_DAYS)

            return Loan(
                id = LoanId.new(),
                memberId = memberId,
                itemId = itemId,
                borrowedAt = borrowedAt,
                dueDate = dueDate,
                returnedAt = null,
                status = LoanStatus.ACTIVE,
            )
        }
    }
}
