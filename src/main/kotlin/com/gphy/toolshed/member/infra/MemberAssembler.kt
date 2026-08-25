package com.gphy.toolshed.member.infra

import com.gphy.toolshed.member.domain.Member
import org.springframework.stereotype.Component

@Component
class MemberAssembler {
    fun assemble(model: MemberModel): Member {
        return Member(
            id = model.id,
            fullName = model.fullName,
            email = model.email,
        )
    }

    fun disassemble(member: Member): MemberModel {
        return MemberModel(
            id = member.id,
            fullName = member.fullName,
            email = member.email,
            deletedAt = null,
        )
    }
}
