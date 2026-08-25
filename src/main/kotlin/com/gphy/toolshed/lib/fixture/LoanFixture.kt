package com.gphy.toolshed.lib.fixture

import com.gphy.toolshed.item.domain.LoanableItemId
import com.gphy.toolshed.loan.domain.Loan
import com.gphy.toolshed.loan.domain.LoanId
import com.gphy.toolshed.loan.domain.LoanStatus
import com.gphy.toolshed.member.domain.MemberId
import java.time.Instant
import java.time.LocalDate

class LoanFixture : FixtureBuilder<Loan>() {
    private var id: LoanId = LoanId.new()
    private var memberId: MemberId = MemberId.new()
    private var itemId: LoanableItemId = LoanableItemId.new()
    private var borrowedAt: Instant = DEFAULT_BORROWED_AT
    private var dueDate: LocalDate = DEFAULT_DUE_DATE
    private var returnedAt: Instant? = null
    private var status: LoanStatus = LoanStatus.ACTIVE

    fun withId(id: LoanId): LoanFixture {
        this.id = id

        return this
    }

    fun withMemberId(memberId: MemberId): LoanFixture {
        this.memberId = memberId

        return this
    }

    fun withItemId(itemId: LoanableItemId): LoanFixture {
        this.itemId = itemId

        return this
    }

    fun withBorrowedAt(borrowedAt: Instant): LoanFixture {
        this.borrowedAt = borrowedAt

        return this
    }

    fun withDueDate(dueDate: LocalDate): LoanFixture {
        this.dueDate = dueDate

        return this
    }

    fun returned(returnedAt: Instant): LoanFixture {
        this.returnedAt = returnedAt
        this.status = LoanStatus.RETURNED

        return this
    }

    override fun build(): Loan {
        return Loan(
            id = id,
            memberId = memberId,
            itemId = itemId,
            borrowedAt = borrowedAt,
            dueDate = dueDate,
            returnedAt = returnedAt,
            status = status,
        )
    }

    companion object {
        val DEFAULT_BORROWED_AT: Instant = Instant.parse("2026-03-10T14:30:00Z")
        val DEFAULT_DUE_DATE: LocalDate = LocalDate.parse("2026-03-24")
    }
}

fun loanFixture(): Loan {
    return LoanFixture().build()
}

fun loanFixture(init: LoanFixture.() -> Unit): Loan {
    val fixture = LoanFixture()
    fixture.init()

    return fixture.build()
}
