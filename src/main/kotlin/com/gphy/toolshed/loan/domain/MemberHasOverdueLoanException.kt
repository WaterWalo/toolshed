package com.gphy.toolshed.loan.domain

import com.gphy.toolshed.lib.DomainException
import com.gphy.toolshed.member.domain.MemberId

class MemberHasOverdueLoanException(
    memberId: MemberId,
) : DomainException(
        code = "MEMBER_HAS_OVERDUE_LOAN",
        message = "Member $memberId cannot borrow while holding an overdue loan.",
    )
