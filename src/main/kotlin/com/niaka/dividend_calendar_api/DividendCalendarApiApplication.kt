package com.niaka.dividend_calendar_api

import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
class DividendCalendarApiApplication

fun main(args: Array<String>) {
	runApplication<DividendCalendarApiApplication>(*args)
}
