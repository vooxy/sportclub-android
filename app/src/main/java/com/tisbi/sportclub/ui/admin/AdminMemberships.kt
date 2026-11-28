package com.tisbi.sportclub.ui.admin

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tisbi.sportclub.data.ClientRow
import com.tisbi.sportclub.data.MembershipRow
import com.tisbi.sportclub.data.MembershipStatus
import com.tisbi.sportclub.data.PaymentMethod
import com.tisbi.sportclub.ui.common.ConfirmDialog
import com.tisbi.sportclub.ui.common.DropdownField
import com.tisbi.sportclub.ui.common.EmptyState
import com.tisbi.sportclub.ui.common.SearchField
import com.tisbi.sportclub.ui.common.StatusChip
import com.tisbi.sportclub.ui.common.fmtDate
import com.tisbi.sportclub.ui.common.money
import com.tisbi.sportclub.ui.viewmodel.AdminViewModel

/** Подсистема работы с абонементами */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MembershipsAdminTab(vm: AdminViewModel, notify: (String) -> Unit) {
    val search by vm.membershipsSearchState.collectAsState()
    val memberships by vm.memberships.collectAsState()
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var renewing by remember { mutableStateOf<MembershipRow?>(null) }
    var freezing by remember { mutableStateOf<MembershipRow?>(null) }
    var deleting by remember { mutableStateOf<MembershipRow?>(null) }
    var clientPicker by remember { mutableStateOf(false) }
    var purchaseFor by remember { mutableStateOf<ClientRow?>(null) }

    val filtered = memberships.filter { statusFilter == null || it.status == statusFilter }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SearchField(search, { vm.setMembershipsSearch(it) }, hint = "Поиск по клиенту, типу или статусу")
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = statusFilter == null, onClick = { statusFilter = null }, label = { Text("Все") })
            listOf(
                MembershipStatus.ACTIVE, MembershipStatus.FROZEN,
                MembershipStatus.INACTIVE, MembershipStatus.CLOSED
            ).forEach { s ->
                FilterChip(
                    selected = statusFilter == s,
                    onClick = { statusFilter = if (statusFilter == s) null else s },
                    label = { Text(s) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        if (filtered.isEmpty()) {
            EmptyState("Абонементы не найдены")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(filtered, key = { it.id }) { m ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(m.clientFio, fontWeight = FontWeight.Medium)
                                    Text(
                                        m.typeName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "${fmtDate(m.startDate)} — ${fmtDate(m.endDate)} • ${money(m.purchasePrice)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusChip(m.status ?: "")
                            }
                            Row {
                                IconButton(
                                    onClick = { renewing = m },
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Autorenew, contentDescription = "Продлить",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { freezing = m },
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.AcUnit, contentDescription = "Заморозить",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                if (m.status != MembershipStatus.CLOSED) {
                                    IconButton(
                                        onClick = {
                                            vm.closeMembership(m.id) { }
                                        },
                                        modifier = Modifier.padding(end = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Lock, contentDescription = "Закрыть")
                                    }
                                }
                                IconButton(onClick = { deleting = m }) {
                                    Icon(
                                        Icons.Default.Delete, contentDescription = "Удалить",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Box(Modifier.fillMaxSize().padding(end = 20.dp, bottom = 30.dp), Alignment.BottomEnd) {
        ExtendedFloatingActionButton(
            onClick = { clientPicker = true },
            icon = { Icon(Icons.Default.Add, null) },
            text = { Text("Оформить абонемент") }
        )
    }

    if (clientPicker) {
        ClientPickerDialog(
            vm = vm,
            onDismiss = { clientPicker = false },
            onPicked = { client ->
                clientPicker = false
                purchaseFor = client
            }
        )
    }

    purchaseFor?.let { client ->
        PurchaseForClientDialog(vm, client) { purchaseFor = null }
    }

    renewing?.let { m ->
        PaymentMethodDialog(
            title = "Продление абонемента",
            text = "Клиент: ${m.clientFio}\nТип: ${m.typeName} (${m.duration} дн.)\nСтоимость: ${money(m.purchasePrice)}",
            onConfirm = { method ->
                vm.renewMembership(m.id, method) { }
                renewing = null
            },
            onDismiss = { renewing = null }
        )
    }

    freezing?.let { m ->
        var days by remember { mutableStateOf("14") }
        AlertDialog(
            onDismissRequest = { freezing = null },
            title = { Text("Заморозка абонемента") },
            text = {
                Column {
                    Text("Клиент: ${m.clientFio}\nДата окончания будет увеличена на срок заморозки.")
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = days,
                        onValueChange = { days = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Срок заморозки, дней") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.freezeMembership(m.id, days.toIntOrNull() ?: 0) { }
                    freezing = null
                }) { Text("Заморозить") }
            },
            dismissButton = { TextButton(onClick = { freezing = null }) { Text("Отмена") } }
        )
    }

    deleting?.let { m ->
        ConfirmDialog(
            title = "Удаление абонемента",
            text = "Вы действительно хотите удалить абонемент «${m.typeName}» клиента ${m.clientFio}? Связанные платежи будут удалены.",
            onConfirm = {
                vm.deleteMembership(m.id) { }
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

/** Диалог выбора клиента (поиск по ФИО) */
@Composable
private fun ClientPickerDialog(
    vm: AdminViewModel,
    onDismiss: () -> Unit,
    onPicked: (ClientRow) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val all by vm.allClients.collectAsState()
    val clients = if (search.isBlank()) all else all.filter {
        it.fioFull.contains(search, ignoreCase = true) || it.cardNumber?.contains(search) == true
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выбор клиента") },
        text = {
            Column {
                SearchField(search, { search = it }, hint = "Поиск по ФИО")
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(clients, key = { it.id }) { c ->
                        Card(
                            onClick = { onPicked(c) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(c.fioFull, fontWeight = FontWeight.Medium)
                                Text(
                                    "Карта ${c.cardNumber ?: "—"} • ${c.phone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

/** Выбор способа оплаты */
@Composable
internal fun PaymentMethodDialog(
    title: String,
    text: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var method by remember { mutableStateOf(PaymentMethod.CASH) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Text(text)
                Spacer(Modifier.height(10.dp))
                DropdownField(
                    label = "Способ оплаты",
                    options = listOf(PaymentMethod.CASH, PaymentMethod.CARD, PaymentMethod.ONLINE),
                    selected = method,
                    optionLabel = { it },
                    onSelect = { method = it }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(method) }) { Text("Подтвердить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
