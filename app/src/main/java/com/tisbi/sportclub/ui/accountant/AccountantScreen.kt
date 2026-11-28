package com.tisbi.sportclub.ui.accountant

import android.content.Intent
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
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tisbi.sportclub.data.UserRow
import com.tisbi.sportclub.ui.common.StatusChip
import com.tisbi.sportclub.ui.common.fmtDateTimeHuman
import com.tisbi.sportclub.ui.common.money
import com.tisbi.sportclub.ui.viewmodel.AccountantViewModel
import kotlinx.coroutines.launch

/** Интерфейс бухгалтерии: платежи и финансовая отчётность */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountantScreen(user: UserRow, onLogout: () -> Unit) {
    val vm: AccountantViewModel = viewModel()
    var tab by remember { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun notify(message: String) {
        scope.launch { snackbar.showSnackbar(message) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Бухгалтерия") },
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
                    icon = { Icon(Icons.Default.RequestQuote, null) },
                    label = { Text("Платежи") }
                )
                NavigationBarItem(
                    selected = tab == 1, onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.Summarize, null) },
                    label = { Text("Отчёты") }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            if (tab == 0) PaymentsTab(vm) else ReportsTab(vm) { notify(it) }
        }
    }
}

@Composable
private fun PaymentsTab(vm: AccountantViewModel) {
    val period by vm.periodState.collectAsState()
    val payments by vm.payments.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = period == 0, onClick = { vm.setPeriod(0) }, label = { Text("Все") })
            FilterChip(selected = period == 1, onClick = { vm.setPeriod(1) }, label = { Text("Сегодня") })
            FilterChip(selected = period == 2, onClick = { vm.setPeriod(2) }, label = { Text("Неделя") })
            FilterChip(selected = period == 3, onClick = { vm.setPeriod(3) }, label = { Text("Месяц") })
        }
        Spacer(Modifier.height(10.dp))
        if (payments.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Платежи не найдены", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(payments, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(p.clientFio, fontWeight = FontWeight.Medium)
                                StatusChip(p.status ?: "")
                            }
                            Text(
                                "${p.typeName ?: "—"} • ${fmtDateTimeHuman(p.paymentDate)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    p.paymentMethod ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    money(p.amount),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Финансовый отчёт за период с выгрузкой CSV */
@Composable
private fun ReportsTab(vm: AccountantViewModel, notify: (String) -> Unit) {
    val context = LocalContext.current
    val period by vm.periodState.collectAsState()
    val total by vm.reportTotal.collectAsState()
    val byMethod by vm.reportByMethod.collectAsState()
    val byType by vm.reportByType.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = period == 1, onClick = { vm.setPeriod(1) }, label = { Text("Неделя") })
            FilterChip(selected = period == 3, onClick = { vm.setPeriod(3) }, label = { Text("Месяц") })
            FilterChip(selected = period == 0, onClick = { vm.setPeriod(0) }, label = { Text("Все") })
        }

        Card(
            Modifier.fillMaxWidth().padding(vertical = 14.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "Общая сумма поступлений",
                    color = Color(0xFFB8B8D8),
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    money(total.total),
                    color = Color(0xFFFFD700),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Платежей: ${total.count} • ${vm.periodLabel()}",
                    color = Color(0xFFB8B8D8),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Text("По способам оплаты", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        byMethod.forEach { row ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(row.label)
                Text(money(row.total), fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("По типам абонементов", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        byType.forEach { row ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(row.label)
                Text(money(row.total), fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(20.dp))
        OutlinedButton(
            onClick = {
                // Выгрузка отчёта в CSV для передачи в бухгалтерские программы
                val csv = buildString {
                    appendLine("Финансовый отчёт ИС Спортивный клуб")
                    appendLine("Период;${vm.periodLabel()}")
                    appendLine()
                    appendLine("Способ оплаты;Сумма")
                    byMethod.forEach { row -> appendLine("${row.label};${(row.total ?: 0.0).toInt()}") }
                    appendLine()
                    appendLine("Тип абонемента;Сумма")
                    byType.forEach { row -> appendLine("${row.label};${(row.total ?: 0.0).toInt()}") }
                    appendLine()
                    appendLine("ИТОГО;${(total.total ?: 0.0).toInt()}")
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Финансовый отчёт спортивного клуба")
                    putExtra(Intent.EXTRA_TEXT, csv)
                }
                context.startActivity(Intent.createChooser(intent, "Отправить отчёт"))
                notify("Отчёт сформирован. Выберите способ сохранения.")
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.PictureAsPdf, null)
            Spacer(Modifier.padding(4.dp))
            Text("Выгрузить отчёт (CSV)")
        }
    }
}
