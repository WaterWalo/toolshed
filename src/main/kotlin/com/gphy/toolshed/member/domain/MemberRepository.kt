package com.gphy.toolshed.member.domain

interface MemberRepository {
    fun findById(id: MemberId): Member?

    fun save(member: Member)
}

fun MemberRepository.getById(id: MemberId): Member {
    return findById(id) ?: throw MemberNotFoundException(id)
}
