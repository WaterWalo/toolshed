package com.gphy.toolshed.config.rest

import com.gphy.toolshed.item.domain.LoanableItemNotFoundException
import com.gphy.toolshed.lib.DomainException
import com.gphy.toolshed.loan.domain.LoanAlreadyReturnedException
import com.gphy.toolshed.loan.domain.LoanNotFoundException
import com.gphy.toolshed.loan.domain.MemberHasOverdueLoanException
import com.gphy.toolshed.member.domain.MemberNotFoundException
import com.gphy.toolshed.security.UnauthorizedException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class RestExceptionHandler : ResponseEntityExceptionHandler() {
    @ExceptionHandler(DomainException::class)
    fun handleDomainException(exception: DomainException): ProblemDetail {
        val status = statusFor(exception)

        val problemDetail = ProblemDetail.forStatusAndDetail(status, exception.message ?: exception.code)
        problemDetail.setProperty("code", exception.code)

        return problemDetail
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(exception: IllegalArgumentException): ProblemDetail {
        val problemDetail =
            ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.message ?: "The request is invalid.",
            )
        problemDetail.setProperty("code", "INVALID_ARGUMENT")

        return problemDetail
    }

    private fun statusFor(exception: DomainException): HttpStatus {
        return when (exception) {
            is UnauthorizedException -> HttpStatus.FORBIDDEN

            is MemberNotFoundException,
            is LoanableItemNotFoundException,
            is LoanNotFoundException,
            -> HttpStatus.NOT_FOUND

            is MemberHasOverdueLoanException,
            is LoanAlreadyReturnedException,
            -> HttpStatus.CONFLICT

            else -> HttpStatus.INTERNAL_SERVER_ERROR
        }
    }
}
