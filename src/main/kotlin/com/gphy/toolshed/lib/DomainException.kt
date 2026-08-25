package com.gphy.toolshed.lib

abstract class DomainException(
    val code: String,
    message: String,
) : RuntimeException(message)
