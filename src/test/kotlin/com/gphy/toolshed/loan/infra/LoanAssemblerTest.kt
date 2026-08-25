package com.gphy.toolshed.loan.infra

import com.gphy.toolshed.item.domain.LoanableItemId
import com.gphy.toolshed.lib.fixture.loanFixture
import com.gphy.toolshed.loan.domain.LoanId
import com.gphy.toolshed.loan.domain.LoanStatus
import com.gphy.toolshed.member.domain.MemberId
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate

internal class LoanAssemblerTest {
    private val loanAssembler = LoanAssembler()

    @Test
    fun `when disassembling a loan, should produce a row without a deletion date`() {
        val loan =
            loanFixture {
                withId(LOAN_ID)
                withMemberId(MEMBER_ID)
                withItemId(ITEM_ID)
                withBorrowedAt(BORROWED_AT)
                withDueDate(DUE_DATE)
            }

        val model = loanAssembler.disassemble(loan)

        assertThat(model.id.toString()).isEqualTo(LOAN_ID.toString())
        assertThat(model.memberId.toString()).isEqualTo(MEMBER_ID.toString())
        assertThat(model.itemId.toString()).isEqualTo(ITEM_ID.toString())
        assertThat(model.status).isEqualTo(LoanStatus.ACTIVE)
        assertThat(model.deletedAt).isNull()
    }

    @Test
    fun `when assembling a row, should rebuild the same loan`() {
        val loan =
            loanFixture {
                withId(LOAN_ID)
                withMemberId(MEMBER_ID)
                withItemId(ITEM_ID)
                withBorrowedAt(BORROWED_AT)
                withDueDate(DUE_DATE)
                returned(RETURNED_AT)
            }

        val rebuiltLoan = loanAssembler.assemble(loanAssembler.disassemble(loan))

        assertThat(rebuiltLoan).isEqualTo(loan)
    }

    companion object {
        private val LOAN_ID = LoanId.fromString("5b3f6e8c-9a1d-4f2b-8c7e-1d0a2b3c4d5e")
        private val MEMBER_ID = MemberId.fromString("11111111-2222-3333-4444-555555555555")
        private val ITEM_ID = LoanableItemId.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee")

        private val BORROWED_AT: Instant = Instant.parse("2026-03-10T14:30:00Z")
        private val RETURNED_AT: Instant = Instant.parse("2026-03-18T09:05:00Z")
        private val DUE_DATE: LocalDate = LocalDate.parse("2026-03-24")
    }
}
