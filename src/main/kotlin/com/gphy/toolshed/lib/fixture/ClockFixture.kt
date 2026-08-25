package com.gphy.toolshed.lib.fixture

import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class ClockFixture : FixtureBuilder<Clock>() {
    private var instant: Instant = DEFAULT_INSTANT
    private var zoneId: ZoneId = DEFAULT_ZONE_ID

    fun withInstant(instant: Instant): ClockFixture {
        this.instant = instant

        return this
    }

    fun withZoneId(zoneId: ZoneId): ClockFixture {
        this.zoneId = zoneId

        return this
    }

    override fun build(): Clock {
        return Clock.fixed(instant, zoneId)
    }

    companion object {
        val DEFAULT_INSTANT: Instant = Instant.parse("2026-03-10T14:30:00Z")
        val DEFAULT_ZONE_ID: ZoneId = ZoneId.of("America/Montreal")
    }
}

fun clockFixture(): Clock {
    return ClockFixture().build()
}

fun clockFixture(init: ClockFixture.() -> Unit): Clock {
    val fixture = ClockFixture()
    fixture.init()

    return fixture.build()
}
