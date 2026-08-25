package com.gphy.toolshed.loan.api

import com.gphy.toolshed.loan.domain.Loan
import org.springframework.stereotype.Component

data class LoanResponse(
    val id: String,
    val memberId: String,
    val itemId: String,
    val borrowedAt: String,
    val dueDate: String,
    val returnedAt: String?,
    val status: String,
)

@Component
class LoanMapper {
    fun toResponse(loan: Loan): LoanResponse {
        return LoanResponse(
            id = loan.id.toString(),
            memberId = loan.memberId.toString(),
            itemId = loan.itemId.toString(),
            borrowedAt = loan.borrowedAt.toString(),
            dueDate = loan.dueDate.toString(),
            returnedAt = loan.returnedAt?.toString(),
            status = loan.status.name,
        )
    }

    fun toResponses(loans: List<Loan>): List<LoanResponse> {
        return loans.map { loan -> toResponse(loan) }
    }
}
