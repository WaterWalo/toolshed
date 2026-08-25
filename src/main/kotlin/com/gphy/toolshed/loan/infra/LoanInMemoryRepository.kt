package com.gphy.toolshed.loan.infra

import com.gphy.toolshed.loan.domain.Loan
import com.gphy.toolshed.loan.domain.LoanId
import com.gphy.toolshed.loan.domain.LoanRepository
import com.gphy.toolshed.member.domain.MemberId
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

@Component
class LoanInMemoryRepository(
    private val loanAssembler: LoanAssembler,
) : LoanRepository {
    private val rows = ConcurrentHashMap<LoanId, LoanModel>()

    override fun findById(id: LoanId): Loan? {
        val model = rows[id] ?: return null

        if (model.deletedAt != null) {
            return null
        }

        return loanAssembler.assemble(model)
    }

    override fun findByMemberId(memberId: MemberId): List<Loan> {
        return rows.values
            .filter { model -> model.deletedAt == null }
            .filter { model -> model.memberId == memberId }
            .sortedBy { model -> model.borrowedAt }
            .map { model -> loanAssembler.assemble(model) }
    }

    override fun save(loan: Loan) {
        rows[loan.id] = loanAssembler.disassemble(loan)
    }
}
