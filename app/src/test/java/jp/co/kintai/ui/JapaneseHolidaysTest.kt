package jp.co.kintai.ui

import java.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JapaneseHolidaysTest {
    @Test
    fun includesJapanesePublicHolidaysAndSubstituteHolidays() {
        assertTrue(JapaneseHolidays.isHoliday(LocalDate.of(2026, 2, 11)))
        assertTrue(JapaneseHolidays.isHoliday(LocalDate.of(2026, 3, 20)))
        assertTrue(JapaneseHolidays.isHoliday(LocalDate.of(2026, 5, 6)))
        assertTrue(JapaneseHolidays.isHoliday(LocalDate.of(2026, 9, 22)))
        assertFalse(JapaneseHolidays.isHoliday(LocalDate.of(2026, 6, 1)))
    }
}
