package com.tisbi.sportclub.ui.admin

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tisbi.sportclub.data.ClientEntity
import com.tisbi.sportclub.data.ClientRow
import com.tisbi.sportclub.data.MembershipTypeEntity
import com.tisbi.sportclub.data.PaymentMethod
import com.tisbi.sportclub.data.UserRow
import com.tisbi.sportclub.repo.OpResult
import com.tisbi.sportclub.ui.common.ConfirmDialog
import com.tisbi.sportclub.ui.common.EmptyState
import com.tisbi.sportclub.ui.common.SearchField
import com.tisbi.sportclub.ui.common.StatusChip
import com.tisbi.sportclub.ui.common.fmtDate
import com.tisbi.sportclub.ui.common.fmtDateHuman
import com.tisbi.sportclub.ui.common.fmtDateTimeHuman
import com.tisbi.sportclub.ui.common.money
import com.tisbi.sportclub.ui.viewmodel.AdminViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Интерфейс администратора клуба */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(user: UserRow, onLogout: () -> Unit) {
    val vm: AdminViewModel = viewModel()
    var tab by remember { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun notify(message: String) {
        scope.launch { snackbar.showSnackbar(message) }
    }

    val tabs = listOf(
        "Клиенты" to Icons.Default.Person,
        "Тренеры" to Icons.Default.SportsMartialArts,
        "Занятия" to Icons.Default.CalendarMonth,
        "Абонементы" to Icons.Default.CreditCard,
        "Ещё" to Icons.Default.Menu
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Спортивный клуб — администратор") },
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
                tabs.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Icon(t.second, contentDescription = null) },
                        label = { Text(t.first, maxLines = 1) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                0 -> ClientsTab(vm) { notify(it) }
                1 -> TrainersTab(vm) { notify(it) }
                2 -> SessionsTab(vm) { notify(it) }
                3 -> MembershipsAdminTab(vm) { notify(it) }
                else -> MoreTab(vm, onLogout) { notify(it) }
            }
        }
    }
}

// ----------------------------------------------------------------------
// Модуль «Управление клиентами»
// ----------------------------------------------------------------------

@Composable
internal fun ClientsTab(vm: AdminViewModel, notify: (String) -> Unit) {
    val search by vm.clientsSearchState.collectAsState()
    val clients by vm.clients.collectAsState()
    var editing by remember { mutableStateOf<ClientEntity?>(null) }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var creating by remember { mutableStateOf(false) }
    var opened by remember { mutableStateOf<ClientRow?>(null) }
    var deleting by remember { mutableStateOf<ClientRow?>(null) }

    // Загрузка полной карточки по идентификатору для формы редактирования
    LaunchedEffect(editingId) {
        editingId?.let { id -> vm.clientById(id)?.let { editing = it } }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SearchField(search, { vm.setClientsSearch(it) }, hint = "Поиск по фамилии, телефону или карте")
        Spacer(Modifier.height(12.dp))
        if (clients.isEmpty()) {
            EmptyState("Клиенты не найдены")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(clients, key = { it.id }) { c ->
                    Card(
                        onClick = { opened = c },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(c.fioFull, fontWeight = FontWeight.Medium)
                                    Text(
                                        "Карта ${c.cardNumber ?: "—"} • ${c.phone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (c.activeEnd != null) StatusChip("Активен до ${fmtDate(c.activeEnd)}")
                                else StatusChip("Без абонемента")
                            }
                        }
                    }
                }
            }
        }
    }

    Box(Modifier.fillMaxSize().padding(end = 20.dp, bottom = 30.dp), Alignment.BottomEnd) {
        ExtendedFloatingActionButton(
            onClick = { creating = true },
            icon = { Icon(Icons.Default.Add, null) },
            text = { Text("Создать учётную запись") }
        )
    }

    if (creating) {
        ClientFormDialog(
            vm = vm,
            initial = null,
            onDismiss = { creating = false },
            onSaved = { creating = false }
        )
    }

    editing?.let { edit ->
        ClientFormDialog(
            vm = vm,
            initial = edit,
            onDismiss = { editing = null; editingId = null },
            onSaved = { editing = null; editingId = null }
        )
    }

    opened?.let { row ->
        ClientCardDialog(
            vm = vm,
            row = row,
            onEdit = { editingId = it; opened = null },
            onDelete = { deleting = it; opened = null },
            onClose = { opened = null }
        )
    }

    deleting?.let { c ->
        ConfirmDialog(
            title = "Удаление клиента",
            text = "Вы действительно хотите удалить клиента «${c.fio}»? Будут удалены его абонементы, записи и платежи.",
            onConfirm = {
                vm.deleteClient(c.id) { }
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

// ----------------------------------------------------------------------
// Форма создания/редактирования клиента с валидацией
// ----------------------------------------------------------------------

@Composable
internal fun ClientFormDialog(
    vm: AdminViewModel,
    initial: ClientEntity?,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    var lastName by remember { mutableStateOf(initial?.lastName ?: "") }
    var firstName by remember { mutableStateOf(initial?.firstName ?: "") }
    var middleName by remember { mutableStateOf(initial?.middleName ?: "") }
    var gender by remember { mutableStateOf(initial?.gender ?: "м") }
    var birthDate by remember { mutableStateOf(initial?.birthDate?.let { LocalDate.parse(it) }) }
    var phone by remember { mutableStateOf(initial?.phone ?: "+7 (") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var cardNumber by remember { mutableStateOf(initial?.cardNumber) }

    LaunchedEffect(cardNumber) {
        if (cardNumber == null) cardNumber = vm.nextCardNumber()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) "Новая учётная запись клиента" else "Редактирование клиента")
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (error != null) {
                    Text(
                        error!!, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { value -> lastName = value.take(30) },
                    label = { Text("Фамилия *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { value -> firstName = value.take(30) },
                    label = { Text("Имя *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                OutlinedTextField(
                    value = middleName,
                    onValueChange = { value -> middleName = value.take(30) },
                    label = { Text("Отчество") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = gender == "м",
                        onClick = { gender = "м" },
                        label = { Text("мужской") }
                    )
                    FilterChip(
                        selected = gender == "ж",
                        onClick = { gender = "ж" },
                        label = { Text("женский") }
                    )
                }
                PhoneField(phone, { value -> phone = value })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { value -> email = value.take(150) },
                    label = { Text("Электронная почта *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )
                com.tisbi.sportclub.ui.common.DatePickerField(
                    label = "Дата рождения *",
                    value = birthDate,
                    onChange = { birthDate = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val err = validateClientForm(lastName, firstName, middleName, phone, email, birthDate)
                    if (err != null) {
                        error = err
                    } else {
                        val client = ClientEntity(
                            id = initial?.id ?: 0,
                            lastName = lastName.trim(),
                            firstName = firstName.trim(),
                            middleName = middleName.trim().ifBlank { null },
                            gender = gender,
                            birthDate = birthDate.toString(),
                            phone = phone,
                            email = email.trim().ifBlank { null },
                            cardNumber = cardNumber ?: "СК-000001",
                            registrationDate = initial?.registrationDate ?: LocalDate.now().toString()
                        )
                        if (initial == null) {
                            vm.insertClient(client, "1234") { }
                        } else {
                            vm.updateClient(client) { }
                        }
                        onSaved()
                    }
                }
            ) { Text(if (initial == null) "Создать" else "Подтвердить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

/** Поле телефона с маской +7 (XXX) XXX-XX-XX */
@Composable
internal fun PhoneField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onChange(maskPhone(input)) },
        label = { Text("Телефон *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

internal fun maskPhone(input: String): String {
    val digits = input.filter { it.isDigit() }
        .let { if (it.startsWith("8")) "7" + it.drop(1) else it }
        .take(11)
        .let { if (it.isEmpty()) "" else if (it[0] != '7') "7$it" else it }
    if (digits.length <= 1) return "+7 ("
    val sb = StringBuilder("+7 (")
    sb.append(digits.substring(1, minOf(4, digits.length)))
    if (digits.length >= 4) sb.append(") ")
    if (digits.length >= 7) {
        sb.append(digits.substring(4, 7))
        sb.append("-")
    } else if (digits.length > 4) sb.append(digits.substring(4))
    if (digits.length >= 9) {
        sb.append(digits.substring(7, 9))
        sb.append("-")
    } else if (digits.length > 7) sb.append(digits.substring(7))
    if (digits.length >= 11) sb.append(digits.substring(9, 11))
    else if (digits.length > 9) sb.append(digits.substring(9))
    return sb.toString()
}

/** Проверка данных клиента по правилам интерфейса; текст ошибки или null */
internal fun validateClientForm(
    lastName: String,
    firstName: String,
    middleName: String,
    phone: String,
    email: String,
    birthDate: LocalDate?
): String? {
    val nameRegex = Regex("^[А-ЯЁA-Z][а-яёa-z-]{1,29}$")
    if (lastName.isBlank()) return "Заполните фамилию"
    if (!nameRegex.matches(lastName)) return "Фамилия: только буквы, до 30 символов, первая заглавная"
    if (firstName.isBlank()) return "Заполните имя"
    if (!nameRegex.matches(firstName)) return "Имя: только буквы, до 30 символов, первая заглавная"
    if (middleName.isNotBlank() && !nameRegex.matches(middleName)) {
        return "Отчество: только буквы, до 30 символов, первая заглавная"
    }
    if (phone.filter { ch -> ch.isDigit() }.length != 11) return "Номер должен содержать 11 цифр"
    if (email.isNotBlank() && !Regex("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$").matches(email)) {
        return "Неверный или некорректный e-mail"
    }
    if (birthDate == null) return "Укажите дату рождения"
    if (birthDate.isAfter(LocalDate.now())) return "Дата рождения не может быть больше текущей даты"
    return null
}

// ----------------------------------------------------------------------
// Карточка клиента: данные, история абонементов и посещений
// ----------------------------------------------------------------------

@Composable
private fun ClientCardDialog(
    vm: AdminViewModel,
    row: ClientRow,
    onEdit: (Long) -> Unit,
    onDelete: (ClientRow) -> Unit,
    onClose: () -> Unit
) {
    val memberships by vm.clientMemberships(row.id).collectAsState()
    val visits by vm.clientVisits(row.id).collectAsState()
    var showPurchase by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(row.fioFull) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                com.tisbi.sportclub.ui.common.KeyValueRow("Номер карты", row.cardNumber ?: "—")
                com.tisbi.sportclub.ui.common.KeyValueRow("Пол", if (row.gender == "ж") "женский" else "мужской")
                com.tisbi.sportclub.ui.common.KeyValueRow("Дата рождения", fmtDateHuman(row.birthDate))
                com.tisbi.sportclub.ui.common.KeyValueRow("Телефон", row.phone)
                com.tisbi.sportclub.ui.common.KeyValueRow("Почта", row.email ?: "—")
                com.tisbi.sportclub.ui.common.KeyValueRow("Дата регистрации", fmtDate(row.registrationDate))

                Text(
                    "Абонементы (${memberships.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
                memberships.forEach { m ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(m.typeName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            Text(
                                "${fmtDate(m.startDate)} — ${fmtDate(m.endDate)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusChip(m.status ?: "")
                    }
                }

                Text(
                    "Посещения (${visits.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
                visits.take(8).forEach { v ->
                    Text(
                        "• ${if (v.sessionName.isNullOrBlank()) "Свободное посещение" else v.sessionName} — " +
                                "${fmtDateTimeHuman(v.startDateTime)} (${v.status})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = { onEdit(row.id) }) { Text("Изменить") }
                TextButton(onClick = { showPurchase = true }) { Text("Абонемент") }
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onDelete(row) }) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onClose) { Text("Закрыть") }
            }
        }
    )

    if (showPurchase) {
        PurchaseForClientDialog(
            vm = vm,
            client = row,
            onDismiss = { showPurchase = false }
        )
    }
}

// ----------------------------------------------------------------------
// Оформление абонемента администратором
// ----------------------------------------------------------------------

@Composable
internal fun PurchaseForClientDialog(
    vm: AdminViewModel,
    client: ClientRow,
    onDismiss: () -> Unit
) {
    val types by vm.membershipTypes.collectAsState()
    var typeId by remember { mutableStateOf<Long?>(null) }
    var method by remember { mutableStateOf(PaymentMethod.CASH) }
    var error by remember { mutableStateOf<String?>(null) }
    var close by remember { mutableStateOf(false) }

    LaunchedEffect(close) {
        if (close) onDismiss()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Оформление абонемента") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(client.fioFull, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(10.dp))
                com.tisbi.sportclub.ui.common.DropdownField(
                    label = "Тип абонемента",
                    options = types,
                    selected = types.firstOrNull { it.id == typeId },
                    optionLabel = { "${it.typeName} (${it.duration} дн., ${money(it.price)})" },
                    onSelect = { typeId = it.id; error = null }
                )
                Spacer(Modifier.height(10.dp))
                com.tisbi.sportclub.ui.common.DropdownField(
                    label = "Способ оплаты",
                    options = listOf(PaymentMethod.CASH, PaymentMethod.CARD, PaymentMethod.ONLINE),
                    selected = method,
                    optionLabel = { it },
                    onSelect = { method = it }
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (typeId == null) {
                    error = "Выберите тип абонемента"
                } else {
                    vm.purchaseFor(client.id, typeId!!, method) { }
                    close = true
                }
            }) { Text("Оформить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
