package jp.co.kintai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import jp.co.kintai.ui.KintaiApp
import jp.co.kintai.ui.theme.KintaiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KintaiTheme {
                val attendanceViewModel: AttendanceViewModel = viewModel()
                KintaiApp(attendanceViewModel)
            }
        }
    }
}
