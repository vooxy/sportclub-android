package com.tisbi.sportclub.ui.trainer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tisbi.sportclub.data.UserRow
import com.tisbi.sportclub.ui.common.EmptyState
import com.tisbi.sportclub.ui.common.fmtDate
import com.tisbi.sportclub.ui.common.fmtDateTimeHuman
import com.tisbi.sportclub.ui.common.fmtTime
import com.tisbi.sportclub.ui.viewmodel.TrainerViewModel
import kotlinx.coroutines.launch

/** Интерфейс тренера: своё расписание и отметка посещений */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerScreen(user: UserRow, onLogout: () -> Unit) {
    val vm: TrainerViewModel = viewModel()
    var tab by remember { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(user.id) { vm.setTrainer(user.idTrainer ?: 0) }

    fun notify(message: String) {
        scope.launch { snackbar.showSnackbar(message) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Рабочее место тренера") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                ),
                actions = {
                    TextButton(onClick = onLogout) { Text("Выйти", color = Color.White) }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0, onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.CalendarMonth, null) },
                    label = { Text("Мои занятия") }
                )
                NavigationBarItem(
                    selected = tab == 1, onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.CheckCircle, null) },
                    label = { Text("Профиль") }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            if (tab == 0) TrainerSessionsTab(vm, user) { notify(it) }
            else TrainerProfileTab(user)
        }
    }
}

@Composable
private fun TrainerSessionsTab(vm: TrainerViewModel, user: UserRow, notify: (String) -> Unit) {
    val showPast by vm.pastState.collectAsState()
    val sessions by vm.sessions.collectAsState()
    var openSession by remember { mutableStateOf<Long?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !showPast, onClick = { vm.setPast(false) },
                label = { Text("Предстоящие") }
            )
            FilterChip(
                selected = showPast, onClick = { vm.setPast(true) },
                label = { Text("Проведённые") }
            )
        }
        Spacer(Modifier.height(10.dp))
        if (sessions.isEmpty()) {
            EmptyState(if (showPast) "Проведённых занятий нет" else "Предстоящих занятий нет")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(sessions, key = { it.id }) { s ->
                    Card(
                        onClick = { openSession = s.id },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(s.sessionName, fontWeight = FontWeight.Medium)
                                Text(
                                    fmtTime(s.startDateTime),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                fmtDateTimeHuman(s.startDateTime)
                                    .substringBefore(", ${fmtTime(s.startDateTime)}"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "${s.hall} • записалось: ${s.booked} из ${s.maxParticipants}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    openSession?.let { sessionId ->
        val session = sessions.firstOrNull { it.id == sessionId }
        session?.let { s ->
            AttendanceMarkDialog(
                vm = vm,
                sessionId = sessionId,
                title = s.sessionName,
                subtitle = fmtDateTimeHuman(s.startDateTime),
                onClose = { openSession = null },
                onChanged = { notify(it) }
            )
        }
    }
}

/** Отметка посещений на групповом занятии */
@Composable
private fun AttendanceMarkDialog(
    vm: TrainerViewModel,
    sessionId: Long,
    title: String,
    subtitle: String,
    onClose: () -> Unit,
    onChanged: (String) -> Unit
) {
    val bookings by vm.sessionClients(sessionId).collectAsState()

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = {
            Column {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                if (bookings.isEmpty()) {
                    Text("На занятие пока никто не записан")
                } else {
                    LazyColumn(
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(bookings, key = { it.id }) { b ->
                            val visited = b.status == com.tisbi.sportclub.data.AttendanceStatus.VISITED
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(b.clientFio, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                                    IconButton(onClick = {
                                        vm.markVisited(b.id, !visited, b.clientFio) { onChanged(it) }
                                    }) {
                                        Icon(
                                            if (visited) Icons.Default.CheckCircle
                                            else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (visited) MaterialTheme.colorScheme.tertiary
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text("Готово") }
        }
    )
}

@Composable
private fun TrainerProfileTab(user: UserRow) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text(user.fullName ?: "", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                com.tisbi.sportclub.ui.common.KeyValueRow("Роль", "Тренер")
                com.tisbi.sportclub.ui.common.KeyValueRow("Логин", user.login)
            }
        }
    }
}
