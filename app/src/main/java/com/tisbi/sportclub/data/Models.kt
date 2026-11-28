package com.tisbi.sportclub.data

/**
 * Справочники статусов и ролей ИС «Спортивный клуб»
 * и Row-проекции запросов с соединениями для экранов.
 *
 * Room не хранит вложенные сущности, поэтому данные для отображения
 * с названиями из связанных таблиц возвращают проекционные классы
 * (по одному классу на каждый запрос с JOIN).
 */

/** Роли пользователей системы */
object Roles {
    const val ADMIN = "Администратор"
    const val TRAINER = "Тренер"
    const val ACCOUNTANT = "Бухгалтер"
    const val CLIENT = "Клиент"
}

/** Статусы абонемента */
object MembershipStatus {
    const val ACTIVE = "Активен"
    const val FROZEN = "Заморожен"
    const val INACTIVE = "Неактивен"
    const val CLOSED = "Закрыт"
}

/** Статусы платежа */
object PaymentStatus {
    const val PAID = "Оплачен"
    const val PENDING = "Ожидает"
    const val REFUNDED = "Возврат"
}

/** Способы оплаты */
object PaymentMethod {
    const val CASH = "Наличные"
    const val CARD = "Банковская карта"
    const val ONLINE = "Онлайн-перевод"
}

/** Статус записи на занятие в таблице Attendance */
object AttendanceStatus {
    const val BOOKED = "Записан"
    const val VISITED = "Пришёл"
    const val CANCELLED = "Отменил"
}

// ----------------------------------------------------------------------
// Row-проекции для запросов с соединениями
// ----------------------------------------------------------------------

/** Учётная запись для входа */
data class UserRow(
    val id: Long,
    val login: String,
    val role: String,
    val idClient: Long?,
    val idTrainer: Long?,
    val fullName: String?
)

/** Клиент с датой окончания действующего абонемента (список администратора) */
data class ClientRow(
    val id: Long,
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val gender: String?,
    val birthDate: String?,
    val phone: String,
    val email: String?,
    val cardNumber: String?,
    val registrationDate: String?,
    /** дата окончания действующего абонемента или NULL */
    val activeEnd: String?
) {
    val fio: String
        get() = buildString {
            append(lastName); append(" "); append(firstName)
            if (!middleName.isNullOrBlank()) {
                append(" "); append(middleName.substring(0, 1)); append(".")
            }
        }

    val fioFull: String
        get() = listOfNotNull(lastName, firstName, middleName?.takeIf { it.isNotBlank() })
            .joinToString(" ")
}

/** Абонемент клиента с названием типа (история в профиле и карточке) */
data class ClientMembershipRow(
    val id: Long,
    val typeName: String,
    val duration: Int,
    val purchasePrice: Double?,
    val startDate: String?,
    val endDate: String?,
    val status: String?
)

/** Действующий абонемент клиента (главная страница клиента) */
data class ActiveMembershipRow(
    val id: Long,
    val typeName: String,
    val startDate: String?,
    val endDate: String?
)

/** Запись клиента на занятие (мои записи и история посещений) */
data class BookingRow(
    val id: Long,
    val idSession: Long?,
    val sessionName: String?,
    val trainerLast: String?,
    val trainerFirst: String?,
    val trainerMid: String?,
    val hall: String?,
    val startDateTime: String?,
    val status: String?
) {
    val trainerFio: String?
        get() = trainerLast?.let { last ->
            buildString {
                append(last); append(" "); append(trainerFirst ?: "")
                if (!trainerMid.isNullOrBlank()) {
                    append(" "); append(trainerMid.substring(0, 1)); append(".")
                }
            }.trim()
        }
}

/** Занятие с данными типа, тренера и числом записавшихся */
data class SessionRow(
    val id: Long,
    val sessionName: String,
    val typeName: String,
    val idSessionType: Long?,
    val idTrainer: Long?,
    val trainerLast: String?,
    val trainerFirst: String?,
    val trainerMid: String?,
    val startDateTime: String?,
    val duration: Int,
    val maxParticipants: Int,
    val hall: String?,
    val booked: Int
) {
    val trainerFio: String
        get() = buildString {
            append(trainerLast ?: "")
            append(" ")
            append(trainerFirst ?: "")
            if (!trainerMid.isNullOrBlank()) {
                append(" ")
                append(trainerMid.substring(0, 1))
                append(".")
            }
        }.trim()
}

/** Абонемент с ФИО клиента и названием типа (список администратора) */
data class MembershipRow(
    val id: Long,
    val idClient: Long,
    val clientLast: String,
    val clientFirst: String,
    val clientMid: String?,
    val typeName: String,
    val duration: Int,
    val purchasePrice: Double?,
    val startDate: String?,
    val endDate: String?,
    val status: String?
) {
    val clientFio: String
        get() = buildString {
            append(clientLast); append(" "); append(clientFirst)
            if (!clientMid.isNullOrBlank()) {
                append(" "); append(clientMid.substring(0, 1)); append(".")
            }
        }
}

/** Платёж с ФИО клиента и названием типа абонемента */
data class PaymentRow(
    val id: Long,
    val clientLast: String?,
    val clientFirst: String?,
    val clientMid: String?,
    val typeName: String?,
    val paymentDate: String?,
    val amount: Double?,
    val paymentMethod: String?,
    val status: String?
) {
    val clientFio: String
        get() = buildString {
            append(clientLast ?: "—"); append(" "); append(clientFirst ?: "")
            if (!clientMid.isNullOrBlank()) {
                append(" "); append(clientMid.substring(0, 1)); append(".")
            }
        }.trim()
}

/** Записавшийся на занятие клиент (отметка посещений тренером) */
data class SessionClientRow(
    val id: Long,
    val clientLast: String,
    val clientFirst: String,
    val clientMid: String?,
    val status: String
) {
    val clientFio: String
        get() = buildString {
            append(clientLast); append(" "); append(clientFirst)
            if (!clientMid.isNullOrBlank()) {
                append(" "); append(clientMid.substring(0, 1)); append(".")
            }
        }
}

/** Запись журнала проходов через турникет */
data class AccessRow(
    val id: Long,
    val clientLast: String,
    val clientFirst: String,
    val clientMid: String?,
    val visitDateTime: String?,
    val status: String?
) {
    val clientFio: String
        get() = buildString {
            append(clientLast); append(" "); append(clientFirst)
            if (!clientMid.isNullOrBlank()) {
                append(" "); append(clientMid.substring(0, 1)); append(".")
            }
        }
}

/** Итог финансового отчёта за период */
data class ReportTotalRow(
    val total: Double?,
    val count: Int
)

/** Разбивка отчёта по способу оплаты или типу абонемента */
data class GroupTotalRow(
    val label: String,
    val total: Double?
)
