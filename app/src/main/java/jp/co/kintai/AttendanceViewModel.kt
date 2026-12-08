package jp.co.kintai

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import jp.co.kintai.data.Attendance
import jp.co.kintai.data.AttendanceDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AttendanceViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AttendanceDatabase.getInstance(application).attendanceDao()
    val records = dao.observeAll()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun save(attendance: Attendance) {
        viewModelScope.launch {
            try {
                dao.save(attendance)
                _error.value = null
            } catch (exception: Exception) {
                _error.value = exception.message ?: "勤務記録を保存できませんでした。"
            }
        }
    }

    fun delete(date: String) {
        viewModelScope.launch {
            try {
                dao.deleteByDate(date)
                _error.value = null
            } catch (exception: Exception) {
                _error.value = exception.message ?: "勤務記録を削除できませんでした。"
            }
        }
    }

    fun deleteAll() {
        viewModelScope.launch {
            try {
                dao.deleteAll()
                _error.value = null
            } catch (exception: Exception) {
                _error.value = exception.message ?: "勤務記録を削除できませんでした。"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
