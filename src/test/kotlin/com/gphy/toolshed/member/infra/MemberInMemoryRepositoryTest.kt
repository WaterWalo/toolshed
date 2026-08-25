package com.gphy.toolshed.member.infra

import com.gphy.toolshed.lib.fixture.memberFixture
import com.gphy.toolshed.member.domain.MemberId
import com.gphy.toolshed.member.domain.MemberNotFoundException
import com.gphy.toolshed.member.domain.getById
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class MemberInMemoryRepositoryTest {
    private val memberInMemoryRepository = MemberInMemoryRepository(MemberAssembler())

    @Test
    fun `when saving a member, should read it back by id`() {
        memberInMemoryRepository.save(memberFixture { withId(MEMBER_ID) })

        val member = memberInMemoryRepository.getById(MEMBER_ID)

        assertThat(member.fullName).isEqualTo(EXPECTED_FULL_NAME)
    }

    @Test
    fun `given an unknown member, when reading it by id, should throw`() {
        assertThrows<MemberNotFoundException> {
            memberInMemoryRepository.getById(MEMBER_ID)
        }
    }

    companion object {
        private val MEMBER_ID = MemberId.fromString("11111111-2222-3333-4444-555555555555")

        private const val EXPECTED_FULL_NAME = "Camille Tremblay"
    }
}
