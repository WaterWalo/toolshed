package com.gphy.toolshed.loan.usecases

import com.gphy.toolshed.item.domain.LoanableItemId
import com.gphy.toolshed.lib.fixture.loanFixture
import com.gphy.toolshed.lib.fixture.memberFixture
import com.gphy.toolshed.loan.domain.Loan
import com.gphy.toolshed.loan.domain.LoanId
import com.gphy.toolshed.loan.domain.LoanRepository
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

internal class ListMemberLoansUseCaseTest {
    private val permissionGuard: PermissionGuard = mockk(relaxed = true)
    private val memberRepository: MemberRepository = mockk()
    private val loanRepository: LoanRepository = mockk()

    private val listMemberLoansUseCase =
        ListMemberLoansUseCase(
            permissionGuard = permissionGuard,
            memberRepository = memberRepository,
            loanRepository = loanRepository,
        )

    @BeforeEach
    fun setUp() {
        every { memberRepository.findById(MEMBER_ID) } returns memberFixture { withId(MEMBER_ID) }
        every { loanRepository.findByMemberId(MEMBER_ID) } returns listOf(firstLoan(), secondLoan())
    }

    @Test
    fun `when listing the loans of a member, should return every loan on that member's card`() {
        val loans = listMemberLoansUseCase.execute(MEMBER_ID)

        assertThat(loans).hasSize(EXPECTED_LOAN_COUNT)
        assertThat(loans.first().id.toString()).isEqualTo(FIRST_LOAN_ID.toString())
        assertThat(loans.last().id.toString()).isEqualTo(SECOND_LOAN_ID.toString())
    }

    @Test
    fun `given a member who never borrowed anything, when listing the loans, should return nothing`() {
        every { loanRepository.findByMemberId(MEMBER_ID) } returns emptyList()

        val loans = listMemberLoansUseCase.execute(MEMBER_ID)

        assertThat(loans).isEmpty()
    }

    @Test
    fun `given an unknown member, when listing the loans, should throw`() {
        every { memberRepository.findById(UNKNOWN_MEMBER_ID) } returns null

        assertThrows<MemberNotFoundException> {
            listMemberLoansUseCase.execute(UNKNOWN_MEMBER_ID)
        }

        verify(exactly = 0) { loanRepository.findByMemberId(any()) }
    }

    @Test
    fun `given no lending permission, when listing the loans, should throw`() {
        every {
            permissionGuard.requiresPermission(Permission.LENDING_READ)
        } throws UnauthorizedException(Permission.LENDING_READ)

        assertThrows<UnauthorizedException> {
            listMemberLoansUseCase.execute(MEMBER_ID)
        }

        verify(exactly = 0) { loanRepository.findByMemberId(any()) }
    }

    companion object {
        private val MEMBER_ID = MemberId.fromString("11111111-2222-3333-4444-555555555555")
        private val UNKNOWN_MEMBER_ID = MemberId.fromString("99999999-8888-7777-6666-555555555555")

        private val FIRST_LOAN_ID = LoanId.fromString("5b3f6e8c-9a1d-4f2b-8c7e-1d0a2b3c4d5e")
        private val SECOND_LOAN_ID = LoanId.fromString("7c4e5d6a-8b9c-4d1e-9f2a-3b4c5d6e7f80")

        private val DRILL_ID = LoanableItemId.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee")
        private val LADDER_ID = LoanableItemId.fromString("bbbbbbbb-cccc-dddd-eeee-ffffffffffff")

        private const val EXPECTED_LOAN_COUNT = 2

        private fun firstLoan(): Loan {
            return loanFixture {
                withId(FIRST_LOAN_ID)
                withMemberId(MEMBER_ID)
                withItemId(DRILL_ID)
            }
        }

        private fun secondLoan(): Loan {
            return loanFixture {
                withId(SECOND_LOAN_ID)
                withMemberId(MEMBER_ID)
                withItemId(LADDER_ID)
            }
        }
    }
}
