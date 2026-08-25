package com.gphy.toolshed.member.infra

import com.gphy.toolshed.member.domain.Member
import com.gphy.toolshed.member.domain.MemberId
import com.gphy.toolshed.member.domain.MemberRepository
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

@Component
class MemberInMemoryRepository(
    private val memberAssembler: MemberAssembler,
) : MemberRepository {
    private val rows = ConcurrentHashMap<MemberId, MemberModel>()

    override fun findById(id: MemberId): Member? {
        val model = rows[id] ?: return null

        if (model.deletedAt != null) {
            return null
        }

        return memberAssembler.assemble(model)
    }

    override fun save(member: Member) {
        rows[member.id] = memberAssembler.disassemble(member)
    }
}
