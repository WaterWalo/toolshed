package com.gphy.toolshed.loan.usecases

import com.gphy.toolshed.loan.domain.Loan
import com.gphy.toolshed.loan.domain.LoanId
import com.gphy.toolshed.loan.domain.LoanRepository
import com.gphy.toolshed.loan.domain.getById
import com.gphy.toolshed.security.Permission
import com.gphy.toolshed.security.PermissionGuard
import org.springframework.stereotype.Component

@Component
class GetLoanUseCase(
    private val permissionGuard: PermissionGuard,
    private val loanRepository: LoanRepository,
) {
    fun execute(loanId: LoanId): Loan {
        permissionGuard.requiresPermission(Permission.LENDING_READ)

        return loanRepository.getById(loanId)
    }
}
