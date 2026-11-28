package com.tisbi.sportclub.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO ИС «Спортивный клуб»: все SQL-запросы приложения.
 *
 * Наблюдаемые запросы чтения возвращают потоки Flow – при изменении
 * затронутых таблиц Room автоматически выполняет запрос заново и выдаёт
 * новый список, поэтому экраны обновляются без ручной перезагрузки.
 * Одноразовые операции записи объявлены приостанавливаемыми (suspend)
 * и выполняются вне главного потока. Составные операции (оформление
 * и продление абонемента, каскадные удаления) выполняются методами
 * с аннотацией @Transaction как единое целое с откатом при ошибке.
 */
@Dao
interface AppDao {

    // ------------------------------------------------------------------
    // Пользователи (авторизация)
    // ------------------------------------------------------------------

    @Query(
        """SELECT ID AS id, Login AS login, Role AS role,
                   ID_Client AS idClient, ID_Trainer AS idTrainer, FullName AS fullName
            FROM Users WHERE Login = :login AND PasswordHash = :hash LIMIT 1"""
    )
    suspend fun findUser(login: String, hash: String): UserRow?

    @Query("SELECT COUNT(*) FROM Users WHERE Login = :login")
    suspend fun loginExists(login: String): Int

    @Insert
    suspend fun insertUser(user: UserEntity): Long

    // ------------------------------------------------------------------
    // Клиенты
    // ------------------------------------------------------------------

    @Query(
        """SELECT c.ID AS id, c.LastName AS lastName, c.FirstName AS firstName,
                  c.MiddleName AS middleName, c.Gender AS gender, c.BirthDate AS birthDate,
                  c.Phone AS phone, c.Email AS email, c.CardNumber AS cardNumber,
                  c.RegistrationDate AS registrationDate,
                  MAX(m.EndDate) AS activeEnd
           FROM Clients c
           LEFT JOIN Memberships m ON m.ID_Client = c.ID
                AND m.Status = 'Активен' AND m.EndDate >= date('now', 'localtime')
           WHERE (:search = '' OR c.LastName LIKE '%' || :search || '%'
                  OR c.FirstName LIKE '%' || :search || '%'
                  OR c.Phone LIKE '%' || :search || '%'
                  OR c.CardNumber LIKE '%' || :search || '%')
           GROUP BY c.ID
           ORDER BY c.LastName"""
    )
    fun observeClients(search: String): Flow<List<ClientRow>>

    /** Все клиенты без объединений – для выбора при оформлении абонемента */
    @Query(
        """SELECT ID AS id, LastName AS lastName, FirstName AS firstName,
                  MiddleName AS middleName, Gender AS gender, BirthDate AS birthDate,
                  Phone AS phone, Email AS email, CardNumber AS cardNumber,
                  RegistrationDate AS registrationDate, NULL AS activeEnd
           FROM Clients ORDER BY LastName"""
    )
    fun observeAllClients(): Flow<List<ClientRow>>

    @Query("SELECT * FROM Clients WHERE ID = :id")
    suspend fun clientById(id: Long): ClientEntity?

    /** Наблюдаемый профиль клиента (обновляется при изменении записи) */
    @Query("SELECT * FROM Clients WHERE ID = :id")
    fun observeClient(id: Long): Flow<ClientEntity?>

    @Query("SELECT * FROM Clients WHERE CardNumber = :card LIMIT 1")
    suspend fun clientByCard(card: String): ClientEntity?

    @Query("SELECT COUNT(*) FROM Clients")
    suspend fun clientCount(): Int

    @Insert
    suspend fun insertClient(client: ClientEntity): Long

    @Update
    suspend fun updateClient(client: ClientEntity)

    @Query("DELETE FROM Payments WHERE ID_Membership IN (SELECT ID FROM Memberships WHERE ID_Client = :id)")
    suspend fun deletePaymentsOfClient(id: Long)

    @Query("DELETE FROM Memberships WHERE ID_Client = :id")
    suspend fun deleteMembershipsOfClient(id: Long)

    @Query("DELETE FROM Attendance WHERE ID_Client = :id")
    suspend fun deleteAttendanceOfClient(id: Long)

    @Query("DELETE FROM Users WHERE ID_Client = :id")
    suspend fun deleteUsersOfClient(id: Long)

    @Query("DELETE FROM Clients WHERE ID = :id")
    suspend fun deleteClientRow(id: Long)

    /** Полное удаление клиента и всех его связанных данных одной транзакцией */
    @Transaction
    suspend fun deleteClientCompletely(id: Long) {
        deletePaymentsOfClient(id)
        deleteMembershipsOfClient(id)
        deleteAttendanceOfClient(id)
        deleteUsersOfClient(id)
        deleteClientRow(id)
    }

    // ------------------------------------------------------------------
    // Тренеры
    // ------------------------------------------------------------------

    @Query(
        """SELECT * FROM Trainers
           WHERE (:search = '' OR LastName LIKE '%' || :search || '%'
                  OR FirstName LIKE '%' || :search || '%'
                  OR Specialization LIKE '%' || :search || '%')
           ORDER BY LastName"""
    )
    fun observeTrainers(search: String): Flow<List<TrainerEntity>>

    @Query("SELECT * FROM Trainers WHERE ID = :id")
    suspend fun trainerById(id: Long): TrainerEntity?

    @Query("SELECT COUNT(*) FROM WorkoutSessions WHERE ID_Trainer = :id AND StartDateTime >= datetime('now', 'localtime')")
    suspend fun futureSessionsOfTrainer(id: Long): Int

    @Insert
    suspend fun insertTrainer(trainer: TrainerEntity): Long

    @Update
    suspend fun updateTrainer(trainer: TrainerEntity)

    @Query("DELETE FROM Attendance WHERE ID_Session IN (SELECT ID FROM WorkoutSessions WHERE ID_Trainer = :id)")
    suspend fun deleteAttendanceOfTrainer(id: Long)

    @Query("DELETE FROM WorkoutSessions WHERE ID_Trainer = :id")
    suspend fun deleteSessionsOfTrainer(id: Long)

    @Query("DELETE FROM Users WHERE ID_Trainer = :id")
    suspend fun deleteUsersOfTrainer(id: Long)

    @Query("DELETE FROM Trainers WHERE ID = :id")
    suspend fun deleteTrainerRow(id: Long)

    /** Удаление тренера вместе с его занятиями и записями одной транзакцией */
    @Transaction
    suspend fun deleteTrainerCompletely(id: Long) {
        deleteAttendanceOfTrainer(id)
        deleteSessionsOfTrainer(id)
        deleteUsersOfTrainer(id)
        deleteTrainerRow(id)
    }

    // ------------------------------------------------------------------
    // Справочники типов
    // ------------------------------------------------------------------

    @Query("SELECT * FROM SessionTypes ORDER BY TypeName")
    fun observeSessionTypes(): Flow<List<SessionTypeEntity>>

    @Query("SELECT * FROM MembershipTypes ORDER BY Price")
    fun observeMembershipTypes(): Flow<List<MembershipTypeEntity>>

    @Query("SELECT * FROM MembershipTypes WHERE ID = :id")
    suspend fun membershipTypeById(id: Long): MembershipTypeEntity?

    @Insert
    suspend fun insertSessionType(type: SessionTypeEntity): Long

    @Insert
    suspend fun insertMembershipType(type: MembershipTypeEntity): Long

    @Update
    suspend fun updateMembershipType(type: MembershipTypeEntity)

    @Query("SELECT COUNT(*) FROM WorkoutSessions WHERE ID_SessionType = :id")
    suspend fun sessionTypeUsage(id: Long): Int

    @Query("SELECT COUNT(*) FROM Memberships WHERE ID_MembershipType = :id")
    suspend fun membershipTypeUsage(id: Long): Int

    @Query("DELETE FROM SessionTypes WHERE ID = :id")
    suspend fun deleteSessionTypeRow(id: Long)

    @Query("DELETE FROM MembershipTypes WHERE ID = :id")
    suspend fun deleteMembershipTypeRow(id: Long)

    // ------------------------------------------------------------------
    // Занятия (расписание)
    // ------------------------------------------------------------------

    @Query(
        """SELECT s.ID AS id, s.SessionName AS sessionName, st.TypeName AS typeName,
                  s.ID_SessionType AS idSessionType, s.ID_Trainer AS idTrainer,
                  t.LastName AS trainerLast, t.FirstName AS trainerFirst, t.MiddleName AS trainerMid,
                  s.StartDateTime AS startDateTime, s.Duration AS duration,
                  s.MaxParticipants AS maxParticipants, s.Hall AS hall,
                  (SELECT COUNT(*) FROM Attendance a
                    WHERE a.ID_Session = s.ID AND a.Status IN ('Записан', 'Пришёл')) AS booked
           FROM WorkoutSessions s
           LEFT JOIN SessionTypes st ON st.ID = s.ID_SessionType
           LEFT JOIN Trainers t ON t.ID = s.ID_Trainer
           WHERE (:trainerId = 0 OR s.ID_Trainer = :trainerId)
             AND (:typeId = 0 OR s.ID_SessionType = :typeId)
             AND (:hall = '' OR s.Hall = :hall)
             AND (:includePast = 1 OR datetime(s.StartDateTime) >= datetime('now', 'localtime'))
           ORDER BY s.StartDateTime"""
    )
    fun observeSessions(trainerId: Long, typeId: Long, hall: String, includePast: Int): Flow<List<SessionRow>>

    @Query("SELECT * FROM WorkoutSessions WHERE ID = :id")
    suspend fun sessionById(id: Long): WorkoutSessionEntity?

    /** Пересечение по времени: тот же тренер или тот же зал */
    @Query(
        """SELECT s.SessionName AS sessionName,
                  CASE WHEN s.ID_Trainer = :trainerId THEN 1 ELSE 0 END AS trainerHit
           FROM WorkoutSessions s
           WHERE s.ID <> :excludeId
             AND (s.ID_Trainer = :trainerId OR s.Hall = :hall)
             AND date(s.StartDateTime) = date(:start)
             AND datetime(:start) < datetime(s.StartDateTime, '+' || s.Duration || ' minutes')
             AND datetime(s.StartDateTime) < datetime(:start, '+' || :duration || ' minutes')
           LIMIT 1"""
    )
    suspend fun findConflict(
        excludeId: Long, trainerId: Long, hall: String, start: String, duration: Int
    ): ConflictRow?

    @Insert
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM Attendance WHERE ID_Session = :id")
    suspend fun deleteAttendanceOfSession(id: Long)

    @Query("DELETE FROM WorkoutSessions WHERE ID = :id")
    suspend fun deleteSessionRow(id: Long)

    /** Удаление занятия вместе с записями клиентов одной транзакцией */
    @Transaction
    suspend fun deleteSessionCompletely(id: Long) {
        deleteAttendanceOfSession(id)
        deleteSessionRow(id)
    }

    // ------------------------------------------------------------------
    // Абонементы
    // ------------------------------------------------------------------

    @Query(
        """SELECT m.ID AS id, m.ID_Client AS idClient,
                  c.LastName AS clientLast, c.FirstName AS clientFirst, c.MiddleName AS clientMid,
                  mt.TypeName AS typeName, mt.Duration AS duration,
                  m.PurchasePrice AS purchasePrice, m.StartDate AS startDate,
                  m.EndDate AS endDate, m.Status AS status
           FROM Memberships m
           JOIN Clients c ON c.ID = m.ID_Client
           JOIN MembershipTypes mt ON mt.ID = m.ID_MembershipType
           WHERE (:search = '' OR c.LastName LIKE '%' || :search || '%'
                  OR mt.TypeName LIKE '%' || :search || '%'
                  OR m.Status LIKE '%' || :search || '%')
           ORDER BY m.EndDate DESC"""
    )
    fun observeMemberships(search: String): Flow<List<MembershipRow>>

    /** История абонементов одного клиента (профиль, карточка) */
    @Query(
        """SELECT m.ID AS id, mt.TypeName AS typeName, mt.Duration AS duration,
                  m.PurchasePrice AS purchasePrice, m.StartDate AS startDate,
                  m.EndDate AS endDate, m.Status AS status
           FROM Memberships m JOIN MembershipTypes mt ON mt.ID = m.ID_MembershipType
           WHERE m.ID_Client = :clientId
           ORDER BY m.StartDate DESC"""
    )
    fun observeClientMemberships(clientId: Long): Flow<List<ClientMembershipRow>>

    /** Действующий абонемент клиента – наблюдаемый */
    @Query(
        """SELECT m.ID AS id, mt.TypeName AS typeName,
                  m.StartDate AS startDate, m.EndDate AS endDate
           FROM Memberships m JOIN MembershipTypes mt ON mt.ID = m.ID_MembershipType
           WHERE m.ID_Client = :clientId AND m.Status = 'Активен'
             AND m.EndDate >= date('now', 'localtime')
           ORDER BY m.EndDate DESC LIMIT 1"""
    )
    fun observeActiveMembership(clientId: Long): Flow<ActiveMembershipRow?>

    /** Действующий абонемент клиента – разовая проверка */
    @Query(
        """SELECT m.ID AS id, mt.TypeName AS typeName,
                  m.StartDate AS startDate, m.EndDate AS endDate
           FROM Memberships m JOIN MembershipTypes mt ON mt.ID = m.ID_MembershipType
           WHERE m.ID_Client = :clientId AND m.Status = 'Активен'
             AND m.EndDate >= date('now', 'localtime')
           ORDER BY m.EndDate DESC LIMIT 1"""
    )
    suspend fun activeMembership(clientId: Long): ActiveMembershipRow?

    @Query("SELECT * FROM Memberships WHERE ID = :id")
    suspend fun membershipById(id: Long): MembershipEntity?

    @Insert
    suspend fun insertMembership(membership: MembershipEntity): Long

    @Insert
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Update
    suspend fun updateMembership(membership: MembershipEntity)

    @Query("UPDATE Memberships SET Status = :status WHERE ID = :id")
    suspend fun setMembershipStatus(id: Long, status: String)

    @Query("UPDATE Memberships SET Status = 'Заморожен', EndDate = :newEnd WHERE ID = :id")
    suspend fun freezeMembership(id: Long, newEnd: String)

    @Query("UPDATE Memberships SET EndDate = :newEnd, Status = 'Активен' WHERE ID = :id")
    suspend fun extendMembership(id: Long, newEnd: String)

    /**
     * Оформление нового абонемента с фиксацией платежа – единая транзакция:
     * запись абонемента и запись платежа с чеком создаются вместе.
     */
    @Transaction
    suspend fun purchaseMembership(
        clientId: Long, typeId: Long, price: Double,
        startDate: String, endDate: String, method: String, paymentDate: String
    ): Long {
        val membershipId = insertMembership(
            MembershipEntity(
                idClient = clientId,
                idMembershipType = typeId,
                purchasePrice = price,
                startDate = startDate,
                endDate = endDate,
                status = MembershipStatus.ACTIVE
            )
        )
        insertPayment(
            PaymentEntity(
                idMembership = membershipId,
                paymentDate = paymentDate,
                amount = price,
                paymentMethod = method,
                status = PaymentStatus.PAID
            )
        )
        return membershipId
    }

    /** Продление абонемента с фиксацией платежа – единая транзакция */
    @Transaction
    suspend fun renewMembership(
        membershipId: Long, price: Double, newEnd: String, method: String, paymentDate: String
    ) {
        extendMembership(membershipId, newEnd)
        insertPayment(
            PaymentEntity(
                idMembership = membershipId,
                paymentDate = paymentDate,
                amount = price,
                paymentMethod = method,
                status = PaymentStatus.PAID
            )
        )
    }

    @Query("DELETE FROM Payments WHERE ID_Membership = :id")
    suspend fun deletePaymentsOfMembership(id: Long)

    @Query("DELETE FROM Memberships WHERE ID = :id")
    suspend fun deleteMembershipRow(id: Long)

    /** Удаление абонемента вместе с его платежами одной транзакцией */
    @Transaction
    suspend fun deleteMembershipCompletely(id: Long) {
        deletePaymentsOfMembership(id)
        deleteMembershipRow(id)
    }

    // ------------------------------------------------------------------
    // Платежи и отчётность
    // ------------------------------------------------------------------

    @Query(
        """SELECT p.ID AS id, c.LastName AS clientLast, c.FirstName AS clientFirst,
                  c.MiddleName AS clientMid, mt.TypeName AS typeName,
                  p.PaymentDate AS paymentDate, p.Amount AS amount,
                  p.PaymentMethod AS paymentMethod, p.Status AS status
           FROM Payments p
           LEFT JOIN Memberships m ON m.ID = p.ID_Membership
           LEFT JOIN Clients c ON c.ID = m.ID_Client
           LEFT JOIN MembershipTypes mt ON mt.ID = m.ID_MembershipType
           WHERE (:from = '' OR date(p.PaymentDate) >= date(:from))
             AND (:to = '' OR date(p.PaymentDate) <= date(:to))
           ORDER BY p.PaymentDate DESC"""
    )
    fun observePayments(from: String, to: String): Flow<List<PaymentRow>>

    /** Общая сумма поступлений за период */
    @Query(
        """SELECT COALESCE(SUM(Amount), 0) AS total, COUNT(*) AS count
           FROM Payments
           WHERE Status = 'Оплачен'
             AND (:from = '' OR date(PaymentDate) >= date(:from))
             AND (:to = '' OR date(PaymentDate) <= date(:to))"""
    )
    fun observeReportTotal(from: String, to: String): Flow<ReportTotalRow>

    /** Разбивка поступлений по способу оплаты */
    @Query(
        """SELECT COALESCE(PaymentMethod, '—') AS label, COALESCE(SUM(Amount), 0) AS total
           FROM Payments
           WHERE Status = 'Оплачен'
             AND (:from = '' OR date(PaymentDate) >= date(:from))
             AND (:to = '' OR date(PaymentDate) <= date(:to))
           GROUP BY PaymentMethod"""
    )
    fun observeReportByMethod(from: String, to: String): Flow<List<GroupTotalRow>>

    /** Разбивка поступлений по типу абонемента */
    @Query(
        """SELECT COALESCE(mt.TypeName, '—') AS label, COALESCE(SUM(p.Amount), 0) AS total
           FROM Payments p
           LEFT JOIN Memberships m ON m.ID = p.ID_Membership
           LEFT JOIN MembershipTypes mt ON mt.ID = m.ID_MembershipType
           WHERE p.Status = 'Оплачен'
             AND (:from = '' OR date(p.PaymentDate) >= date(:from))
             AND (:to = '' OR date(p.PaymentDate) <= date(:to))
           GROUP BY mt.TypeName"""
    )
    fun observeReportByType(from: String, to: String): Flow<List<GroupTotalRow>>

    @Query("DELETE FROM Payments WHERE ID = :id")
    suspend fun deletePayment(id: Long)

    // ------------------------------------------------------------------
    // Посещения и запись на занятия
    // ------------------------------------------------------------------

    /** Предстоящие записи клиента */
    @Query(
        """SELECT a.ID AS id, a.ID_Session AS idSession, s.SessionName AS sessionName,
                  t.LastName AS trainerLast, t.FirstName AS trainerFirst, t.MiddleName AS trainerMid,
                  s.Hall AS hall, s.StartDateTime AS startDateTime, a.Status AS status
           FROM Attendance a
           LEFT JOIN WorkoutSessions s ON s.ID = a.ID_Session
           LEFT JOIN Trainers t ON t.ID = s.ID_Trainer
           WHERE a.ID_Client = :clientId AND a.Status = 'Записан'
             AND (a.VisitDateTime IS NULL OR datetime(a.VisitDateTime) >= datetime('now', 'localtime'))
           ORDER BY a.VisitDateTime"""
    )
    fun observeUpcomingBookings(clientId: Long): Flow<List<BookingRow>>

    /** История посещений клиента (без предстоящих записей) */
    @Query(
        """SELECT a.ID AS id, a.ID_Session AS idSession, s.SessionName AS sessionName,
                  t.LastName AS trainerLast, t.FirstName AS trainerFirst, t.MiddleName AS trainerMid,
                  s.Hall AS hall, s.StartDateTime AS startDateTime, a.Status AS status
           FROM Attendance a
           LEFT JOIN WorkoutSessions s ON s.ID = a.ID_Session
           LEFT JOIN Trainers t ON t.ID = s.ID_Trainer
           WHERE a.ID_Client = :clientId AND a.Status <> 'Записан'
           ORDER BY a.VisitDateTime DESC"""
    )
    fun observeVisitHistory(clientId: Long): Flow<List<BookingRow>>

    /** Идентификаторы занятий, на которые клиент уже записан */
    @Query(
        """SELECT ID_Session FROM Attendance
           WHERE ID_Client = :clientId AND Status = 'Записан' AND ID_Session IS NOT NULL"""
    )
    fun observeBookedSessionIds(clientId: Long): Flow<List<Long>>

    /** Записавшиеся на занятие клиенты (отметка посещений тренером) */
    @Query(
        """SELECT a.ID AS id, c.LastName AS clientLast, c.FirstName AS clientFirst,
                  c.MiddleName AS clientMid, a.Status AS status
           FROM Attendance a JOIN Clients c ON c.ID = a.ID_Client
           WHERE a.ID_Session = :sessionId
           ORDER BY c.LastName"""
    )
    fun observeSessionClients(sessionId: Long): Flow<List<SessionClientRow>>

    @Insert
    suspend fun insertAttendance(attendance: AttendanceEntity): Long

    @Query("UPDATE Attendance SET Status = :status WHERE ID = :id")
    suspend fun setAttendanceStatus(id: Long, status: String)

    @Query("SELECT COUNT(*) FROM Attendance WHERE ID_Session = :sessionId AND Status IN ('Записан', 'Пришёл')")
    suspend fun bookedCount(sessionId: Long): Int

    @Query(
        """SELECT COUNT(*) FROM Attendance
           WHERE ID_Session = :sessionId AND ID_Client = :clientId AND Status = 'Записан'"""
    )
    suspend fun alreadyBookedCount(sessionId: Long, clientId: Long): Int

    // ------------------------------------------------------------------
    // Контроль доступа (турникет)
    // ------------------------------------------------------------------

    /** Журнал проходов по картам без занятия */
    @Query(
        """SELECT a.ID AS id, c.LastName AS clientLast, c.FirstName AS clientFirst,
                  c.MiddleName AS clientMid, a.VisitDateTime AS visitDateTime, a.Status AS status
           FROM Attendance a JOIN Clients c ON c.ID = a.ID_Client
           WHERE a.ID_Session IS NULL
           ORDER BY a.VisitDateTime DESC LIMIT 30"""
    )
    fun observeAccessLog(): Flow<List<AccessRow>>

    @Query("SELECT CardNumber FROM Clients WHERE CardNumber IS NOT NULL ORDER BY ID LIMIT 3")
    fun observeSampleCards(): Flow<List<String>>
}

/** Результат поиска пересечения занятий */
data class ConflictRow(
    val sessionName: String,
    val trainerHit: Boolean
)
