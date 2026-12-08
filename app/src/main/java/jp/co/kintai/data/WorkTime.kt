package jp.co.kintai.data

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

    const val MINUTES_PER_DAY = 24 * 60
}
