package com.gphy.toolshed.loan.api

import com.gphy.toolshed.item.domain.LoanableItemId
import com.gphy.toolshed.loan.domain.LoanId
import com.gphy.toolshed.loan.usecases.CreateLoanUseCase
import com.gphy.toolshed.loan.usecases.GetLoanUseCase
import com.gphy.toolshed.loan.usecases.ListMemberLoansUseCase
import com.gphy.toolshed.loan.usecases.ReturnLoanUseCase
import com.gphy.toolshed.member.domain.MemberId
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class CreateLoanRequest(
    val memberId: String,
    val itemId: String,
)

@RestController
@RequestMapping
class LoanController(
    private val createLoanUseCase: CreateLoanUseCase,
    private val returnLoanUseCase: ReturnLoanUseCase,
    private val getLoanUseCase: GetLoanUseCase,
    private val listMemberLoansUseCase: ListMemberLoansUseCase,
    private val loanMapper: LoanMapper,
) {
    @PostMapping("/loans")
    fun createLoan(
        @RequestBody request: CreateLoanRequest,
    ): LoanResponse {
        val loan =
            createLoanUseCase.execute(
                memberId = MemberId.fromString(request.memberId),
                itemId = LoanableItemId.fromString(request.itemId),
            )

        return loanMapper.toResponse(loan)
    }

    @PostMapping("/loans/{loanId}/return")
    fun returnLoan(
        @PathVariable loanId: String,
    ): LoanResponse {
        val loan = returnLoanUseCase.execute(LoanId.fromString(loanId))

        return loanMapper.toResponse(loan)
    }

    @GetMapping("/loans/{loanId}")
    fun getLoan(
        @PathVariable loanId: String,
    ): LoanResponse {
        val loan = getLoanUseCase.execute(LoanId.fromString(loanId))

        return loanMapper.toResponse(loan)
    }

    @GetMapping("/members/{memberId}/loans")
    fun listMemberLoans(
        @PathVariable memberId: String,
    ): List<LoanResponse> {
        val loans = listMemberLoansUseCase.execute(MemberId.fromString(memberId))

        return loanMapper.toResponses(loans)
    }
}
