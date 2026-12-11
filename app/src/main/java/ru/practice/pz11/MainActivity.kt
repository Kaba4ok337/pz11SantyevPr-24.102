package ru.practice.pz11

import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.CalendarContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val storage = TaskStorage(applicationContext)
        setContent { TaskTheme { TaskScreen(storage) } }
    }
}

private const val MaxTitleLength = 100
private fun String.codePointLength(): Int = codePointCount(0, length)

@Composable
private fun TaskScreen(storage: TaskStorage) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var tasks by remember { mutableStateOf(storage.load()) }
    var title by rememberSaveable { mutableStateOf("") }
    var blankError by rememberSaveable { mutableStateOf(false) }

    fun changeTasks(updated: List<Task>) {
        storage.save(updated)
        tasks = updated
    }

    fun addTask() {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            blankError = true
            return
        }
        changeTasks(tasks + Task(UUID.randomUUID().toString(), cleanTitle))
        title = ""
        blankError = false
        focus.clearFocus()
    }

    fun selectCalendarDate(task: Task) {
        focus.clearFocus()
        val today = LocalDate.now()
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val date = LocalDate.of(year, month + 1, day)
                val start = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
                val end = date.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
                val intent = Intent(Intent.ACTION_INSERT)
                    .setDataAndType(CalendarContract.Events.CONTENT_URI, "vnd.android.cursor.dir/event")
                    .putExtra(CalendarContract.Events.TITLE, task.title)
                    .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end)
                try {
                    context.startActivity(intent)
                } catch (_: ActivityNotFoundException) {
                    scope.launch { snackbar.showSnackbar("Приложение календаря не найдено") }
                }
            },
            today.year,
            today.monthValue - 1,
            today.dayOfMonth,
        ).show()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding(),
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text("Мои задачи", Modifier.padding(top = 18.dp), style = MaterialTheme.typography.headlineMedium)
                }
                item { TaskProgress(total = tasks.size, completed = tasks.count { it.completed }) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { input ->
                                title = if (input.codePointLength() <= MaxTitleLength) input
                                else input.substring(0, input.offsetByCodePoints(0, MaxTitleLength))
                                if (title.isNotBlank()) blankError = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Название задачи") },
                            supportingText = {
                                if (blankError) {
                                    Text("Введите название задачи", Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                                } else {
                                    Text("${title.codePointLength()} / $MaxTitleLength")
                                }
                            },
                            isError = blankError,
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { addTask() }),
                        )
                        Button(onClick = ::addTask, modifier = Modifier.fillMaxWidth()) { Text("Добавить задачу") }
                    }
                }
                if (tasks.isEmpty()) {
                    item {
                        Text(
                            "Список пока пуст",
                            Modifier.padding(vertical = 14.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(tasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onCheck = { checked ->
                            changeTasks(tasks.map { if (it.id == task.id) it.copy(completed = checked) else it })
                        },
                        onDelete = { changeTasks(tasks.filterNot { it.id == task.id }) },
                        onCalendar = { selectCalendarDate(task) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskProgress(total: Int, completed: Int) {
    val colors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.primaryContainer, contentColor = colors.onPrimaryContainer),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Выполнено $completed из $total", style = MaterialTheme.typography.titleLarge)
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else completed.toFloat() / total },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun TaskCard(task: Task, onCheck: (Boolean) -> Unit, onDelete: () -> Unit, onCalendar: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val status = if (task.completed) "Вернуть в работу" else "Отметить выполненной"
                Checkbox(
                    checked = task.completed,
                    onCheckedChange = onCheck,
                    modifier = Modifier.semantics { contentDescription = "$status: ${task.title}" },
                )
                Text(
                    task.title,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onCalendar) { Text("Календарь") }
                TextButton(onClick = onDelete) { Text("Удалить", color = colors.error) }
            }
        }
    }
}
