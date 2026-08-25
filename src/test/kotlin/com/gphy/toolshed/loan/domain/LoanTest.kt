package com.gphy.toolshed.loan.domain

import com.gphy.toolshed.item.domain.LoanableItemId
import com.gphy.toolshed.lib.fixture.clockFixture
import com.gphy.toolshed.lib.fixture.loanFixture
import com.gphy.toolshed.member.domain.MemberId
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.time.LocalDate

internal class LoanTest {
    @Test
    fun `when opening a loan, should be active and due fourteen days later`() {
        val clock = clockFixture { withInstant(NOW) }

        val loan = Loan.create(clock = clock, memberId = MEMBER_ID, itemId = ITEM_ID)

        assertThat(loan.borrowedAt).isEqualTo(NOW)
        assertThat(loan.dueDate).isEqualTo(EXPECTED_DUE_DATE)
        assertThat(loan.status).isEqualTo(LoanStatus.ACTIVE)
        assertThat(loan.returnedAt).isNull()
    }

    @Test
    fun `given a loan kept past its due date, when checking whether it is overdue, should be overdue`() {
        val loan = loanFixture { withDueDate(DUE_DATE) }

        assertThat(loan.isOverdueOn(DAY_AFTER_DUE_DATE)).isTrue()
    }

    @Test
    fun `given a loan still within its period, when checking whether it is overdue, should not be overdue`() {
        val loan = loanFixture { withDueDate(DUE_DATE) }

        assertThat(loan.isOverdueOn(DUE_DATE)).isFalse()
    }

    @Test
    fun `given a loan brought back after its due date, when checking whether it is overdue, should not be overdue`() {
        val loan =
            loanFixture {
                withBorrowedAt(NOW)
                withDueDate(DUE_DATE)
                returned(LATE_RETURN_INSTANT)
            }

        assertThat(loan.isOverdueOn(DAY_AFTER_DUE_DATE)).isFalse()
    }

    @Test
    fun `when marking a loan as brought back, should stamp the return time`() {
        val loan = loanFixture { withBorrowedAt(NOW) }
        val clock = clockFixture { withInstant(LATE_RETURN_INSTANT) }

        val returnedLoan = loan.markReturned(clock)

        assertThat(returnedLoan.returnedAt).isEqualTo(LATE_RETURN_INSTANT)
        assertThat(returnedLoan.status).isEqualTo(LoanStatus.RETURNED)
    }

    @Test
    fun `given a return time before the borrow time, when building a loan, should throw`() {
        assertThrows<IllegalArgumentException> {
            loanFixture {
                withBorrowedAt(NOW)
                returned(INSTANT_BEFORE_BORROWING)
            }
        }
    }

    companion object {
        private val MEMBER_ID = MemberId.fromString("11111111-2222-3333-4444-555555555555")
        private val ITEM_ID = LoanableItemId.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee")

        private val NOW: Instant = Instant.parse("2026-03-10T14:30:00Z")
        private val INSTANT_BEFORE_BORROWING: Instant = Instant.parse("2026-03-09T08:00:00Z")
        private val LATE_RETURN_INSTANT: Instant = Instant.parse("2026-03-30T12:00:00Z")

        private val EXPECTED_DUE_DATE: LocalDate = LocalDate.parse("2026-03-24")
        private val DUE_DATE: LocalDate = LocalDate.parse("2026-03-24")
        private val DAY_AFTER_DUE_DATE: LocalDate = LocalDate.parse("2026-03-25")
    }
}
