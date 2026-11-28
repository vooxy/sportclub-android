package com.tisbi.sportclub.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.AndroidSQLiteDriver

/**
 * База данных Room ИС «Спортивный клуб» (файл sport_club.db).
 *
 * Таблицы и индексы формируются из классов-сущностей. Начальное заполнение
 * контрольными данными выполняется SQL-скриптом assets/db/seed.sql
 * в обработчике onCreate при первом создании базы; триггеры контроля
 * целостности регистрируются скриптом assets/db/triggers.sql при каждом
 * открытии базы (после заполнения). Обработчики Room 3 объявлены
 * приостанавливаемыми и выполняются в корутине открытия базы.
 * Экземпляр базы создаётся в единственном числе на всё приложение.
 */
@Database(
    entities = [
        ClientEntity::class, TrainerEntity::class, MembershipTypeEntity::class,
        MembershipEntity::class, PaymentEntity::class, SessionTypeEntity::class,
        WorkoutSessionEntity::class, AttendanceEntity::class, UserEntity::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dao(): AppDao

    companion object {
        private const val DB_NAME = "sport_club.db"

        @Volatile
        private var instance: AppDatabase? = null

        /** Единственный экземпляр базы на приложение */
        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }

        private fun build(context: Context): AppDatabase =
            Room.databaseBuilder<AppDatabase>(context, DB_NAME)
                .setDriver(AndroidSQLiteDriver())
                .addCallback(object : RoomDatabase.Callback() {
                    override suspend fun onCreate(connection: SQLiteConnection) {
                        super.onCreate(connection)
                        execSqlFile(context, connection, "seed.sql")
                    }

                    override suspend fun onOpen(connection: SQLiteConnection) {
                        super.onOpen(connection)
                        // Триггеры создаются после начального заполнения;
                        // идемпотентная регистрация сохраняет их и после миграций
                        execSqlFile(context, connection, "triggers.sql")
                    }
                })
                .build()

        /** Выполняет SQL-скрипт из assets; операторы разделены строкой ##### */
        private suspend fun execSqlFile(
            context: Context, connection: SQLiteConnection, fileName: String
        ) {
            val script = runCatching {
                context.assets.open("db/$fileName").bufferedReader().use { it.readText() }
            }.getOrNull() ?: return
            // Внутри тела триггеров встречаются точки с запятой,
            // поэтому простой сплит по «;» недопустим: операторы
            // разделяются отдельной строкой #####
            script.split(Regex("(?m)^#####\\s*$")).forEach { statement ->
                val sql = statement.trim()
                if (sql.isNotEmpty()) {
                    runCatching {
                        connection.prepare(sql).use { stmt -> stmt.step() }
                    }
                }
            }
        }
    }
}
