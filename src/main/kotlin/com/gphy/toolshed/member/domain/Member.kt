package com.gphy.toolshed.member.domain

data class Member(
    val id: MemberId,
    val fullName: String,
    val email: String,
) {
    init {
        require(fullName.isNotBlank()) {
            "A member must have a full name."
        }

        require(email.contains("@")) {
            "A member email must contain an @ sign."
        }
    }

    companion object {
        fun create(
            fullName: String,
            email: String,
        ): Member {
            return Member(
                id = MemberId.new(),
                fullName = fullName,
                email = email,
            )
        }
    }
}
