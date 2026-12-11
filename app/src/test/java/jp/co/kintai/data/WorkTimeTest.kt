package jp.co.kintai.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class WorkTimeTest {
    @Test
    fun calculatesRegularWorkdayAndZeroBreak() {
        assertEquals(480, WorkTime.calculate(9 * 60, 18 * 60, 60))
        assertEquals(480, WorkTime.calculate(9 * 60, 17 * 60, 0))
    }

    @Test
    fun calculatesOvernightWorkday() {
        assertEquals(420, WorkTime.calculate(22 * 60, 6 * 60, 60))
    }

    @Test
    fun formatsAndParsesDurationAsHoursAndMinutes() {
        assertEquals("00:00", WorkTime.formatDuration(0))
        assertEquals("01:05", WorkTime.formatDuration(65))
        assertEquals("27:15", WorkTime.formatDuration(27 * 60 + 15))

        assertEquals(0, WorkTime.parseDuration("00:00"))
        assertEquals(65, WorkTime.parseDuration("01:05"))
        assertEquals(27 * 60 + 15, WorkTime.parseDuration("27:15"))
    }

    @Test
    fun rejectsInvalidDurationText() {
        assertEquals(null, WorkTime.parseDuration("1:05"))
        assertEquals(null, WorkTime.parseDuration("01:60"))
        assertEquals(null, WorkTime.parseDuration("-01:00"))
        assertEquals(null, WorkTime.parseDuration("999999999999999999:00"))
    }

    @Test
    fun rejectsInvalidOrExcessiveBreak() {
        assertThrows(IllegalArgumentException::class.java) {
            WorkTime.calculate(9 * 60, 18 * 60, 541)
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkTime.calculate(9 * 60, 9 * 60, 0)
        }
    }
}
