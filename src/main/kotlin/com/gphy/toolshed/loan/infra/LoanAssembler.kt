package com.gphy.toolshed.loan.infra

import com.gphy.toolshed.loan.domain.Loan
import org.springframework.stereotype.Component

@Component
class LoanAssembler {
    fun assemble(model: LoanModel): Loan {
        return Loan(
            id = model.id,
            memberId = model.memberId,
            itemId = model.itemId,
            borrowedAt = model.borrowedAt,
            dueDate = model.dueDate,
            returnedAt = model.returnedAt,
            status = model.status,
        )
    }

    fun disassemble(loan: Loan): LoanModel {
        return LoanModel(
            id = loan.id,
            memberId = loan.memberId,
            itemId = loan.itemId,
            borrowedAt = loan.borrowedAt,
            dueDate = loan.dueDate,
            returnedAt = loan.returnedAt,
            status = loan.status,
            deletedAt = null,
        )
    }
}
