package com.gphy.toolshed.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.time.ZoneId

@Configuration
class ClockConfiguration {
    @Bean
    fun clock(): Clock {
        return Clock.system(ZoneId.of("America/Montreal"))
    }
}
