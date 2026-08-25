package com.gphy.toolshed.loan.domain

import com.gphy.toolshed.lib.DomainException

class LoanNotFoundException(
    loanId: LoanId,
) : DomainException(
        code = "LOAN_NOT_FOUND",
        message = "No loan found for id $loanId.",
    )
