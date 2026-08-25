package com.gphy.toolshed.loan.usecases

import com.gphy.toolshed.loan.domain.Loan
import com.gphy.toolshed.loan.domain.LoanRepository
import com.gphy.toolshed.member.domain.MemberId
import com.gphy.toolshed.member.domain.MemberRepository
import com.gphy.toolshed.member.domain.getById
import com.gphy.toolshed.security.Permission
import com.gphy.toolshed.security.PermissionGuard
import org.springframework.stereotype.Component

@Component
class ListMemberLoansUseCase(
    private val permissionGuard: PermissionGuard,
    private val memberRepository: MemberRepository,
    private val loanRepository: LoanRepository,
) {
    fun execute(memberId: MemberId): List<Loan> {
        permissionGuard.requiresPermission(Permission.LENDING_READ)

        val member = memberRepository.getById(memberId)

        return loanRepository.findByMemberId(member.id)
    }
}
