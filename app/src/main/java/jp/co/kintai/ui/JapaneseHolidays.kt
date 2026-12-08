package jp.co.kintai.ui

import java.time.DayOfWeek
import java.time.LocalDate

object JapaneseHolidays {
    fun isHoliday(date: LocalDate): Boolean = date in holidays(date.year)

    fun holidays(year: Int): Set<LocalDate> {
        val dates = mutableSetOf<LocalDate>()
        fun add(month: Int, day: Int) {
            dates += LocalDate.of(year, month, day)
        }

        add(1, 1)
        if (year >= 2000) dates += nthMonday(year, 1, 2)
        else if (year >= 1948) add(1, 15)

        if (year >= 1967) add(2, 11)
        when {
            year >= 2020 -> add(2, 23)
            year in 1989..2018 -> add(12, 23)
        }

        if (year >= 1948) add(3, vernalEquinoxDay(year))

        when {
            year >= 2007 -> add(4, 29)
            year >= 1989 -> add(4, 29)
            year >= 1948 -> add(4, 29)
        }
        if (year >= 1948) {
            add(5, 3)
            add(5, 5)
        }
        if (year >= 2007) add(5, 4)

        when {
            year in 2020..2021 -> add(7, if (year == 2020) 23 else 22)
            year >= 2003 -> dates += nthMonday(year, 7, 3)
            year >= 1996 -> add(7, 20)
        }

        if (year in 2020..2021) add(8, if (year == 2020) 10 else 8)
        else if (year >= 2016) add(8, 11)

        if (year in 1966..2002) add(9, 15)
        else if (year >= 2003) dates += nthMonday(year, 9, 3)
        if (year >= 1948) add(9, autumnalEquinoxDay(year))

        when {
            year in 2020..2021 -> add(10, if (year == 2020) 24 else 23)
            year >= 2000 -> dates += nthMonday(year, 10, 2)
            year >= 1966 -> add(10, 10)
        }
        if (year >= 1948) {
            add(11, 3)
            add(11, 23)
        }

        when (year) {
            1959 -> add(4, 10)
            1989 -> add(2, 24)
            1990 -> add(11, 12)
            1993 -> add(6, 9)
            2019 -> {
                add(5, 1)
                add(10, 22)
            }
        }

        if (year >= 1986) {
            for (day in 2 until LocalDate.of(year, 12, 31).dayOfYear) {
                val date = LocalDate.ofYearDay(year, day)
                if (date.dayOfWeek != DayOfWeek.SUNDAY &&
                    date !in dates &&
                    date.minusDays(1) in dates &&
                    date.plusDays(1) in dates
                ) {
                    dates += date
                }
            }
        }

        if (year >= 1973) {
            val sundayHolidays = dates.filter { it.dayOfWeek == DayOfWeek.SUNDAY }
            for (holiday in sundayHolidays) {
                var substitute = holiday.plusDays(1)
                if (year < 2007) {
                    if (substitute !in dates) dates += substitute
                } else {
                    while (substitute in dates) substitute = substitute.plusDays(1)
                    dates += substitute
                }
            }
        }

        return dates
    }

    private fun nthMonday(year: Int, month: Int, number: Int): LocalDate {
        val first = LocalDate.of(year, month, 1)
        val firstMonday = first.plusDays(((8 - first.dayOfWeek.value) % 7).toLong())
        return firstMonday.plusWeeks((number - 1).toLong())
    }

    private fun vernalEquinoxDay(year: Int): Int =
        (20.8431 + 0.242194 * (year - 1980) - ((year - 1980) / 4)).toInt()

    private fun autumnalEquinoxDay(year: Int): Int =
        (23.2488 + 0.242194 * (year - 1980) - ((year - 1980) / 4)).toInt()
}
