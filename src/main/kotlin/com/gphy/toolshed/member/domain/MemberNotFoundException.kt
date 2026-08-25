package com.gphy.toolshed.member.domain

import com.gphy.toolshed.lib.DomainException

class MemberNotFoundException(
    memberId: MemberId,
) : DomainException(
        code = "MEMBER_NOT_FOUND",
        message = "No member found for id $memberId.",
    )
