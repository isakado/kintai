package jp.co.kintai.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import jp.co.kintai.AttendanceViewModel
import jp.co.kintai.data.Attendance
import jp.co.kintai.data.WorkTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale

private enum class AppTab(val title: String) {
    Calendar("カレンダー"),
    History("履歴"),
    Export("CSV出力"),
    Settings("設定"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KintaiApp(viewModel: AttendanceViewModel) {
    val records by viewModel.records.collectAsState(initial = emptyList())
    val error by viewModel.error.collectAsState()
    var tab by rememberSaveable { mutableStateOf(AppTab.Calendar) }
    var editingDate by remember { mutableStateOf<LocalDate?>(null) }
    var editingRecord by remember { mutableStateOf<Attendance?>(null) }
    var defaultBreak by remember { mutableIntStateOf(60) }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("settings", 0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        defaultBreak = prefs.getInt("default_break_minutes", 60).coerceAtLeast(0)
    }
    LaunchedEffect(error) {
        if (error != null) {
            snackbarHostState.showSnackbar(error!!)
            viewModel.clearError()
        }
    }

    val titles = AppTab.entries
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = editingDate?.let { if (editingRecord == null) "勤務を登録" else "勤務を編集" }
                            ?: tab.title,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    if (editingDate != null) {
                        TextButton(onClick = { editingDate = null; editingRecord = null }) {
                            Text("戻る")
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (editingDate == null) {
                NavigationBar {
                    titles.forEach { item ->
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = {
                                Icon(
                                    imageVector = when (item) {
                                        AppTab.Calendar -> Icons.Default.CalendarMonth
                                        AppTab.History -> Icons.Default.History
                                        AppTab.Export -> Icons.Default.FileDownload
                                        AppTab.Settings -> Icons.Default.Settings
                                    },
                                    contentDescription = item.title,
                                )
                            },
                            label = { Text(item.title) },
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (editingDate == null && tab == AppTab.Calendar) {
                ExtendedFloatingActionButton(
                    onClick = {
                        val today = LocalDate.now()
                        editingDate = today
                        editingRecord = records.firstOrNull { it.workDate == today.toString() }
                    },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("勤務を追加") },
                )
            }
        },
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding),
        ) {
            when {
                editingDate != null -> AttendanceEditor(
                    date = editingDate!!,
                    record = editingRecord,
                    records = records,
                    defaultBreak = defaultBreak,
                    onCancel = { editingDate = null; editingRecord = null },
                    onSave = {
                        viewModel.save(it)
                        editingDate = null
                        editingRecord = null
                    },
                    onDelete = { date ->
                        viewModel.delete(date)
                        editingDate = null
                        editingRecord = null
                    },
                )

                tab == AppTab.Calendar -> CalendarScreen(
                    records = records,
                    onEdit = { date, record ->
                        editingDate = date
                        editingRecord = record
                    },
                )

                tab == AppTab.History -> HistoryScreen(
                    records = records,
                    onEdit = { record ->
                        editingDate = record.date
                        editingRecord = record
                    },
                )

                tab == AppTab.Export -> ExportScreen(records)

                tab == AppTab.Settings -> SettingsScreen(
                    defaultBreak = defaultBreak,
                    onSaveDefault = { value ->
                        defaultBreak = value
                        prefs.edit().putInt("default_break_minutes", value).apply()
                        scope.launch { snackbarHostState.showSnackbar("標準休憩時間を保存しました。") }
                    },
                    onDeleteAll = { viewModel.deleteAll() },
                )
            }
        }
    }
}

@Composable
private fun CalendarScreen(
    records: List<Attendance>,
    onEdit: (LocalDate, Attendance?) -> Unit,
) {
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val monthRecords = records.filter { it.date.year == month.year && it.date.monthValue == month.monthValue }
    val recordByDate = monthRecords.associateBy { it.date }
    val dates = (1..month.lengthOfMonth()).map(month::atDay)
    val holidays = remember(month) { JapaneseHolidays.holidays(month.year) }
    val selectedRecord = recordByDate[selectedDate]

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = {
                month = month.minusMonths(1)
                selectedDate = month.atDay(1)
            }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "前月")
            }
            Text("${month.year}年${month.monthValue}月", style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = {
                month = month.plusMonths(1)
                selectedDate = month.atDay(1)
            }) {
                Icon(Icons.Default.ChevronRight, contentDescription = "翌月")
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("月間出勤日数", style = MaterialTheme.typography.labelLarge)
                    Text("${monthRecords.size}日", style = MaterialTheme.typography.titleLarge)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("月間実働時間", style = MaterialTheme.typography.labelLarge)
                    Text(WorkTime.format(monthRecords.sumOf { it.actualMinutes }), style = MaterialTheme.typography.titleLarge)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("土曜", color = Color(0xFF1565C0), style = MaterialTheme.typography.labelMedium)
            Text("日曜・祝日", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(dates, key = { it.toString() }) { date ->
                val dateRecord = recordByDate[date]
                val isHoliday = date in holidays
                val dateColor = when {
                    isHoliday || date.dayOfWeek == java.time.DayOfWeek.SUNDAY -> MaterialTheme.colorScheme.error
                    date.dayOfWeek == java.time.DayOfWeek.SATURDAY -> Color(0xFF1565C0)
                    else -> MaterialTheme.colorScheme.onSurface
                }
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { selectedDate = date },
                    colors = CardDefaults.cardColors(
                        containerColor = if (date == selectedDate) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                    ),
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            val weekday = date.dayOfWeek.getDisplayName(
                                java.time.format.TextStyle.SHORT,
                                Locale.JAPAN,
                            )
                            Text(
                                "${date.dayOfMonth}日（$weekday）${if (isHoliday) "・祝日" else ""}",
                                color = dateColor,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            if (dateRecord != null) {
                                Text(
                                    "${dateRecord.time(dateRecord.startMinutes)} 〜 ${dateRecord.time(dateRecord.endMinutes)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                        if (dateRecord != null) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("勤務あり", color = MaterialTheme.colorScheme.primary)
                                Text(WorkTime.format(dateRecord.actualMinutes), style = MaterialTheme.typography.labelMedium)
                            }
                        } else {
                            Text("記録なし", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        Card {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(selectedDate.toJapaneseDate(), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                if (selectedRecord == null) {
                    Text("勤務記録はありません。")
                    TextButton(onClick = { onEdit(selectedDate, null) }) { Text("この日の勤務を登録") }
                } else {
                    Text("${selectedRecord.time(selectedRecord.startMinutes)} 〜 ${selectedRecord.time(selectedRecord.endMinutes)}")
                    Text("休憩 ${selectedRecord.breakMinutes}分 ・ 実働 ${WorkTime.format(selectedRecord.actualMinutes)}")
                    if (selectedRecord.note.isNotBlank()) Text(selectedRecord.note)
                    TextButton(onClick = { onEdit(selectedDate, selectedRecord) }) { Text("編集") }
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun AttendanceEditor(
    date: LocalDate,
    record: Attendance?,
    records: List<Attendance>,
    defaultBreak: Int,
    onCancel: () -> Unit,
    onSave: (Attendance) -> Unit,
    onDelete: (String) -> Unit,
) {
    var workDate by remember(record?.workDate, date) { mutableStateOf(record?.date ?: date) }
    var start by remember(record?.id) { mutableStateOf(record?.time(record.startMinutes) ?: "08:00") }
    var end by remember(record?.id) { mutableStateOf(record?.time(record.endMinutes) ?: "17:00") }
    var breakText by remember(record?.id, defaultBreak) { mutableStateOf((record?.breakMinutes ?: defaultBreak).toString()) }
    var note by remember(record?.id) { mutableStateOf(record?.note.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = workDate.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        workDate = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("決定") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("キャンセル") } },
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("勤務記録を削除") },
            text = { Text("この日の勤務記録を削除します。この操作は取り消せません。") },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; onDelete(workDate.toString()) }) { Text("削除") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("キャンセル") } },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null)
                Text("  ${workDate.toJapaneseDate()}")
            }
        }
        item {
            OutlinedTextField(
                value = start,
                onValueChange = { start = it },
                label = { Text("出勤時刻（24時間制）") },
                placeholder = { Text("08:00") },
                supportingText = { Text("例：08:00") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        item {
            OutlinedTextField(
                value = end,
                onValueChange = { end = it },
                label = { Text("退勤時刻（24時間制）") },
                placeholder = { Text("17:00") },
                supportingText = { Text("日付をまたぐ勤務にも対応します") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        item {
            OutlinedTextField(
                value = breakText,
                onValueChange = { value -> if (value.all(Char::isDigit)) breakText = value },
                label = { Text("休憩時間（分）") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
        }
        item {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("備考") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )
        }
        if (error != null) {
            item { Text(error!!, color = MaterialTheme.colorScheme.error) }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val startMinutes = parseTime(start)
                        val endMinutes = parseTime(end)
                        val restMinutes = breakText.toIntOrNull()
                        error = when {
                            startMinutes == null -> "出勤時刻は00:00〜23:59で入力してください。"
                            endMinutes == null -> "退勤時刻は00:00〜23:59で入力してください。"
                            restMinutes == null -> "休憩時間を0以上の分数で入力してください。"
                            records.any { it.workDate == workDate.toString() && it.id != record?.id } ->
                                "この日付にはすでに勤務記録があります。"
                            else -> try {
                                WorkTime.calculate(startMinutes, endMinutes, restMinutes)
                                null
                            } catch (exception: IllegalArgumentException) {
                                exception.message ?: "入力内容を確認してください。"
                            }
                        }
                        if (error == null) {
                            onSave(
                                Attendance(
                                    id = record?.id ?: 0,
                                    workDate = workDate.toString(),
                                    startMinutes = startMinutes!!,
                                    endMinutes = endMinutes!!,
                                    breakMinutes = restMinutes!!,
                                    note = note.trim(),
                                ),
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Text(if (record == null) "  保存" else "  更新")
                }
                if (record != null) {
                    OutlinedButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Text("削除")
                    }
                }
            }
        }
        item {
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("キャンセル") }
        }
    }
}

@Composable
private fun HistoryScreen(records: List<Attendance>, onEdit: (Attendance) -> Unit) {
    if (records.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("勤務記録はまだありません。")
        }
    } else {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(records, key = { it.id }) { record ->
                Card(Modifier.fillMaxWidth().clickable { onEdit(record) }) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(record.date.toJapaneseDate(), fontWeight = FontWeight.SemiBold)
                            Text(WorkTime.format(record.actualMinutes), color = MaterialTheme.colorScheme.primary)
                        }
                        Text("${record.time(record.startMinutes)} 〜 ${record.time(record.endMinutes)}")
                        Text("休憩 ${record.breakMinutes}分")
                        if (record.note.isNotBlank()) Text(record.note)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportScreen(records: List<Attendance>) {
    var monthText by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var selectedMonth by remember { mutableStateOf(YearMonth.now()) }
    var message by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var csvToSave by remember { mutableStateOf("") }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            val content = csvToSave
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            output.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
                            output.write(content.toByteArray(Charsets.UTF_8))
                        } ?: throw IOException("保存先ファイルを開けませんでした。")
                    }
                    message = "CSVを保存しました。"
                } catch (exception: IOException) {
                    message = exception.message ?: "CSVを保存できませんでした。"
                }
            }
        }
    }
    val monthRecords = records.filter {
        it.date.year == selectedMonth.year && it.date.monthValue == selectedMonth.monthValue
    }.sortedBy { it.workDate }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("年月を指定して、勤務記録をCSV形式で保存します。")
        OutlinedTextField(
            value = monthText,
            onValueChange = { monthText = it },
            label = { Text("年月（yyyy-MM）") },
            placeholder = { Text("2026-01") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Text("${monthRecords.size}件の勤務記録")
        Button(
            onClick = {
                val parsed = runCatching { YearMonth.parse(monthText) }.getOrNull()
                if (parsed == null) {
                    message = "年月をyyyy-MM形式で入力してください。"
                } else {
                    selectedMonth = parsed
                    val rows = records.filter {
                        it.date.year == parsed.year && it.date.monthValue == parsed.monthValue
                    }.sortedBy { it.workDate }
                    csvToSave = buildCsv(rows)
                    launcher.launch("勤怠_${parsed}.csv")
                    message = null
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Default.FileDownload, contentDescription = null)
            Text("  CSVを保存")
        }
        if (message != null) {
            Text(message!!, color = if (message == "CSVを保存しました。") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
        }
        Text("UTF-8（BOM付き）で出力します。")
    }
}

@Composable
private fun SettingsScreen(
    defaultBreak: Int,
    onSaveDefault: (Int) -> Unit,
    onDeleteAll: () -> Unit,
) {
    var breakText by remember(defaultBreak) { mutableStateOf(defaultBreak.toString()) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("すべての記録を削除") },
            text = { Text("端末内の勤務記録をすべて削除します。この操作は取り消せません。") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDeleteAll() }) { Text("すべて削除") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("キャンセル") } },
        )
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("勤務入力の初期値を設定できます。")
        OutlinedTextField(
            value = breakText,
            onValueChange = { if (it.all(Char::isDigit)) breakText = it },
            label = { Text("標準休憩時間（分）") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Button(
            onClick = {
                val value = breakText.toIntOrNull()
                if (value == null || value < 0) error = "0以上の分数を入力してください。"
                else {
                    error = null
                    onSaveDefault(value)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("設定を保存") }
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(8.dp))
        Text("データはこの端末内に保存されます。")
        OutlinedButton(
            onClick = { confirmDelete = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Default.Delete, contentDescription = null)
            Text("  すべての勤務記録を削除")
        }
    }
}

private fun parseTime(value: String): Int? {
    val match = Regex("^(\\d{1,2}):(\\d{2})$").matchEntire(value.trim()) ?: return null
    val hour = match.groupValues[1].toIntOrNull() ?: return null
    val minute = match.groupValues[2].toIntOrNull() ?: return null
    if (hour !in 0..23 || minute !in 0..59) return null
    return hour * 60 + minute
}

private fun Attendance.time(minutes: Int): String =
    "%02d:%02d".format(Locale.ROOT, minutes / 60, minutes % 60)

private fun LocalDate.toJapaneseDate(): String =
    "%d年%d月%d日".format(Locale.JAPAN, year, monthValue, dayOfMonth)

private fun buildCsv(records: List<Attendance>): String {
    val header = listOf("日付", "出勤時刻", "退勤時刻", "休憩時間", "実働時間", "備考")
    val rows = records.map { record ->
        listOf(
            record.workDate,
            record.time(record.startMinutes),
            record.time(record.endMinutes),
            record.breakMinutes.toString(),
            WorkTime.format(record.actualMinutes),
            record.note,
        )
    }
    return (listOf(header) + rows).joinToString("\r\n") { row ->
        row.joinToString(",") { value ->
            if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
                "\"${value.replace("\"", "\"\"")}\""
            } else {
                value
            }
        }
    }
}
