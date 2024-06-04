package com.example.teammanagementapp.calendar

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.chrono.ChronoLocalDate

class CalendarDataSource {
    @RequiresApi(Build.VERSION_CODES.O)
    fun getDates(yearMonth: YearMonth): List<CalendarUiState.Date> {
        return yearMonth.getDayOfMonthStartingFromMonday()
            .map { date ->
                CalendarUiState.Date(
                    dayOfMonth = if (date.monthValue == yearMonth.monthValue) {
                        "${date.dayOfMonth}"
                    } else {
                        "" // Fill with empty string for days outside the current month
                    },
                    isToday = date.isEqual(LocalDate.now()) && date.monthValue == yearMonth.monthValue,
                    inPeriod = false,
                    endPeriod = false
                )
            }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getDatesWithPeriod(yearMonth: YearMonth, start: LocalDateTime, end: LocalDateTime): List<CalendarUiState.Date> {
        return yearMonth.getDayOfMonthStartingFromMonday()
            .map { date ->
                CalendarUiState.Date(
                    dayOfMonth = if (date.monthValue == yearMonth.monthValue) {
                        "${date.dayOfMonth}"
                    } else {
                        "" // Fill with empty string for days outside the current month
                    },
                    isToday = date.isEqual(LocalDate.now()) && date.monthValue == yearMonth.monthValue,
                    inPeriod = (date.isAfter(ChronoLocalDate.from(start)) || date.isEqual(ChronoLocalDate.from(start)))
                            && date.isBefore(ChronoLocalDate.from(end)),
                    endPeriod = date.isEqual(ChronoLocalDate.from(end)) && date.monthValue == yearMonth.monthValue
                )
            }
    }
}