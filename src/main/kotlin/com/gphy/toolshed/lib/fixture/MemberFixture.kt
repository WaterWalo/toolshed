package com.gphy.toolshed.lib.fixture

import com.gphy.toolshed.member.domain.Member
import com.gphy.toolshed.member.domain.MemberId

class MemberFixture : FixtureBuilder<Member>() {
    private var id: MemberId = MemberId.new()
    private var fullName: String = DEFAULT_FULL_NAME
    private var email: String = DEFAULT_EMAIL

    fun withId(id: MemberId): MemberFixture {
        this.id = id

        return this
    }

    fun withFullName(fullName: String): MemberFixture {
        this.fullName = fullName

        return this
    }

    fun withEmail(email: String): MemberFixture {
        this.email = email

        return this
    }

    override fun build(): Member {
        return Member(
            id = id,
            fullName = fullName,
            email = email,
        )
    }

    companion object {
        const val DEFAULT_FULL_NAME = "Camille Tremblay"
        const val DEFAULT_EMAIL = "camille.tremblay@example.com"
    }
}

fun memberFixture(): Member {
    return MemberFixture().build()
}

fun memberFixture(init: MemberFixture.() -> Unit): Member {
    val fixture = MemberFixture()
    fixture.init()

    return fixture.build()
}
