package com.gphy.toolshed.loan.domain

import com.gphy.toolshed.lib.DomainException

class LoanAlreadyReturnedException(
    loanId: LoanId,
) : DomainException(
        code = "LOAN_ALREADY_RETURNED",
        message = "Loan $loanId has already been returned.",
    )
