package jp.co.kintai.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance ORDER BY workDate DESC")
    fun observeAll(): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE workDate = :date LIMIT 1")
    suspend fun findByDate(date: String): Attendance?

    @Upsert
    suspend fun save(attendance: Attendance)

    @Query("DELETE FROM attendance WHERE workDate = :date")
    suspend fun deleteByDate(date: String)

    @Query("DELETE FROM attendance")
    suspend fun deleteAll()
}
