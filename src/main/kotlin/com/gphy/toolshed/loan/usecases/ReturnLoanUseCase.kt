package com.gphy.toolshed.loan.usecases

import com.gphy.toolshed.loan.domain.Loan
import com.gphy.toolshed.loan.domain.LoanAlreadyReturnedException
import com.gphy.toolshed.loan.domain.LoanId
import com.gphy.toolshed.loan.domain.LoanRepository
import com.gphy.toolshed.loan.domain.LoanStatus
import com.gphy.toolshed.loan.domain.getById
import com.gphy.toolshed.security.Permission
import com.gphy.toolshed.security.PermissionGuard
import org.springframework.stereotype.Component
import java.time.Clock

@Component
class ReturnLoanUseCase(
    private val permissionGuard: PermissionGuard,
    private val loanRepository: LoanRepository,
    private val clock: Clock,
) {
    fun execute(loanId: LoanId): Loan {
        permissionGuard.requiresPermission(Permission.LENDING_WRITE)

        val loan = loanRepository.getById(loanId)

        if (loan.status == LoanStatus.RETURNED) {
            throw LoanAlreadyReturnedException(loan.id)
        }

        val returnedLoan = loan.markReturned(clock)

        loanRepository.save(returnedLoan)

        return returnedLoan
    }
}
