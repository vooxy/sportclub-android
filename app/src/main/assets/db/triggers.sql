-- Триггеры контроля целостности ИС «Спортивный клуб».
-- Регистрируются при каждом открытии базы (идемпотентно, IF NOT EXISTS)
-- и выполняются после начального заполнения, поэтому не срабатывают
-- на загрузку контрольных данных.

CREATE TRIGGER IF NOT EXISTS trg_attendance_unique
BEFORE INSERT ON Attendance
FOR EACH ROW WHEN NEW.ID_Session IS NOT NULL AND NEW.Status = 'Записан'
BEGIN
    SELECT CASE WHEN EXISTS (
        SELECT 1 FROM Attendance a
        WHERE a.ID_Session = NEW.ID_Session
          AND a.ID_Client = NEW.ID_Client
          AND a.Status IN ('Записан', 'Пришёл')
    ) THEN RAISE(ABORT, 'Клиент уже записан на это занятие') END;
END
#####
CREATE TRIGGER IF NOT EXISTS trg_attendance_capacity
BEFORE INSERT ON Attendance
FOR EACH ROW WHEN NEW.ID_Session IS NOT NULL AND NEW.Status = 'Записан'
BEGIN
    SELECT CASE WHEN (
        SELECT COUNT(*) FROM Attendance a
        WHERE a.ID_Session = NEW.ID_Session
          AND a.Status IN ('Записан', 'Пришёл')
    ) >= COALESCE((
        SELECT MaxParticipants FROM WorkoutSessions WHERE ID = NEW.ID_Session
    ), 0) THEN RAISE(ABORT, 'Свободных мест на занятии нет') END;
END
#####
CREATE TRIGGER IF NOT EXISTS trg_attendance_membership
BEFORE INSERT ON Attendance
FOR EACH ROW WHEN NEW.ID_Session IS NOT NULL AND NEW.Status = 'Записан'
BEGIN
    SELECT CASE WHEN NOT EXISTS (
        SELECT 1 FROM Memberships m
        WHERE m.ID_Client = NEW.ID_Client
          AND m.Status = 'Активен'
          AND m.EndDate >= date(NEW.VisitDateTime)
    ) THEN RAISE(ABORT, 'Запись возможна только при действующем абонементе') END;
END
#####
CREATE TRIGGER IF NOT EXISTS trg_membership_single_active
BEFORE INSERT ON Memberships
FOR EACH ROW WHEN NEW.Status = 'Активен'
BEGIN
    SELECT CASE WHEN EXISTS (
        SELECT 1 FROM Memberships m
        WHERE m.ID_Client = NEW.ID_Client
          AND m.Status = 'Активен'
          AND m.EndDate >= NEW.StartDate
    ) THEN RAISE(ABORT, 'У клиента уже есть действующий абонемент') END;
END
#####
CREATE TRIGGER IF NOT EXISTS trg_membership_dates
BEFORE INSERT ON Memberships
FOR EACH ROW WHEN NEW.EndDate <= NEW.StartDate
BEGIN
    SELECT RAISE(ABORT, 'Дата окончания абонемента должна быть позже даты начала');
END
#####
CREATE TRIGGER IF NOT EXISTS trg_membership_autoclose
AFTER UPDATE OF EndDate, Status ON Memberships
FOR EACH ROW
WHEN NEW.Status = 'Активен' AND NEW.EndDate < date('now')
BEGIN
    UPDATE Memberships SET Status = 'Неактивен' WHERE ID = NEW.ID;
END
#####
CREATE TRIGGER IF NOT EXISTS trg_payment_positive
BEFORE INSERT ON Payments
FOR EACH ROW WHEN NEW.Amount < 0
BEGIN
    SELECT RAISE(ABORT, 'Сумма платежа не может быть отрицательной');
END
#####
CREATE TRIGGER IF NOT EXISTS trg_client_delete_guard
BEFORE DELETE ON Clients
FOR EACH ROW WHEN EXISTS (
    SELECT 1 FROM Payments p
    JOIN Memberships m ON m.ID = p.ID_Membership
    WHERE m.ID_Client = OLD.ID
)
BEGIN
    SELECT RAISE(ABORT, 'У клиента есть платежи — удаление запрещено');
END
#####
CREATE TRIGGER IF NOT EXISTS trg_session_past
BEFORE INSERT ON WorkoutSessions
FOR EACH ROW WHEN NEW.StartDateTime <= datetime('now', 'localtime')
BEGIN
    SELECT RAISE(ABORT, 'Занятие нельзя назначать в прошедшее время');
END
#####
CREATE TRIGGER IF NOT EXISTS trg_session_duration
BEFORE INSERT ON WorkoutSessions
FOR EACH ROW WHEN NEW.Duration < 30 OR NEW.Duration > 300
BEGIN
    SELECT RAISE(ABORT, 'Длительность занятия должна быть от 30 до 300 минут');
END
