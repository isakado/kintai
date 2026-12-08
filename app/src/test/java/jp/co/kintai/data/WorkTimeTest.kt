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
    fun rejectsInvalidOrExcessiveBreak() {
        assertThrows(IllegalArgumentException::class.java) {
            WorkTime.calculate(9 * 60, 18 * 60, 541)
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkTime.calculate(9 * 60, 9 * 60, 0)
        }
    }
}
