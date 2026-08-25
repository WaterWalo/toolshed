package com.gphy.toolshed.loan.usecases

import com.gphy.toolshed.lib.fixture.clockFixture
import com.gphy.toolshed.lib.fixture.loanFixture
import com.gphy.toolshed.loan.domain.Loan
import com.gphy.toolshed.loan.domain.LoanAlreadyReturnedException
import com.gphy.toolshed.loan.domain.LoanId
import com.gphy.toolshed.loan.domain.LoanNotFoundException
import com.gphy.toolshed.loan.domain.LoanRepository
import com.gphy.toolshed.loan.domain.LoanStatus
import com.gphy.toolshed.security.Permission
import com.gphy.toolshed.security.PermissionGuard
import com.gphy.toolshed.security.UnauthorizedException
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Clock
import java.time.Instant
import java.time.LocalDate

internal class ReturnLoanUseCaseTest {
    private val permissionGuard: PermissionGuard = mockk(relaxed = true)
    private val loanRepository: LoanRepository = mockk()
    private val clock: Clock = clockFixture { withInstant(NOW) }

    private val returnLoanUseCase =
        ReturnLoanUseCase(
            permissionGuard = permissionGuard,
            loanRepository = loanRepository,
            clock = clock,
        )

    @BeforeEach
    fun setUp() {
        every { loanRepository.findById(LOAN_ID) } returns activeLoan()
        every { loanRepository.save(any()) } returns Unit
    }

    @Test
    fun `when a member brings an item back, should close the loan at the current time`() {
        val loan = returnLoanUseCase.execute(LOAN_ID)

        assertThat(loan.returnedAt).isEqualTo(NOW)
        assertThat(loan.status).isEqualTo(LoanStatus.RETURNED)

        verify {
            loanRepository.save(
                match { savedLoan ->
                    savedLoan.returnedAt == NOW && savedLoan.status == LoanStatus.RETURNED
                },
            )
        }
    }

    @Test
    fun `given a loan already brought back, when returning it again, should throw`() {
        every { loanRepository.findById(LOAN_ID) } returns alreadyReturnedLoan()

        assertThrows<LoanAlreadyReturnedException> {
            returnLoanUseCase.execute(LOAN_ID)
        }

        verify(exactly = 0) { loanRepository.save(any()) }
    }

    @Test
    fun `given an unknown loan, when returning an item, should throw`() {
        every { loanRepository.findById(UNKNOWN_LOAN_ID) } returns null

        assertThrows<LoanNotFoundException> {
            returnLoanUseCase.execute(UNKNOWN_LOAN_ID)
        }

        verify(exactly = 0) { loanRepository.save(any()) }
    }

    @Test
    fun `given no lending permission, when returning an item, should throw`() {
        every {
            permissionGuard.requiresPermission(Permission.LENDING_WRITE)
        } throws UnauthorizedException(Permission.LENDING_WRITE)

        assertThrows<UnauthorizedException> {
            returnLoanUseCase.execute(LOAN_ID)
        }

        verify(exactly = 0) { loanRepository.save(any()) }
    }

    companion object {
        private val LOAN_ID = LoanId.fromString("5b3f6e8c-9a1d-4f2b-8c7e-1d0a2b3c4d5e")
        private val UNKNOWN_LOAN_ID = LoanId.fromString("00000000-1111-2222-3333-444444444444")

        private val NOW: Instant = Instant.parse("2026-03-18T09:05:00Z")
        private val BORROWED_AT: Instant = Instant.parse("2026-03-10T14:30:00Z")
        private val DUE_DATE: LocalDate = LocalDate.parse("2026-03-24")
        private val EARLIER_RETURN_INSTANT: Instant = Instant.parse("2026-03-12T16:45:00Z")

        private fun activeLoan(): Loan {
            return loanFixture {
                withId(LOAN_ID)
                withBorrowedAt(BORROWED_AT)
                withDueDate(DUE_DATE)
            }
        }

        private fun alreadyReturnedLoan(): Loan {
            return loanFixture {
                withId(LOAN_ID)
                withBorrowedAt(BORROWED_AT)
                withDueDate(DUE_DATE)
                returned(EARLIER_RETURN_INSTANT)
            }
        }
    }
}
