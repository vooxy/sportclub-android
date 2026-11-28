package com.tisbi.sportclub.ui.client

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tisbi.sportclub.data.ActiveMembershipRow
import com.tisbi.sportclub.data.BookingRow
import com.tisbi.sportclub.data.ClientEntity
import com.tisbi.sportclub.data.UserRow
import com.tisbi.sportclub.ui.common.StatusChip
import com.tisbi.sportclub.ui.common.fmtDate
import com.tisbi.sportclub.ui.common.fmtDateHuman
import com.tisbi.sportclub.ui.common.fmtDateTimeHuman
import com.tisbi.sportclub.ui.common.plural
import com.tisbi.sportclub.ui.viewmodel.ClientViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Интерфейс клиента: главная, расписание, записи, профиль */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientScreen(user: UserRow, onLogout: () -> Unit) {
    val vm: ClientViewModel = viewModel()
    var tab by remember { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(user.id) { vm.setClient(user.idClient ?: 0) }

    fun notify(message: String) {
        scope.launch { snackbar.showSnackbar(message) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Спортивный клуб") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    Text(
                        vm.client.collectAsState().value?.fio ?: "",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                clientTabs().forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Icon(t.second, contentDescription = null) },
                        label = { Text(t.first) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                0 -> ClientHomeTab(vm) { tab = 1 }
                1 -> ScheduleTab(vm) { message -> notify(message) }
                2 -> MyBookingsTab(vm) { notify(it) }
                else -> ProfileTab(vm, user, onLogout) { notify(it) }
            }
        }
    }
}

private fun clientTabs(): List<Pair<String, ImageVector>> = listOf(
    "Главная" to Icons.Default.Home,
    "Расписание" to Icons.Default.CalendarMonth,
    "Записи" to Icons.Default.ConfirmationNumber,
    "Профиль" to Icons.Default.Person
)

// ----------------------------------------------------------------------
// Главная: статус абонемента и ближайшие записи
// ----------------------------------------------------------------------

@Composable
private fun ClientHomeTab(vm: ClientViewModel, onGoToSchedule: () -> Unit) {
    val active by vm.activeMembership.collectAsState()
    val upcoming by vm.upcoming.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { MembershipCard(active) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onGoToSchedule,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CalendarMonth, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Записаться")
                }
                OutlinedButton(
                    onClick = onGoToSchedule,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Расписание")
                }
            }
        }
        item {
            Text(
                "Ближайшие занятия",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        if (upcoming.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Нет активных записей. Откройте расписание и запишитесь на занятие.",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(upcoming, key = { it.id }) { b ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(b.sessionName ?: "Свободное посещение", fontWeight = FontWeight.SemiBold)
                            Text(
                                buildString {
                                    append(fmtDateTimeHuman(b.startDateTime ?: b.startDateTime))
                                    if (!b.hall.isNullOrBlank()) append(" • ${b.hall}")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusChip(b.status ?: "")
                    }
                }
            }
        }
    }
}

@Composable
private fun MembershipCard(active: ActiveMembershipRow?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1A1A6E), Color(0xFF000080), Color(0xFF28288F))
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    "Мой абонемент",
                    color = Color(0xFFB8B8D8),
                    style = MaterialTheme.typography.labelLarge
                )
                if (active != null) {
                    val daysLeft = LocalDate.parse(active.endDate ?: "").toEpochDay() -
                            LocalDate.now().toEpochDay()
                    Spacer(Modifier.height(6.dp))
                    Text(
                        active.typeName,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Действует до", color = Color(0xFFB8B8D8), style = MaterialTheme.typography.labelMedium)
                            Text(
                                fmtDateHuman(active.endDate),
                                color = Color(0xFFFFD700),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Осталось", color = Color(0xFFB8B8D8), style = MaterialTheme.typography.labelMedium)
                            Text(
                                "$daysLeft ${plural(daysLeft, "день", "дня", "дней")}",
                                color = Color(0xFF40E0D0),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Действующий абонемент отсутствует",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Оформите абонемент в разделе «Профиль», чтобы записываться на занятия",
                        color = Color(0xFFB8B8D8),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------------------------
// Мои записи: предстоящие и история посещений
// ----------------------------------------------------------------------

@Composable
private fun MyBookingsTab(vm: ClientViewModel, notify: (String) -> Unit) {
    val upcoming by vm.upcoming.collectAsState()
    val history by vm.history.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Предстоящие записи", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        if (upcoming.isEmpty()) {
            item { Text("Нет предстоящих записей", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            items(upcoming, key = { it.id }) { b ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(b.sessionName ?: "Посещение", fontWeight = FontWeight.SemiBold)
                            StatusChip(b.status ?: "")
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            fmtDateTimeHuman(b.startDateTime),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!b.trainerFio.isNullOrBlank()) {
                            Text(
                                "Тренер: ${b.trainerFio}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!b.hall.isNullOrBlank()) {
                            Text(
                                "Зал: ${b.hall}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { vm.cancel(b.id) { notify(it) } },
                            modifier = Modifier.height(38.dp)
                        ) { Text("Отменить запись") }
                    }
                }
            }
        }

        item {
            Text(
                "История посещений",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        if (history.isEmpty()) {
            item { Text("История пуста", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            items(history, key = { it.id }) { b ->
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (b.sessionName.isNullOrBlank()) "Свободное посещение (турникет)" else b.sessionName!!,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                fmtDateTimeHuman(b.startDateTime),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusChip(b.status ?: "")
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------
// Профиль: данные клиента, абонементы, покупка, выход
// ----------------------------------------------------------------------

@Composable
private fun ProfileTab(vm: ClientViewModel, user: UserRow, onLogout: () -> Unit, notify: (String) -> Unit) {
    val client by vm.client.collectAsState()
    val memberships by vm.myMemberships.collectAsState()
    var showPurchase by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        val c: ClientEntity = client ?: run {
            Text("Профиль клиента не найден")
            return@Column
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text(c.fioFull, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                com.tisbi.sportclub.ui.common.KeyValueRow("Номер карты", c.cardNumber ?: "—")
                com.tisbi.sportclub.ui.common.KeyValueRow("Телефон", c.phone)
                com.tisbi.sportclub.ui.common.KeyValueRow("Электронная почта", c.email ?: "—")
                com.tisbi.sportclub.ui.common.KeyValueRow("Дата рождения", fmtDate(c.birthDate))
                com.tisbi.sportclub.ui.common.KeyValueRow("Дата регистрации", fmtDate(c.registrationDate))
            }
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { showPurchase = true },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.CreditCard, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (activeMembershipExists(memberships)) "Продлить абонемент" else "Купить абонемент")
        }

        Text(
            "Мои абонементы",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
        )
        memberships.forEach { m ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(m.typeName, fontWeight = FontWeight.Medium)
                        Text(
                            "${fmtDate(m.startDate)} — ${fmtDate(m.endDate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusChip(m.status ?: "")
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Выйти из учётной записи")
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showPurchase) {
        PurchaseMembershipDialog(
            vm = vm,
            onDismiss = { showPurchase = false },
            onSuccess = { message ->
                showPurchase = false
                notify(message)
            }
        )
    }
}

private fun activeMembershipExists(list: List<com.tisbi.sportclub.data.ClientMembershipRow>): Boolean =
    list.any { it.status == com.tisbi.sportclub.data.MembershipStatus.ACTIVE }
