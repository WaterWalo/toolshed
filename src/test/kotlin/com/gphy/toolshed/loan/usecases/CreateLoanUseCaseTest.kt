package com.gphy.toolshed.loan.usecases

import com.gphy.toolshed.item.domain.LoanableItemId
import com.gphy.toolshed.item.domain.LoanableItemRepository
import com.gphy.toolshed.lib.fixture.clockFixture
import com.gphy.toolshed.lib.fixture.loanFixture
import com.gphy.toolshed.lib.fixture.loanableItemFixture
import com.gphy.toolshed.lib.fixture.memberFixture
import com.gphy.toolshed.loan.domain.Loan
import com.gphy.toolshed.loan.domain.LoanRepository
import com.gphy.toolshed.loan.domain.LoanStatus
import com.gphy.toolshed.loan.domain.MemberHasOverdueLoanException
import com.gphy.toolshed.member.domain.MemberId
import com.gphy.toolshed.member.domain.MemberNotFoundException
import com.gphy.toolshed.member.domain.MemberRepository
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

internal class CreateLoanUseCaseTest {
    private val permissionGuard: PermissionGuard = mockk(relaxed = true)
    private val memberRepository: MemberRepository = mockk()
    private val loanableItemRepository: LoanableItemRepository = mockk()
    private val loanRepository: LoanRepository = mockk()
    private val clock: Clock = clockFixture { withInstant(NOW) }

    private val createLoanUseCase =
        CreateLoanUseCase(
            permissionGuard = permissionGuard,
            memberRepository = memberRepository,
            loanableItemRepository = loanableItemRepository,
            loanRepository = loanRepository,
            clock = clock,
        )

    @BeforeEach
    fun setUp() {
        every { memberRepository.findById(MEMBER_ID) } returns memberFixture { withId(MEMBER_ID) }
        every { loanableItemRepository.findById(ITEM_ID) } returns loanableItemFixture { withId(ITEM_ID) }
        every { loanRepository.findByMemberId(MEMBER_ID) } returns emptyList()
        every { loanRepository.save(any()) } returns Unit
    }

    @Test
    fun `when lending an item to a member, should record an active loan due in two weeks`() {
        val loan = createLoanUseCase.execute(memberId = MEMBER_ID, itemId = ITEM_ID)

        assertThat(loan.memberId.toString()).isEqualTo(MEMBER_ID.toString())
        assertThat(loan.itemId.toString()).isEqualTo(ITEM_ID.toString())
        assertThat(loan.dueDate).isEqualTo(EXPECTED_DUE_DATE)
        assertThat(loan.returnedAt).isNull()

        verify {
            loanRepository.save(
                match { savedLoan ->
                    savedLoan.dueDate == EXPECTED_DUE_DATE &&
                        savedLoan.borrowedAt == NOW &&
                        savedLoan.status == LoanStatus.ACTIVE
                },
            )
        }
    }

    @Test
    fun `given a member holding an overdue loan, when lending another item, should refuse the loan`() {
        every { loanRepository.findByMemberId(MEMBER_ID) } returns listOf(overdueLoan())

        assertThrows<MemberHasOverdueLoanException> {
            createLoanUseCase.execute(memberId = MEMBER_ID, itemId = ITEM_ID)
        }

        verify(exactly = 0) { loanRepository.save(any()) }
    }

    @Test
    fun `given a member whose past loans all came back on time, when lending an item, should allow the loan`() {
        every { loanRepository.findByMemberId(MEMBER_ID) } returns listOf(loanReturnedLate())

        createLoanUseCase.execute(memberId = MEMBER_ID, itemId = ITEM_ID)

        verify { loanRepository.save(match { savedLoan -> savedLoan.status == LoanStatus.ACTIVE }) }
    }

    @Test
    fun `given no lending permission, when lending an item, should throw`() {
        every {
            permissionGuard.requiresPermission(Permission.LENDING_WRITE)
        } throws UnauthorizedException(Permission.LENDING_WRITE)

        assertThrows<UnauthorizedException> {
            createLoanUseCase.execute(memberId = MEMBER_ID, itemId = ITEM_ID)
        }

        verify(exactly = 0) { loanRepository.save(any()) }
    }

    @Test
    fun `given an unknown member, when lending an item, should throw`() {
        every { memberRepository.findById(UNKNOWN_MEMBER_ID) } returns null

        assertThrows<MemberNotFoundException> {
            createLoanUseCase.execute(memberId = UNKNOWN_MEMBER_ID, itemId = ITEM_ID)
        }

        verify(exactly = 0) { loanRepository.save(any()) }
    }

    companion object {
        private val MEMBER_ID = MemberId.fromString("11111111-2222-3333-4444-555555555555")
        private val UNKNOWN_MEMBER_ID = MemberId.fromString("99999999-8888-7777-6666-555555555555")
        private val ITEM_ID = LoanableItemId.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee")

        private val NOW: Instant = Instant.parse("2026-03-10T14:30:00Z")
        private val EXPECTED_DUE_DATE: LocalDate = LocalDate.parse("2026-03-24")
        private val PAST_BORROWED_AT: Instant = Instant.parse("2026-01-18T09:00:00Z")
        private val PAST_DUE_DATE: LocalDate = LocalDate.parse("2026-02-01")
        private val LATE_RETURN_INSTANT: Instant = Instant.parse("2026-02-20T12:00:00Z")

        private fun overdueLoan(): Loan {
            return loanFixture {
                withMemberId(MEMBER_ID)
                withBorrowedAt(PAST_BORROWED_AT)
                withDueDate(PAST_DUE_DATE)
            }
        }

        private fun loanReturnedLate(): Loan {
            return loanFixture {
                withMemberId(MEMBER_ID)
                withBorrowedAt(PAST_BORROWED_AT)
                withDueDate(PAST_DUE_DATE)
                returned(LATE_RETURN_INSTANT)
            }
        }
    }
}
