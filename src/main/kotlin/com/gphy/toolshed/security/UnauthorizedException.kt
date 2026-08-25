package com.gphy.toolshed.security

import com.gphy.toolshed.lib.DomainException

class UnauthorizedException(
    permission: Permission,
) : DomainException(
        code = "UNAUTHORIZED",
        message = "Principal is missing the $permission permission.",
    )
