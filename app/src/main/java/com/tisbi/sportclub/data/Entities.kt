package com.tisbi.sportclub.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Сущности Room девяти таблиц базы данных ИС «Спортивный клуб».
 *
 * Имена таблиц и столбцов совпадают с реляционной моделью
 * (пояснительная записка, раздел 1.4): каждая таблица имеет суррогатный
 * первичный ключ ID с автоувеличением, связи реализованы внешними ключами.
 * Room включает контроль внешних ключей (PRAGMA foreign_keys) автоматически.
 */

@Entity(
    tableName = "Clients",
    indices = [Index("LastName"), Index(value = ["CardNumber"], unique = true)]
)
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "ID") val id: Long = 0,
    @ColumnInfo(name = "LastName") val lastName: String,
    @ColumnInfo(name = "FirstName") val firstName: String,
    @ColumnInfo(name = "MiddleName") val middleName: String?,
    @ColumnInfo(name = "Gender") val gender: String?,
    @ColumnInfo(name = "BirthDate") val birthDate: String?,
    @ColumnInfo(name = "Phone") val phone: String,
    @ColumnInfo(name = "Email") val email: String?,
    @ColumnInfo(name = "CardNumber") val cardNumber: String?,
    @ColumnInfo(name = "RegistrationDate") val registrationDate: String?
) {
    /** Фамилия с инициалами: «Иванова Анна С.» */
    val fio: String
        get() = buildString {
            append(lastName)
            append(" ")
            append(firstName)
            if (!middleName.isNullOrBlank()) {
                append(" ")
                append(middleName.substring(0, 1))
                append(".")
            }
        }

    /** Полное ФИО */
    val fioFull: String
        get() = listOfNotNull(lastName, firstName, middleName?.takeIf { it.isNotBlank() })
            .joinToString(" ")
}

@Entity(tableName = "Trainers", indices = [Index("LastName")])
data class TrainerEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "ID") val id: Long = 0,
    @ColumnInfo(name = "LastName") val lastName: String,
    @ColumnInfo(name = "FirstName") val firstName: String,
    @ColumnInfo(name = "MiddleName") val middleName: String?,
    @ColumnInfo(name = "Phone") val phone: String?,
    @ColumnInfo(name = "Specialization") val specialization: String?,
    @ColumnInfo(name = "HireDate") val hireDate: String?
) {
    val fio: String
        get() = buildString {
            append(lastName)
            append(" ")
            append(firstName)
            if (!middleName.isNullOrBlank()) {
                append(" ")
                append(middleName.substring(0, 1))
                append(".")
            }
        }
}

@Entity(tableName = "MembershipTypes")
data class MembershipTypeEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "ID") val id: Long = 0,
    @ColumnInfo(name = "TypeName") val typeName: String,
    @ColumnInfo(name = "Duration") val duration: Int,
    @ColumnInfo(name = "Price") val price: Double,
    @ColumnInfo(name = "Description") val description: String?
)

@Entity(
    tableName = "Memberships",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["ID"], childColumns = ["ID_Client"]
        ),
        ForeignKey(
            entity = MembershipTypeEntity::class,
            parentColumns = ["ID"], childColumns = ["ID_MembershipType"]
        )
    ],
    indices = [Index("ID_Client"), Index("ID_MembershipType")]
)
data class MembershipEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "ID") val id: Long = 0,
    @ColumnInfo(name = "ID_Client") val idClient: Long,
    @ColumnInfo(name = "ID_MembershipType") val idMembershipType: Long,
    @ColumnInfo(name = "PurchasePrice") val purchasePrice: Double?,
    @ColumnInfo(name = "StartDate") val startDate: String?,
    @ColumnInfo(name = "EndDate") val endDate: String?,
    @ColumnInfo(name = "Status") val status: String?
)

@Entity(
    tableName = "Payments",
    foreignKeys = [
        ForeignKey(
            entity = MembershipEntity::class,
            parentColumns = ["ID"], childColumns = ["ID_Membership"]
        )
    ],
    indices = [Index("ID_Membership")]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "ID") val id: Long = 0,
    @ColumnInfo(name = "ID_Membership") val idMembership: Long?,
    @ColumnInfo(name = "PaymentDate") val paymentDate: String?,
    @ColumnInfo(name = "Amount") val amount: Double?,
    @ColumnInfo(name = "PaymentMethod") val paymentMethod: String?,
    @ColumnInfo(name = "Status") val status: String?
)

@Entity(tableName = "SessionTypes")
data class SessionTypeEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "ID") val id: Long = 0,
    @ColumnInfo(name = "TypeName") val typeName: String,
    @ColumnInfo(name = "Price") val price: Double?
)

@Entity(
    tableName = "WorkoutSessions",
    foreignKeys = [
        ForeignKey(
            entity = SessionTypeEntity::class,
            parentColumns = ["ID"], childColumns = ["ID_SessionType"]
        ),
        ForeignKey(
            entity = TrainerEntity::class,
            parentColumns = ["ID"], childColumns = ["ID_Trainer"]
        )
    ],
    indices = [Index("ID_SessionType"), Index("ID_Trainer"), Index("StartDateTime")]
)
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "ID") val id: Long = 0,
    @ColumnInfo(name = "SessionName") val sessionName: String,
    @ColumnInfo(name = "ID_SessionType") val idSessionType: Long?,
    @ColumnInfo(name = "ID_Trainer") val idTrainer: Long?,
    @ColumnInfo(name = "StartDateTime") val startDateTime: String?,
    @ColumnInfo(name = "Duration") val duration: Int,
    @ColumnInfo(name = "MaxParticipants") val maxParticipants: Int,
    @ColumnInfo(name = "Hall") val hall: String?
)

@Entity(
    tableName = "Attendance",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["ID"], childColumns = ["ID_Client"]
        ),
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["ID"], childColumns = ["ID_Session"]
        )
    ],
    indices = [Index("ID_Client"), Index("ID_Session")]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "ID") val id: Long = 0,
    @ColumnInfo(name = "ID_Client") val idClient: Long,
    /** NULL – свободное посещение по карте через турникет */
    @ColumnInfo(name = "ID_Session") val idSession: Long?,
    @ColumnInfo(name = "VisitDateTime") val visitDateTime: String?,
    @ColumnInfo(name = "Paid") val paid: Boolean,
    @ColumnInfo(name = "Status") val status: String
)

@Entity(
    tableName = "Users",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["ID"], childColumns = ["ID_Client"]
        ),
        ForeignKey(
            entity = TrainerEntity::class,
            parentColumns = ["ID"], childColumns = ["ID_Trainer"]
        )
    ],
    indices = [Index("ID_Client"), Index("ID_Trainer"), Index(value = ["Login"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "ID") val id: Long = 0,
    @ColumnInfo(name = "Login") val login: String,
    @ColumnInfo(name = "PasswordHash") val passwordHash: String,
    @ColumnInfo(name = "Role") val role: String,
    @ColumnInfo(name = "ID_Client") val idClient: Long?,
    @ColumnInfo(name = "ID_Trainer") val idTrainer: Long?,
    @ColumnInfo(name = "FullName") val fullName: String?
)
