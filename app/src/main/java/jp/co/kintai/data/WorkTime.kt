package jp.co.kintai.data

import java.util.Locale

object WorkTime {
    fun calculate(startMinutes: Int, endMinutes: Int, breakMinutes: Int): Int {
        require(startMinutes in 0 until MINUTES_PER_DAY) { "出勤時刻が正しくありません。" }
        require(endMinutes in 0 until MINUTES_PER_DAY) { "退勤時刻が正しくありません。" }
        require(breakMinutes >= 0) { "休憩時間は0分以上で入力してください。" }
        require(startMinutes != endMinutes) { "出勤時刻と退勤時刻は異なる時刻を入力してください。" }

        val elapsed = if (endMinutes < startMinutes) {
            endMinutes + MINUTES_PER_DAY - startMinutes
        } else {
            endMinutes - startMinutes
        }
        require(breakMinutes <= elapsed) { "休憩時間が勤務時間を超えています。" }
        return elapsed - breakMinutes
    }

    fun format(minutes: Int): String = "${minutes / 60}時間${minutes % 60}分"

    fun formatDuration(minutes: Int): String {
        require(minutes >= 0) { "時間は0分以上で指定してください。" }
        return "%02d:%02d".format(Locale.ROOT, minutes / 60, minutes % 60)
    }

    fun parseDuration(value: String): Int? {
        val match = Regex("^(\\d{2,}):(\\d{2})$").matchEntire(value.trim()) ?: return null
        val hours = match.groupValues[1].toLongOrNull() ?: return null
        val minutes = match.groupValues[2].toIntOrNull() ?: return null
        if (minutes !in 0..59 || hours > (Int.MAX_VALUE - minutes) / 60L) return null
        return (hours * 60 + minutes).toInt()
    }

    const val MINUTES_PER_DAY = 24 * 60
}
