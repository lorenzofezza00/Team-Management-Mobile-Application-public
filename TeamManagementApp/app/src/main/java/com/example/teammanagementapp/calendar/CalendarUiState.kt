package com.example.teammanagementapp.calendar

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.YearMonth

data class CalendarUiState(
    val yearMonth: YearMonth,
    val dates: List<Date>
)  {
    companion object {
        @RequiresApi(Build.VERSION_CODES.O)
        val Init = CalendarUiState(
            yearMonth = YearMonth.now(),
            dates = emptyList()
        )
    }
    data class Date(
        val dayOfMonth: String,
        val isToday: Boolean,
        val inPeriod: Boolean,
        val endPeriod: Boolean
    ) {
        companion object {
            val Empty = Date(dayOfMonth = "", isToday = false, inPeriod = false, endPeriod = false)
        }
    }
}