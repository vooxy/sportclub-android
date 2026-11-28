@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.tisbi.sportclub.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tisbi.sportclub.data.*
import com.tisbi.sportclub.repo.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel-и по ролям приложения. Каждая связывает экраны со слоем
 * данных: превращает потоки Flow репозиториев в состояния StateFlow,
 * на которые подписаны экраны Compose, и выполняет операции записи
 * в viewModelScope вне главного потока.
 */

private fun <T> AndroidViewModel.toState(flow: kotlinx.coroutines.flow.Flow<T>, initial: T): StateFlow<T> =
    flow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

// ----------------------------------------------------------------------
// Вход
// ----------------------------------------------------------------------

/** Результат входа: пользователь или текст ошибки */
sealed class LoginResult {
    data class Success(val user: UserRow) : LoginResult()
    data class Failure(val message: String) : LoginResult()
}

class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = UsersRepo(AppDatabase.get(app).dao())

    fun login(login: String, password: String, onResult: (LoginResult) -> Unit) {
        viewModelScope.launch {
            val user = repo.login(login, password)
            if (user == null) onResult(LoginResult.Failure("Неверный логин или пароль"))
            else onResult(LoginResult.Success(user))
        }
    }
}

// ----------------------------------------------------------------------
// Клиент
// ----------------------------------------------------------------------

class ClientViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).dao()
    private val memberships = MembershipRepo(dao)
    private val attendance = AttendanceRepo(dao)
    private val schedule = ScheduleRepo(dao)

    /** Идентификатор клиента, привязанного к учётной записи */
    private val clientId = MutableStateFlow(0L)

    fun setClient(id: Long) {
        clientId.value = id
    }

    /** Профиль клиента */
    val client: StateFlow<ClientEntity?> = toState(
        clientId.flatMapLatest { id ->
            if (id == 0L) kotlinx.coroutines.flow.flowOf(null)
            else dao.observeClient(id)
        }, null
    )

    /** Действующий абонемент (null – отсутствует) */
    val activeMembership: StateFlow<ActiveMembershipRow?> = toState(
        clientId.flatMapLatest { id ->
            if (id == 0L) kotlinx.coroutines.flow.flowOf(null)
            else memberships.observeActive(id)
        }, null
    )

    /** История абонементов клиента */
    val myMemberships: StateFlow<List<ClientMembershipRow>> = toState(
        clientId.flatMapLatest { id ->
            if (id == 0L) kotlinx.coroutines.flow.flowOf(emptyList())
            else memberships.observeForClient(id)
        }, emptyList()
    )

    /** Предстоящие записи */
    val upcoming: StateFlow<List<BookingRow>> = toState(
        clientId.flatMapLatest { id ->
            if (id == 0L) kotlinx.coroutines.flow.flowOf(emptyList())
            else attendance.observeUpcoming(id)
        }, emptyList()
    )

    /** История посещений */
    val history: StateFlow<List<BookingRow>> = toState(
        clientId.flatMapLatest { id ->
            if (id == 0L) kotlinx.coroutines.flow.flowOf(emptyList())
            else attendance.observeHistory(id)
        }, emptyList()
    )

    /** Идентификаторы занятий, на которые клиент уже записан */
    val bookedSessionIds: StateFlow<List<Long>> = toState(
        clientId.flatMapLatest { id ->
            if (id == 0L) kotlinx.coroutines.flow.flowOf(emptyList())
            else attendance.observeBookedSessionIds(id)
        }, emptyList()
    )

    /** Фильтр расписания по типу занятия (0 – все типы) */
    private val typeFilter = MutableStateFlow(0L)
    val typeFilterState = typeFilter.asStateFlow()

    fun setTypeFilter(typeId: Long) {
        typeFilter.value = typeId
    }

    /** Расписание занятий с учётом фильтра типа */
    val sessions: StateFlow<List<SessionRow>> = toState(
        typeFilter.flatMapLatest { typeId -> schedule.observe(typeId = typeId) },
        emptyList()
    )

    /** Справочник типов занятий для фильтра */
    val sessionTypes: StateFlow<List<SessionTypeEntity>> =
        toState(dao.observeSessionTypes(), emptyList())

    /** Справочник типов абонементов для покупки */
    val membershipTypes: StateFlow<List<MembershipTypeEntity>> =
        toState(dao.observeMembershipTypes(), emptyList())

    fun book(sessionId: Long, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = attendance.book(clientId.value, sessionId)) {
                is OpResult.Ok -> onDone("Вы записаны на занятие. Талон доступен в разделе «Записи».")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun cancel(attendanceId: Long, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = attendance.cancel(attendanceId)) {
                is OpResult.Ok -> onDone("Запись отменена")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun purchase(typeId: Long, method: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = memberships.purchase(clientId.value, typeId, method)) {
                is OpResult.Ok -> onDone("Абонемент оплачен и активирован. Чек сформирован.")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }
}

// ----------------------------------------------------------------------
// Администратор
// ----------------------------------------------------------------------

class AdminViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).dao()
    private val clientsRepo = ClientsRepo(dao)
    private val trainersRepo = TrainersRepo(dao)
    private val scheduleRepo = ScheduleRepo(dao)
    private val membershipsRepo = MembershipRepo(dao)
    private val paymentsRepo = PaymentsRepo(dao)
    private val typesRepo = TypesRepo(dao)
    private val attendanceRepo = AttendanceRepo(dao)
    private val usersRepo = UsersRepo(dao)

    // ---- Клиенты ----
    private val clientsSearch = MutableStateFlow("")
    val clientsSearchState = clientsSearch.asStateFlow()

    fun setClientsSearch(value: String) {
        clientsSearch.value = value
    }

    val clients: StateFlow<List<ClientRow>> = toState(
        clientsSearch.flatMapLatest { clientsRepo.observe(it) }, emptyList()
    )

    /** Все клиенты без объединений – для выбора при оформлении */
    val allClients: StateFlow<List<ClientRow>> = toState(clientsRepo.observeAll(), emptyList())

    suspend fun clientById(id: Long): ClientEntity? = clientsRepo.byId(id)
    suspend fun nextCardNumber(): String = clientsRepo.nextCardNumber()

    fun insertClient(client: ClientEntity, password: String?, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = clientsRepo.insert(client, password)) {
                is OpResult.Ok -> onDone(
                    "Клиент «${client.lastName} ${client.firstName.substring(0, 1)}.» зарегистрирован. Номер карты: ${client.cardNumber}"
                )
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun updateClient(client: ClientEntity, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = clientsRepo.update(client)) {
                is OpResult.Ok -> onDone("Данные клиента «${client.fio}» обновлены")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun deleteClient(id: Long, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = clientsRepo.delete(id)) {
                is OpResult.Ok -> onDone("Клиент удалён")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    /** Абонементы и посещения конкретного клиента (карточка) */
    fun clientMemberships(id: Long): StateFlow<List<ClientMembershipRow>> =
        toState(membershipsRepo.observeForClient(id), emptyList())

    fun clientVisits(id: Long): StateFlow<List<BookingRow>> =
        toState(attendanceRepo.observeHistory(id), emptyList())

    fun purchaseFor(clientId: Long, typeId: Long, method: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = membershipsRepo.purchase(clientId, typeId, method)) {
                is OpResult.Ok -> onDone("Абонемент оформлен, чек сформирован")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    // ---- Тренеры ----
    private val trainersSearch = MutableStateFlow("")
    val trainersSearchState = trainersSearch.asStateFlow()

    fun setTrainersSearch(value: String) {
        trainersSearch.value = value
    }

    val trainers: StateFlow<List<TrainerEntity>> = toState(
        trainersSearch.flatMapLatest { trainersRepo.observe(it) }, emptyList()
    )

    suspend fun trainerById(id: Long): TrainerEntity? = trainersRepo.byId(id)

    fun insertTrainer(trainer: TrainerEntity, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = trainersRepo.insert(trainer)) {
                is OpResult.Ok -> onDone("Тренер «${trainer.fio}» добавлен")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun updateTrainer(trainer: TrainerEntity, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = trainersRepo.update(trainer)) {
                is OpResult.Ok -> onDone("Данные тренера обновлены")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun deleteTrainer(id: Long, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = trainersRepo.delete(id)) {
                is OpResult.Ok -> onDone("Тренер удалён")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    // ---- Занятия ----
    private val sessionsHall = MutableStateFlow("")
    private val sessionsPast = MutableStateFlow(false)
    val sessionsHallState = sessionsHall.asStateFlow()
    val sessionsPastState = sessionsPast.asStateFlow()

    fun setSessionsHall(hall: String) {
        sessionsHall.value = hall
    }

    fun setSessionsPast(value: Boolean) {
        sessionsPast.value = value
    }

    val sessions: StateFlow<List<SessionRow>> = toState(
        kotlinx.coroutines.flow.combine(sessionsHall, sessionsPast) { hall, past -> hall to past }
            .flatMapLatest { (hall, past) -> scheduleRepo.observe(hall = hall, includePast = past) },
        emptyList()
    )

    suspend fun sessionById(id: Long): WorkoutSessionEntity? = scheduleRepo.byId(id)
    suspend fun bookedCount(sessionId: Long): Int = scheduleRepo.bookedCount(sessionId)

    fun insertSession(session: WorkoutSessionEntity, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = scheduleRepo.insert(session)) {
                is OpResult.Ok -> onDone("Занятие добавлено в расписание")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun updateSession(session: WorkoutSessionEntity, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = scheduleRepo.update(session)) {
                is OpResult.Ok -> onDone("Занятие обновлено")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun deleteSession(id: Long, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = scheduleRepo.delete(id)) {
                is OpResult.Ok -> onDone("Занятие удалено из расписания")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    // ---- Абонементы ----
    private val membershipsSearch = MutableStateFlow("")
    val membershipsSearchState = membershipsSearch.asStateFlow()

    fun setMembershipsSearch(value: String) {
        membershipsSearch.value = value
    }

    val memberships: StateFlow<List<MembershipRow>> = toState(
        membershipsSearch.flatMapLatest { membershipsRepo.observe(it) }, emptyList()
    )

    fun renewMembership(id: Long, method: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = membershipsRepo.renew(id, method)) {
                is OpResult.Ok -> onDone("Абонемент продлён, чек сформирован")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun freezeMembership(id: Long, days: Int, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = membershipsRepo.freeze(id, days)) {
                is OpResult.Ok -> onDone("Абонемент заморожен")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun closeMembership(id: Long, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = membershipsRepo.setStatus(id, MembershipStatus.CLOSED)) {
                is OpResult.Ok -> onDone("Абонемент закрыт")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun deleteMembership(id: Long, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = membershipsRepo.delete(id)) {
                is OpResult.Ok -> onDone("Абонемент удалён")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    // ---- Платежи ----
    /** Период журнала: 0 – все, 1 – сегодня, 2 – неделя, 3 – месяц */
    private val paymentsPeriod = MutableStateFlow(1)
    val paymentsPeriodState = paymentsPeriod.asStateFlow()

    fun setPaymentsPeriod(period: Int) {
        paymentsPeriod.value = period
    }

    private fun periodBounds(period: Int): Pair<String, String> = when (period) {
        1 -> java.time.LocalDate.now().toString() to ""
        2 -> java.time.LocalDate.now().minusDays(7).toString() to ""
        3 -> java.time.LocalDate.now().minusMonths(1).toString() to ""
        else -> "" to ""
    }

    val payments: StateFlow<List<PaymentRow>> = toState(
        paymentsPeriod.flatMapLatest { p ->
            val (from, to) = periodBounds(p)
            paymentsRepo.observe(from, to)
        }, emptyList()
    )

    fun deletePayment(id: Long, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = paymentsRepo.delete(id)) {
                is OpResult.Ok -> onDone("Платёж удалён")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    // ---- Турникет ----
    val accessLog: StateFlow<List<AccessRow>> = toState(attendanceRepo.observeAccessLog(), emptyList())
    val sampleCards: StateFlow<List<String>> = toState(attendanceRepo.observeSampleCards(), emptyList())

    fun gymEntry(card: String, onDone: (Pair<Boolean, String>) -> Unit) {
        viewModelScope.launch {
            when (val result = attendanceRepo.registerGymEntry(card)) {
                is OpResult.Ok -> onDone(true to "Проход разрешён. Посещение зарегистрировано.")
                is OpResult.Error -> onDone(false to result.message)
            }
        }
    }

    // ---- Справочники типов ----
    val sessionTypes: StateFlow<List<SessionTypeEntity>> =
        toState(typesRepo.observeSessionTypes(), emptyList())
    val membershipTypes: StateFlow<List<MembershipTypeEntity>> =
        toState(typesRepo.observeMembershipTypes(), emptyList())

    fun insertSessionType(name: String, price: Double, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = typesRepo.insertSessionType(name, price)) {
                is OpResult.Ok -> onDone("Тип занятия добавлен")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun deleteSessionType(id: Long, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = typesRepo.deleteSessionType(id)) {
                is OpResult.Ok -> onDone("Тип занятия удалён")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun insertMembershipType(type: MembershipTypeEntity, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = typesRepo.insertMembershipType(type)) {
                is OpResult.Ok -> onDone("Тип абонемента добавлен")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun updateMembershipType(type: MembershipTypeEntity, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = typesRepo.updateMembershipType(type)) {
                is OpResult.Ok -> onDone("Тип абонемента обновлён")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }

    fun deleteMembershipType(id: Long, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = typesRepo.deleteMembershipType(id)) {
                is OpResult.Ok -> onDone("Тип абонемента удалён")
                is OpResult.Error -> onDone(result.message)
            }
        }
    }
}

// ----------------------------------------------------------------------
// Тренер
// ----------------------------------------------------------------------

class TrainerViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).dao()
    private val scheduleRepo = ScheduleRepo(dao)
    private val attendanceRepo = AttendanceRepo(dao)

    private val trainerId = MutableStateFlow(0L)
    private val showPast = MutableStateFlow(false)

    fun setTrainer(id: Long) {
        trainerId.value = id
    }

    val pastState = showPast.asStateFlow()

    fun setPast(value: Boolean) {
        showPast.value = value
    }

    /** Свои занятия (предстоящие или проведённые) */
    val sessions: StateFlow<List<SessionRow>> = toState(
        kotlinx.coroutines.flow.combine(trainerId, showPast) { id, past -> id to past }
            .flatMapLatest { (id, past) ->
                if (id == 0L) kotlinx.coroutines.flow.flowOf(emptyList())
                else scheduleRepo.observe(trainerId = id, includePast = past)
            }, emptyList()
    )

    fun sessionClients(sessionId: Long): StateFlow<List<SessionClientRow>> =
        toState(attendanceRepo.observeSessionClients(sessionId), emptyList())

    fun markVisited(attendanceId: Long, visited: Boolean, clientFio: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            when (val result = attendanceRepo.markVisited(attendanceId, visited)) {
                is OpResult.Ok -> onDone(
                    if (visited) "Отмечено: $clientFio пришёл" else "Отметка снята: $clientFio"
                )
                is OpResult.Error -> onDone(result.message)
            }
        }
    }
}

// ----------------------------------------------------------------------
// Бухгалтерия
// ----------------------------------------------------------------------

class AccountantViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).dao()
    private val paymentsRepo = PaymentsRepo(dao)

    /** Период журнала и отчёта: 0 – все, 1 – сегодня, 2 – неделя, 3 – месяц */
    private val period = MutableStateFlow(2)
    val periodState = period.asStateFlow()

    fun setPeriod(value: Int) {
        period.value = value
    }

    private fun bounds(p: Int): Pair<String, String> = when (p) {
        1 -> java.time.LocalDate.now().toString() to ""
        2 -> java.time.LocalDate.now().minusDays(7).toString() to ""
        3 -> java.time.LocalDate.now().minusMonths(1).toString() to ""
        else -> "" to ""
    }

    val payments: StateFlow<List<PaymentRow>> = toState(
        period.flatMapLatest { p ->
            val (from, to) = bounds(p)
            paymentsRepo.observe(from, to)
        }, emptyList()
    )

    val reportTotal: StateFlow<ReportTotalRow> = toState(
        period.flatMapLatest { p ->
            val (from, to) = bounds(p)
            paymentsRepo.observeTotal(from, to)
        }, ReportTotalRow(0.0, 0)
    )

    val reportByMethod: StateFlow<List<GroupTotalRow>> = toState(
        period.flatMapLatest { p ->
            val (from, to) = bounds(p)
            paymentsRepo.observeByMethod(from, to)
        }, emptyList()
    )

    val reportByType: StateFlow<List<GroupTotalRow>> = toState(
        period.flatMapLatest { p ->
            val (from, to) = bounds(p)
            paymentsRepo.observeByType(from, to)
        }, emptyList()
    )

    /** Диапазон отчёта для подписи на экране */
    fun periodLabel(): String {
        val (from, to) = bounds(period.value)
        return from.ifEmpty { "с самого начала" } + (to.takeIf { it.isNotEmpty() }?.let { " по $it" } ?: "")
    }
}
