package com.gphy.toolshed.loan.infra

import com.gphy.toolshed.lib.fixture.loanFixture
import com.gphy.toolshed.loan.domain.Loan
import com.gphy.toolshed.loan.domain.LoanId
import com.gphy.toolshed.loan.domain.LoanNotFoundException
import com.gphy.toolshed.loan.domain.getById
import com.gphy.toolshed.member.domain.MemberId
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant

internal class LoanInMemoryRepositoryTest {
    private val loanInMemoryRepository = LoanInMemoryRepository(LoanAssembler())

    @Test
    fun `when saving a loan, should read it back by id`() {
        loanInMemoryRepository.save(loanOf(LOAN_ID, MEMBER_ID))

        val loan = loanInMemoryRepository.getById(LOAN_ID)

        assertThat(loan.memberId.toString()).isEqualTo(MEMBER_ID.toString())
    }

    @Test
    fun `when listing the loans of a member, should return only that member's loans, oldest first`() {
        loanInMemoryRepository.save(loanOf(LOAN_ID, MEMBER_ID, LATER_BORROWED_AT))
        loanInMemoryRepository.save(loanOf(OTHER_LOAN_ID, MEMBER_ID, EARLIER_BORROWED_AT))
        loanInMemoryRepository.save(loanOf(THIRD_LOAN_ID, OTHER_MEMBER_ID))

        val loans = loanInMemoryRepository.findByMemberId(MEMBER_ID)

        assertThat(loans).hasSize(EXPECTED_MEMBER_LOAN_COUNT)
        assertThat(loans.first().id.toString()).isEqualTo(OTHER_LOAN_ID.toString())
        assertThat(loans.last().id.toString()).isEqualTo(LOAN_ID.toString())
    }

    @Test
    fun `given an unknown loan, when reading it by id, should throw`() {
        assertThrows<LoanNotFoundException> {
            loanInMemoryRepository.getById(LOAN_ID)
        }
    }

    companion object {
        private val LOAN_ID = LoanId.fromString("5b3f6e8c-9a1d-4f2b-8c7e-1d0a2b3c4d5e")
        private val OTHER_LOAN_ID = LoanId.fromString("7c4e5d6a-8b9c-4d1e-9f2a-3b4c5d6e7f80")
        private val THIRD_LOAN_ID = LoanId.fromString("00000000-1111-2222-3333-444444444444")

        private val MEMBER_ID = MemberId.fromString("11111111-2222-3333-4444-555555555555")
        private val OTHER_MEMBER_ID = MemberId.fromString("99999999-8888-7777-6666-555555555555")

        private val EARLIER_BORROWED_AT: Instant = Instant.parse("2026-02-02T10:00:00Z")
        private val LATER_BORROWED_AT: Instant = Instant.parse("2026-03-10T14:30:00Z")

        private const val EXPECTED_MEMBER_LOAN_COUNT = 2

        private fun loanOf(
            loanId: LoanId,
            memberId: MemberId,
            borrowedAt: Instant = LATER_BORROWED_AT,
        ): Loan {
            return loanFixture {
                withId(loanId)
                withMemberId(memberId)
                withBorrowedAt(borrowedAt)
            }
        }
    }
}
