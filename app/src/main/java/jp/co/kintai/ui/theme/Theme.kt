package jp.co.kintai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = lightColorScheme(
    primary = Color(0xFF245E50),
    onPrimary = Color.White,
    secondary = Color(0xFF52645E),
    background = Color(0xFFF7F8F6),
    surface = Color.White,
    error = Color(0xFFB3261E),
)

@Composable
fun KintaiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
        content = content,
    )
}
