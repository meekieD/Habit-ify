package com.dyusov.core.domain.fakes

import com.dyusov.core.common.datetime.DateTimeProvider
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

class FakeDateTimeProvider(
    private val today: LocalDate,
    private val zone: TimeZone = TimeZone.UTC,
) : DateTimeProvider {

    override fun now(): Instant = today.atStartOfDayIn(zone)

    override fun nowLocalDate(timeZone: TimeZone): LocalDate = today

    override fun nowLocalDateTime(timeZone: TimeZone): LocalDateTime =
        today.atStartOfDayIn(zone).toLocalDateTime(zone)

    override fun timeZone(): TimeZone = zone

    override fun getMillisToNextMidnight(timeZone: TimeZone): Long = 86_400_000L
}
