package com.gphy.toolshed.loan.usecases

import com.gphy.toolshed.item.domain.LoanableItemId
import com.gphy.toolshed.item.domain.LoanableItemRepository
import com.gphy.toolshed.item.domain.getById
import com.gphy.toolshed.loan.domain.Loan
import com.gphy.toolshed.loan.domain.LoanRepository
import com.gphy.toolshed.loan.domain.MemberHasOverdueLoanException
import com.gphy.toolshed.member.domain.MemberId
import com.gphy.toolshed.member.domain.MemberRepository
import com.gphy.toolshed.member.domain.getById
import com.gphy.toolshed.security.Permission
import com.gphy.toolshed.security.PermissionGuard
import org.springframework.stereotype.Component
import java.time.Clock
import java.time.LocalDate

@Component
class CreateLoanUseCase(
    private val permissionGuard: PermissionGuard,
    private val memberRepository: MemberRepository,
    private val loanableItemRepository: LoanableItemRepository,
    private val loanRepository: LoanRepository,
    private val clock: Clock,
) {
    fun execute(
        memberId: MemberId,
        itemId: LoanableItemId,
    ): Loan {
        permissionGuard.requiresPermission(Permission.LENDING_WRITE)

        val member = memberRepository.getById(memberId)
        loanableItemRepository.getById(itemId)

        val today = LocalDate.now(clock)
        val existingLoans = loanRepository.findByMemberId(member.id)

        if (existingLoans.any { loan -> loan.isOverdueOn(today) }) {
            throw MemberHasOverdueLoanException(member.id)
        }

        val loan = Loan.create(clock = clock, memberId = member.id, itemId = itemId)

        loanRepository.save(loan)

        return loan
    }
}
