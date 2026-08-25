package com.gphy.toolshed.loan.api

import com.gphy.toolshed.item.domain.LoanableItemId
import com.gphy.toolshed.lib.fixture.loanFixture
import com.gphy.toolshed.loan.domain.LoanId
import com.gphy.toolshed.member.domain.MemberId
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate

internal class LoanMapperTest {
    private val loanMapper = LoanMapper()

    @Test
    fun `when mapping an outstanding loan, should expose every field`() {
        val loan =
            loanFixture {
                withId(LOAN_ID)
                withMemberId(MEMBER_ID)
                withItemId(ITEM_ID)
                withBorrowedAt(BORROWED_AT)
                withDueDate(DUE_DATE)
            }

        val response = loanMapper.toResponse(loan)

        assertThat(response.id).isEqualTo(LOAN_ID.toString())
        assertThat(response.memberId).isEqualTo(MEMBER_ID.toString())
        assertThat(response.itemId).isEqualTo(ITEM_ID.toString())
        assertThat(response.borrowedAt).isEqualTo(EXPECTED_BORROWED_AT)
        assertThat(response.dueDate).isEqualTo(EXPECTED_DUE_DATE)
        assertThat(response.returnedAt).isNull()
        assertThat(response.status).isEqualTo(EXPECTED_ACTIVE_STATUS)
    }

    @Test
    fun `when mapping a loan that came back, should expose the return date and status`() {
        val loan =
            loanFixture {
                withId(LOAN_ID)
                withDueDate(DUE_DATE)
                returned(RETURNED_AT)
            }

        val response = loanMapper.toResponse(loan)

        assertThat(response.returnedAt).isEqualTo(EXPECTED_RETURNED_AT)
        assertThat(response.status).isEqualTo(EXPECTED_RETURNED_STATUS)
    }

    @Test
    fun `when mapping several loans, should keep the incoming order`() {
        val firstLoan = loanFixture { withId(LOAN_ID) }
        val secondLoan = loanFixture { withId(OTHER_LOAN_ID) }

        val responses = loanMapper.toResponses(listOf(firstLoan, secondLoan))

        assertThat(responses).hasSize(EXPECTED_RESPONSE_COUNT)
        assertThat(responses.first().id).isEqualTo(LOAN_ID.toString())
        assertThat(responses.last().id).isEqualTo(OTHER_LOAN_ID.toString())
    }

    companion object {
        private val LOAN_ID = LoanId.fromString("5b3f6e8c-9a1d-4f2b-8c7e-1d0a2b3c4d5e")
        private val OTHER_LOAN_ID = LoanId.fromString("7c4e5d6a-8b9c-4d1e-9f2a-3b4c5d6e7f80")
        private val MEMBER_ID = MemberId.fromString("11111111-2222-3333-4444-555555555555")
        private val ITEM_ID = LoanableItemId.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee")

        private val BORROWED_AT: Instant = Instant.parse("2026-03-10T14:30:00Z")
        private val RETURNED_AT: Instant = Instant.parse("2026-03-18T09:05:00Z")
        private val DUE_DATE: LocalDate = LocalDate.parse("2026-03-24")

        private const val EXPECTED_BORROWED_AT = "2026-03-10T14:30:00Z"
        private const val EXPECTED_RETURNED_AT = "2026-03-18T09:05:00Z"
        private const val EXPECTED_DUE_DATE = "2026-03-24"
        private const val EXPECTED_ACTIVE_STATUS = "ACTIVE"
        private const val EXPECTED_RETURNED_STATUS = "RETURNED"
        private const val EXPECTED_RESPONSE_COUNT = 2
    }
}
