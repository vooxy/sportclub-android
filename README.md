# 🏋️ ИС «Спортивный клуб» — мобильное приложение

[![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)](https://developer.android.com/jetpack/compose)
[![Room](https://img.shields.io/badge/DB-Room%203.0.3-2E7D32?logo=sqlite&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![API](https://img.shields.io/badge/min%20SDK-26%20(Android%208.0)-blue)]()

Мобильное приложение корпоративной информационной системы **«Спортивный клуб»** для платформы Android.
Приложение объединяет в себе интерфейсы всех ролей клуба — от клиента до бухгалтерии — и работает
с локальной базой данных SQLite через библиотеку **Room** с полным контролем целостности:
внешние ключи, транзакции `@Transaction` и **10 триггеров**.

Курсовая работа, Университет управления «ТИСБИ», группа П-311.

---

## 📹 Демонстрация работы

Видео со всеми ролями приложения (клиент, администратор, тренер, бухгалтерия) — **[docs/demo.mp4](docs/demo.mp4)**

| Вход и роли | Клиент: расписание |
|:---:|:---:|
| ![Вход](docs/screenshots/01_login.png) | ![Расписание](docs/screenshots/03_client_schedule.png) |

| Администратор: клиенты | Бухгалтерия: отчёт |
|:---:|:---:|
| ![Клиенты](docs/screenshots/08_admin_clients.png) | ![Отчёт](docs/screenshots/26_buh_reports.png) |

> Все скриншоты — из работающего приложения на эмуляторе Pixel 8, папка [docs/screenshots](docs/screenshots).

## 🧰 Стек разработки

| Компонент | Назначение | Версия |
|---|---|---|
| **Kotlin** | язык приложения | 2.1.21 |
| **Jetpack Compose + Material 3** | декларативный UI | BOM 2025.06.01 |
| **Room (генерация кода — KSP)** | доступ к SQLite: сущности, DAO, база данных | 3.0.3 |
| **Kotlin Coroutines и Flow** | фоновое выполнение запросов и наблюдаемые данные | из состава Kotlin |
| **Lifecycle ViewModel / Runtime Compose** | состояния экранов и подписка в Compose | 2.9.1 |
| **Gradle / AGP** | сборка | 8.14.1 / 8.10.1 |
| **PlantUML** | CASE-средство для диаграмм ([docs/diagrams](docs/diagrams)) | 1.2025.7 |
| **Android Studio** | среда разработки | — |

## 🏗️ Архитектура

`Compose-экраны → ViewModel (StateFlow) → Repository → DAO (Room) → SQLite`

- **Entity** — 9 аннотируемых сущностей таблиц с первичными и внешними ключами и индексами
- **DAO** — SQL-запросы: наблюдаемые чтения возвращают `Flow` (экран обновляется при
  изменении данных), записи — приостанавливаемые `suspend`; составные операции — `@Transaction`
- **Database** — `AppDatabase` в единственном экземпляре, контрольные данные (`assets/db/seed.sql`)
  загружаются в `onCreate`, триггеры (`assets/db/triggers.sql`) регистрируются в `onOpen`

## 📱 Возможности по ролям

Пароль всех демо-учётных записей — `1234`

- **Клиент** (`client1`) — статус абонемента и остаток дней, расписание с фильтрами, запись на занятие
  (с проверкой абонемента и свободных мест), отмена записи, покупка/продление абонемента с онлайн-оплатой, история посещений
- **Администратор** (`admin`) — клиенты (валидация ФИО/телефона/e-mail, автогенерация карты и учётки),
  тренеры, расписание с контролем пересечений по залу и тренеру, абонементы (продление, заморозка, закрытие),
  журнал платежей, «турникет» по номеру карты, справочники типов
- **Тренер** (`trainer1`) — свои предстоящие и проведённые занятия, отметка посещений
- **Бухгалтерия** (`buh`) — журнал платежей за период, финансовый отчёт с разбивкой по способам оплаты
  и типам абонементов, выгрузка CSV

## 🗄️ Целостность данных

9 таблиц со связями через внешние ключи. Десять триггеров SQLite — [assets/db/triggers.sql](app/src/main/assets/db/triggers.sql):

| Триггер | Правило |
|---|---|
| `trg_attendance_unique` | запрет повторной записи на занятие |
| `trg_attendance_capacity` | запрет записи без свободных мест |
| `trg_attendance_membership` | запись только при действующем абонементе |
| `trg_membership_single_active` | один действующий абонемент у клиента |
| `trg_membership_dates` | дата окончания позже даты начала |
| `trg_membership_autoclose` | автозакрытие истёкшего абонемента |
| `trg_payment_positive` | неотрицательная сумма платежа |
| `trg_client_delete_guard` | запрет удаления клиента с платежами |
| `trg_session_past` | запрет занятия в прошедшем времени |
| `trg_session_duration` | длительность занятия 30–300 минут |

При первом запуске база создаётся автоматически и заполняется контрольными данными
(≥10 записей в каждой таблице).

## 🚀 Установка и запуск

**Вариант 1 — готовый APK:** скачать [SportClub.apk](SportClub.apk), открыть на телефоне
(Android 8.0+), разрешить установку из неизвестных источников.

**Вариант 2 — из исходников:**
```bash
git clone <адрес репозитория>
# открыть папку проекта в Android Studio → File → Open
# дождаться синхронизации Gradle → Run ▶ на эмуляторе или устройстве
```

Сборка APK из командной строки: `./gradlew assembleDebug`
(результат: `app/build/outputs/apk/debug/app-debug.apk`).

## 📂 Структура проекта

```
app/src/main/java/com/tisbi/sportclub/
├── MainActivity.kt           # точка входа, маршрутизация по ролям
├── SportClubApp.kt           # Application, менеджер сессии пользователя
├── data/
│   ├── Entities.kt           # сущности Room девяти таблиц (PK, FK, индексы)
│   ├── Models.kt             # Row-проекции JOIN-запросов и справочники статусов
│   ├── AppDao.kt             # SQL-запросы: Flow / suspend / @Transaction
│   └── AppDatabase.kt         # база Room: единственный экземпляр, seed + триггеры
├── repo/Repos.kt             # репозитории: проверки правил, операции над DAO
└── ui/
    ├── viewmodel/            # ViewModel по ролям: StateFlow, viewModelScope
    ├── login/                 # экран входа
    ├── client/               # интерфейс клиента
    ├── admin/                # интерфейс администратора
    ├── trainer/              # интерфейс тренера
    ├── accountant/           # интерфейс бухгалтерии
    ├── common/               # общие компоненты и формы
    └── theme/                # цвета Material 3 (тёмная/светлая темы)
```

Диаграммы проектирования (UML, ER, архитектура, последовательность, навигация) — в
[docs/diagrams](docs/diagrams), исходники PlantUML там же.

## 📄 Лицензия

Учебный проект. © Салахов К.Ф., 2026
