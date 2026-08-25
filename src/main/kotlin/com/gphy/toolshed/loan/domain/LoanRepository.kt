package com.gphy.toolshed.loan.domain

import com.gphy.toolshed.member.domain.MemberId

interface LoanRepository {
    fun findById(id: LoanId): Loan?

    fun findByMemberId(memberId: MemberId): List<Loan>

    fun save(loan: Loan)
}

fun LoanRepository.getById(id: LoanId): Loan {
    return findById(id) ?: throw LoanNotFoundException(id)
}
