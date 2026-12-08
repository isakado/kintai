package jp.co.kintai.data

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "attendance",
    indices = [Index(value = ["workDate"], unique = true)],
)
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workDate: String,
    val startMinutes: Int,
    val endMinutes: Int,
    val breakMinutes: Int = 60,
    val note: String = "",
) {
    @get:Ignore
    val date: LocalDate
        get() = LocalDate.parse(workDate)

    @get:Ignore
    val actualMinutes: Int
        get() = WorkTime.calculate(startMinutes, endMinutes, breakMinutes)
}
