package com.gphy.toolshed.security

import org.springframework.stereotype.Component

data class Principal(
    val permissions: Set<Permission>,
)

@Component
class PrincipalProvider {
    fun currentPrincipal(): Principal {
        return Principal(permissions = Permission.entries.toSet())
    }
}
