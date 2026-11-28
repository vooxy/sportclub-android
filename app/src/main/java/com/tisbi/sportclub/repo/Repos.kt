package com.tisbi.sportclub.repo


import com.tisbi.sportclub.data.*
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Репозитории ИС «Спортивный клуб» – уровень бизнес-логики над DAO.
 *
 * Репозитории выполняют проверки правил предметной области до обращения
 * к базе и скрывают от ViewModel подробности SQL-доступа. Чтения
 * возвращают наблюдаемые потоки Flow из DAO; операции записи –
 * приостанавливаемые функции. Триггеры SQLite остаются последним
 * рубежом защиты данных: если правило всё же нарушено, текст ошибки
 * триггера передаётся на экран.
 */

private val DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd")
private val DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

fun todayStr(): String = LocalDate.now().format(DATE)
fun nowStr(): String = LocalDateTime.now().format(DATETIME)

/** Результат операции: Ok или сообщение об ошибке */
sealed class OpResult {
    data object Ok : OpResult()
    data class Error(val message: String) : OpResult()
}

fun sha256(text: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest(text.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }

/** Чистое сообщение об ошибке SQLite без служебного префикса */
private fun cleanError(e: Exception): String {
    val msg = e.message ?: "Операция отклонена базой данных"
    return msg.substringAfter(":", msg).trim().ifEmpty { msg }
}

/** Выполняет операцию записи, преобразуя исключение SQLite в сообщение */
private suspend fun runOp(block: suspend () -> Unit): OpResult = try {
    block()
    OpResult.Ok
} catch (e: Exception) {
    OpResult.Error(cleanError(e))
}

// ----------------------------------------------------------------------
// Пользователи (авторизация)
// ----------------------------------------------------------------------

class UsersRepo(private val dao: AppDao) {

    suspend fun login(login: String, password: String): UserRow? =
        dao.findUser(login.trim(), sha256(password))

    /** Создание учётной записи клиента вместе с регистрацией */
    suspend fun createClientAccount(clientId: Long, login: String, password: String, fio: String) {
        dao.insertUser(
            UserEntity(
                login = login,
                passwordHash = sha256(password),
                role = Roles.CLIENT,
                idClient = clientId,
                idTrainer = null,
                fullName = fio
            )
        )
    }
}

// ----------------------------------------------------------------------
// Клиенты
// ----------------------------------------------------------------------

class ClientsRepo(private val dao: AppDao) {

    fun observe(search: String): Flow<List<ClientRow>> = dao.observeClients(search)
    fun observeAll(): Flow<List<ClientRow>> = dao.observeAllClients()

    suspend fun byId(id: Long): ClientEntity? = dao.clientById(id)

    /** Номер карты следующего клиента */
    suspend fun nextCardNumber(): String =
        "СК-%06d".format(dao.clientCount() + 1)

    suspend fun insert(client: ClientEntity, accountPassword: String?): OpResult = runOp {
        val id = dao.insertClient(client)
        if (accountPassword != null) {
            val login = "client$id"
            UsersRepo(dao).createClientAccount(
                id, login,
                client.phone.filter { it.isDigit() }.takeLast(4).ifBlank { accountPassword },
                "${client.lastName} ${client.firstName}"
            )
        }
    }

    suspend fun update(client: ClientEntity): OpResult = runOp { dao.updateClient(client) }

    /** Полное удаление клиента и связанных данных (транзакция DAO) */
    suspend fun delete(id: Long): OpResult = runOp { dao.deleteClientCompletely(id) }
}

// ----------------------------------------------------------------------
// Тренеры
// ----------------------------------------------------------------------

class TrainersRepo(private val dao: AppDao) {

    fun observe(search: String): Flow<List<TrainerEntity>> = dao.observeTrainers(search)

    suspend fun byId(id: Long): TrainerEntity? = dao.trainerById(id)

    suspend fun insert(trainer: TrainerEntity): OpResult = runOp { dao.insertTrainer(trainer) }

    suspend fun update(trainer: TrainerEntity): OpResult = runOp { dao.updateTrainer(trainer) }

    /** Удаление запрещено, если у тренера есть предстоящие занятия */
    suspend fun delete(id: Long): OpResult {
        if (dao.futureSessionsOfTrainer(id) > 0) {
            return OpResult.Error(
                "У тренера есть предстоящие занятия. Перенесите или удалите их перед удалением тренера."
            )
        }
        return runOp { dao.deleteTrainerCompletely(id) }
    }
}

// ----------------------------------------------------------------------
// Расписание занятий
// ----------------------------------------------------------------------

class ScheduleRepo(private val dao: AppDao) {

    fun observe(
        trainerId: Long = 0, typeId: Long = 0, hall: String = "", includePast: Boolean = false
    ): Flow<List<SessionRow>> =
        dao.observeSessions(trainerId, typeId, hall, if (includePast) 1 else 0)

    suspend fun byId(id: Long): WorkoutSessionEntity? = dao.sessionById(id)

    /**
     * Проверка пересечений по времени: один тренер или один зал.
     * Возвращает текст ошибки или null, если конфликтов нет.
     */
    private suspend fun conflictText(
        excludeId: Long, trainerId: Long, hall: String, start: String, duration: Int
    ): String? {
        val conflict = dao.findConflict(excludeId, trainerId, hall, start, duration)
            ?: return null
        val other = conflict.sessionName
        return if (conflict.trainerHit) "Тренер уже занят в это время ($other)"
        else "Зал пересекается с другим занятием ($other)"
    }

    suspend fun insert(session: WorkoutSessionEntity): OpResult {
        val conflict = conflictText(
            0, session.idTrainer ?: 0, session.hall ?: "",
            session.startDateTime ?: return OpResult.Error("Укажите дату и время"), session.duration
        )
        if (conflict != null) return OpResult.Error(conflict)
        return runOp { dao.insertSession(session) }
    }

    suspend fun update(session: WorkoutSessionEntity): OpResult {
        val conflict = conflictText(
            session.id, session.idTrainer ?: 0, session.hall ?: "",
            session.startDateTime ?: return OpResult.Error("Укажите дату и время"), session.duration
        )
        if (conflict != null) return OpResult.Error(conflict)
        return runOp { dao.updateSession(session) }
    }

    /** Удаление занятия вместе с записями клиентов (транзакция DAO) */
    suspend fun delete(id: Long): OpResult = runOp { dao.deleteSessionCompletely(id) }

    /** Число записавшихся на занятие со статусом «Записан» */
    suspend fun bookedCount(sessionId: Long): Int =
        dao.bookedCount(sessionId)
}

// ----------------------------------------------------------------------
// Типы (справочники)
// ----------------------------------------------------------------------

class TypesRepo(private val dao: AppDao) {

    fun observeSessionTypes(): Flow<List<SessionTypeEntity>> = dao.observeSessionTypes()
    fun observeMembershipTypes(): Flow<List<MembershipTypeEntity>> = dao.observeMembershipTypes()

    suspend fun membershipTypeById(id: Long): MembershipTypeEntity? =
        dao.membershipTypeById(id)

    suspend fun insertSessionType(name: String, price: Double): OpResult = runOp {
        dao.insertSessionType(SessionTypeEntity(typeName = name, price = price))
    }

    suspend fun deleteSessionType(id: Long): OpResult {
        if (dao.sessionTypeUsage(id) > 0) {
            return OpResult.Error("Тип используется в расписании занятий")
        }
        return runOp { dao.deleteSessionTypeRow(id) }
    }

    suspend fun insertMembershipType(type: MembershipTypeEntity): OpResult =
        runOp { dao.insertMembershipType(type) }

    suspend fun updateMembershipType(type: MembershipTypeEntity): OpResult =
        runOp { dao.updateMembershipType(type) }

    suspend fun deleteMembershipType(id: Long): OpResult {
        if (dao.membershipTypeUsage(id) > 0) {
            return OpResult.Error("Тип уже продавался — удаление невозможно")
        }
        return runOp { dao.deleteMembershipTypeRow(id) }
    }
}

// ----------------------------------------------------------------------
// Абонементы
// ----------------------------------------------------------------------

class MembershipRepo(private val dao: AppDao) {

    /** Список абонементов с данными клиента и типа (поиск по подстроке) */
    fun observe(search: String): Flow<List<MembershipRow>> = dao.observeMemberships(search)

    /** История абонементов клиента */
    fun observeForClient(clientId: Long): Flow<List<ClientMembershipRow>> =
        dao.observeClientMemberships(clientId)

    /** Действующий абонемент клиента – наблюдаемый */
    fun observeActive(clientId: Long): Flow<ActiveMembershipRow?> =
        dao.observeActiveMembership(clientId)

    /** Действующий абонемент клиента – разовая проверка */
    suspend fun activeMembership(clientId: Long): ActiveMembershipRow? =
        dao.activeMembership(clientId)

    /**
     * Оформление нового абонемента с фиксацией платежа.
     * По правилам предметной области: система проверяет отсутствие
     * другого действующего абонемента, рассчитывает дату окончания
     * по длительности типа; запись абонемента и платёж создаются
     * одной транзакцией DAO.
     */
    suspend fun purchase(clientId: Long, typeId: Long, method: String): OpResult {
        if (dao.activeMembership(clientId) != null) {
            return OpResult.Error("У клиента уже есть действующий абонемент. Используйте продление.")
        }
        val type = dao.membershipTypeById(typeId)
            ?: return OpResult.Error("Тип абонемента не найден")
        val start = todayStr()
        val end = LocalDate.now().plusDays(type.duration.toLong()).format(DATE)
        return runOp {
            dao.purchaseMembership(clientId, typeId, type.price, start, end, method, nowStr())
        }
    }

    /** Продление абонемента: дата окончания увеличивается на длительность типа */
    suspend fun renew(membershipId: Long, method: String): OpResult {
        val membership = dao.membershipById(membershipId)
            ?: return OpResult.Error("Абонемент не найден")
        val type = dao.membershipTypeById(membership.idMembershipType)
            ?: return OpResult.Error("Тип абонемента не найден")
        val base = maxOf(
            LocalDate.parse(membership.endDate ?: todayStr(), DATE).let { runCatching { it }.getOrNull() }
                ?: LocalDate.now(),
            LocalDate.now()
        )
        val newEnd = base.plusDays(type.duration.toLong()).format(DATE)
        return runOp { dao.renewMembership(membershipId, type.price, newEnd, method, nowStr()) }
    }

    /** Заморозка: статус «Заморожен», дата окончания увеличивается на срок заморозки */
    suspend fun freeze(membershipId: Long, days: Int): OpResult {
        if (days <= 0) return OpResult.Error("Укажите положительное число дней")
        val membership = dao.membershipById(membershipId)
            ?: return OpResult.Error("Абонемент не найден")
        val base = maxOf(
            LocalDate.parse(membership.endDate ?: todayStr(), DATE).let { runCatching { it }.getOrNull() }
                ?: LocalDate.now(),
            LocalDate.now()
        )
        val newEnd = base.plusDays(days.toLong()).format(DATE)
        return runOp { dao.freezeMembership(membershipId, newEnd) }
    }

    suspend fun setStatus(membershipId: Long, status: String): OpResult =
        runOp { dao.setMembershipStatus(membershipId, status) }

    /** Удаление абонемента вместе с платежами (транзакция DAO) */
    suspend fun delete(membershipId: Long): OpResult =
        runOp { dao.deleteMembershipCompletely(membershipId) }
}

// ----------------------------------------------------------------------
// Платежи и отчётность
// ----------------------------------------------------------------------

class PaymentsRepo(private val dao: AppDao) {

    fun observe(from: String = "", to: String = ""): Flow<List<PaymentRow>> =
        dao.observePayments(from, to)

    fun observeTotal(from: String = "", to: String = ""): Flow<ReportTotalRow> =
        dao.observeReportTotal(from, to)

    fun observeByMethod(from: String = "", to: String = ""): Flow<List<GroupTotalRow>> =
        dao.observeReportByMethod(from, to)

    fun observeByType(from: String = "", to: String = ""): Flow<List<GroupTotalRow>> =
        dao.observeReportByType(from, to)

    suspend fun delete(id: Long): OpResult = runOp { dao.deletePayment(id) }
}

// ----------------------------------------------------------------------
// Посещения и запись на занятия
// ----------------------------------------------------------------------

class AttendanceRepo(private val dao: AppDao) {

    fun observeUpcoming(clientId: Long): Flow<List<BookingRow>> =
        dao.observeUpcomingBookings(clientId)

    fun observeHistory(clientId: Long): Flow<List<BookingRow>> =
        dao.observeVisitHistory(clientId)

    fun observeBookedSessionIds(clientId: Long): Flow<List<Long>> =
        dao.observeBookedSessionIds(clientId)

    fun observeSessionClients(sessionId: Long): Flow<List<SessionClientRow>> =
        dao.observeSessionClients(sessionId)

    /**
     * Запись клиента на занятие: проверка действующего абонемента,
     * свободных мест и повторной записи выполняется до вставки;
     * триггеры базы данных остаются последним рубежом защиты.
     */
    suspend fun book(clientId: Long, sessionId: Long): OpResult {
        if (MembershipRepo(dao).activeMembership(clientId) == null) {
            return OpResult.Error(
                "Запись возможна только при действующем абонементе. Оформите или продлите абонемент."
            )
        }
        val session = dao.sessionById(sessionId)
            ?: return OpResult.Error("Занятие не найдено")
        if (dao.bookedCount(sessionId) >= session.maxParticipants) {
            return OpResult.Error(
                "Свободных мест нет (${session.maxParticipants} из ${session.maxParticipants} занято)"
            )
        }
        if (dao.alreadyBookedCount(sessionId, clientId) > 0) {
            return OpResult.Error("Вы уже записаны на это занятие")
        }
        return runOp {
            dao.insertAttendance(
                AttendanceEntity(
                    idClient = clientId,
                    idSession = sessionId,
                    visitDateTime = session.startDateTime,
                    paid = true,
                    status = AttendanceStatus.BOOKED
                )
            )
        }
    }

    /** Отмена записи клиентом */
    suspend fun cancel(attendanceId: Long): OpResult =
        runOp { dao.setAttendanceStatus(attendanceId, AttendanceStatus.CANCELLED) }

    /** Отметка посещения тренером */
    suspend fun markVisited(attendanceId: Long, visited: Boolean): OpResult =
        runOp {
            dao.setAttendanceStatus(
                attendanceId,
                if (visited) AttendanceStatus.VISITED else AttendanceStatus.BOOKED
            )
        }

    /**
     * Регистрация прохода через турникет по номеру карты: клиент
     * ищется по номеру карты, проверяется действующий абонемент,
     * создаётся запись свободного посещения без занятия.
     */
    suspend fun registerGymEntry(cardNumber: String): OpResult {
        val client = dao.clientByCard(cardNumber.trim())
            ?: return OpResult.Error("Карта $cardNumber не найдена")
        if (MembershipRepo(dao).activeMembership(client.id) == null) {
            return OpResult.Error("Отказано: ${client.fio} — нет действующего абонемента")
        }
        return runOp {
            dao.insertAttendance(
                AttendanceEntity(
                    idClient = client.id,
                    idSession = null,
                    visitDateTime = nowStr(),
                    paid = true,
                    status = AttendanceStatus.VISITED
                )
            )
        }
    }

    fun observeAccessLog(): Flow<List<AccessRow>> = dao.observeAccessLog()

    fun observeSampleCards(): Flow<List<String>> = dao.observeSampleCards()
}
