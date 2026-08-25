package com.gphy.toolshed.security

import org.springframework.stereotype.Component

@Component
class PermissionGuard(
    private val principalProvider: PrincipalProvider,
) {
    fun requiresPermission(permission: Permission) {
        val principal = principalProvider.currentPrincipal()

        if (!principal.permissions.contains(permission)) {
            throw UnauthorizedException(permission)
        }
    }
}
