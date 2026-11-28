INSERT INTO Trainers (ID, LastName, FirstName, MiddleName, Phone, Specialization, HireDate) VALUES
(1,'Иванова','Анна','Сергеевна','+7 (917) 123-45-67','Йога',date('now','localtime','-900 day')),
(2,'Петров','Дмитрий','Александрович','+7 (917) 234-56-78','Кроссфит',date('now','localtime','-720 day')),
(3,'Смирнова','Елена','Викторовна','+7 (917) 345-67-89','Пилатес',date('now','localtime','-500 day')),
(4,'Гареев','Руслан','Маратович','+7 (917) 456-78-90','Бокс',date('now','localtime','-365 day')),
(5,'Козлов','Максим','Игоревич','+7 (917) 567-89-01','Плавание',date('now','localtime','-800 day')),
(6,'Ахметзянова','Гульнара','Рафиковна','+7 (917) 678-90-12','Фитнес',date('now','localtime','-450 day')),
(7,'Ситников','Андрей','Олегович','+7 (917) 789-01-23','Тренажёрный зал',date('now','localtime','-300 day')),
(8,'Якимова','Наталья','Петровна','+7 (917) 890-12-34','Растяжка',date('now','localtime','-600 day')),
(9,'Валеев','Тимур','Азатович','+7 (917) 901-23-45','Смешанные единоборства',date('now','localtime','-200 day')),
(10,'Романова','Екатерина','Сергеевна','+7 (917) 012-34-56','Аэробика',date('now','localtime','-150 day'))
#####
INSERT INTO Clients (ID, LastName, FirstName, MiddleName, Gender, BirthDate, Phone, Email, CardNumber, RegistrationDate) VALUES
(1,'Салахов','Карим','Фанисович','м','2004-05-12','+7 (987) 654-32-10','salakhov@mail.ru','СК-000001',date('now','localtime','-120 day')),
(2,'Кузнецова','Мария','Андреевна','ж','1998-11-03','+7 (987) 111-22-33','kuznetsova@gmail.com','СК-000002',date('now','localtime','-90 day')),
(3,'Ахметов','Тимур','Ринатович','м','1995-02-27','+7 (987) 222-33-44','ahmetov@yandex.ru','СК-000003',date('now','localtime','-200 day')),
(4,'Васильева','Ольга','Ивановна','ж','2000-07-15','+7 (987) 333-44-55','vasilyeva@rambler.ru','СК-000004',date('now','localtime','-60 day')),
(5,'Николаев','Артём','Павлович','м','1992-09-08','+7 (987) 444-55-66','nikolaev@mail.ru','СК-000005',date('now','localtime','-400 day')),
(6,'Гимадиева','Алия','Наилевна','ж','2003-03-21','+7 (987) 555-66-77','gimadieva@gmail.com','СК-000006',date('now','localtime','-10 day')),
(7,'Гарипов','Ильдар','Ринатович','м','1990-12-05','+7 (987) 666-77-88','garipov@yandex.ru','СК-000007',date('now','localtime','-320 day')),
(8,'Сафина','Регина','Марсовна','ж','1997-06-18','+7 (987) 777-88-99','safina@mail.ru','СК-000008',date('now','localtime','-75 day')),
(9,'Морозов','Егор','Дмитриевич','м','2001-01-30','+7 (987) 888-99-00','morozov@gmail.com','СК-000009',date('now','localtime','-45 day')),
(10,'Латыпова','Дина','Азатовна','ж','1999-08-22','+7 (987) 999-00-11','latypova@rambler.ru','СК-000010',date('now','localtime','-30 day')),
(11,'Хайруллин','Алан','Ринатович','м','1996-04-14','+7 (987) 000-11-22','khairullin@yandex.ru','СК-000011',date('now','localtime','-250 day')),
(12,'Ветрова','Ксения','Павловна','ж','2002-10-09','+7 (987) 121-23-34','vetrova@mail.ru','СК-000012',date('now','localtime','-15 day'))
#####
INSERT INTO MembershipTypes (ID, TypeName, Duration, Price, Description) VALUES
(1,'Безлимит на месяц',30,3500,'Посещение любых групповых занятий без ограничений'),
(2,'8 занятий',30,2800,'8 посещений групповых занятий в течение месяца'),
(3,'12 занятий',30,3800,'12 посещений групповых занятий в течение месяца'),
(4,'Годовой безлимит',365,25000,'Безлимитный доступ ко всем занятиям на год'),
(5,'Разовое посещение',1,500,'Одно посещение любого группового занятия'),
(6,'Студенческий',30,2000,'Безлимит на месяц при предъявлении студенческого билета'),
(7,'Безлимит на 3 месяца',90,9000,'Безлимитный доступ на три месяца'),
(8,'24 занятия',60,6500,'24 посещения в течение двух месяцев'),
(9,'Дневной безлимит',30,2500,'Безлимит по будням до 17:00'),
(10,'Семейный на месяц',30,5000,'Безлимит для клиента и одного члена семьи')
#####
INSERT INTO SessionTypes (ID, TypeName, Price) VALUES
(1,'Йога',500),(2,'Кроссфит',600),(3,'Пилатес',500),(4,'Бокс',700),(5,'Фитнес',500),
(6,'Плавание',600),(7,'Тренажёрный зал',550),(8,'Растяжка',450),
(9,'Смешанные единоборства',750),(10,'Аэробика',500)
#####
INSERT INTO WorkoutSessions (StartDateTime, SessionName, ID_SessionType, ID_Trainer, Duration, MaxParticipants, Hall) VALUES
(date(date('now','localtime','-6 day','weekday 1'),'-7 day') || ' 10:00', 'Утренняя йога', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+0 day') || ' 10:00', 'Утренняя йога', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+7 day') || ' 10:00', 'Утренняя йога', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'-7 day') || ' 18:00', 'Кроссфит', 2, 2, 60, 12, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'+0 day') || ' 18:00', 'Кроссфит', 2, 2, 60, 12, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'+7 day') || ' 18:00', 'Кроссфит', 2, 2, 60, 12, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'-6 day') || ' 19:00', 'Йога для начинающих', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+1 day') || ' 19:00', 'Йога для начинающих', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+8 day') || ' 19:00', 'Йога для начинающих', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'-6 day') || ' 12:00', 'Пилатес', 3, 3, 50, 10, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+1 day') || ' 12:00', 'Пилатес', 3, 3, 50, 10, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+8 day') || ' 12:00', 'Пилатес', 3, 3, 50, 10, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'-6 day') || ' 18:00', 'Бокс: группа новичков', 4, 4, 90, 8, 'Зал единоборств'),
(date(date('now','localtime','-6 day','weekday 1'),'+1 day') || ' 18:00', 'Бокс: группа новичков', 4, 4, 90, 8, 'Зал единоборств'),
(date(date('now','localtime','-6 day','weekday 1'),'+8 day') || ' 18:00', 'Бокс: группа новичков', 4, 4, 90, 8, 'Зал единоборств'),
(date(date('now','localtime','-6 day','weekday 1'),'-5 day') || ' 18:00', 'Кроссфит', 2, 2, 60, 12, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'+2 day') || ' 18:00', 'Кроссфит', 2, 2, 60, 12, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'+9 day') || ' 18:00', 'Кроссфит', 2, 2, 60, 12, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'-5 day') || ' 10:00', 'Утренняя йога', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+2 day') || ' 10:00', 'Утренняя йога', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+9 day') || ' 10:00', 'Утренняя йога', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'-5 day') || ' 20:00', 'Силовая тренировка', 7, 7, 90, 12, 'Тренажёрный зал'),
(date(date('now','localtime','-6 day','weekday 1'),'+2 day') || ' 20:00', 'Силовая тренировка', 7, 7, 90, 12, 'Тренажёрный зал'),
(date(date('now','localtime','-6 day','weekday 1'),'+9 day') || ' 20:00', 'Силовая тренировка', 7, 7, 90, 12, 'Тренажёрный зал'),
(date(date('now','localtime','-6 day','weekday 1'),'-4 day') || ' 12:00', 'Пилатес', 3, 3, 50, 10, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+3 day') || ' 12:00', 'Пилатес', 3, 3, 50, 10, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+10 day') || ' 12:00', 'Пилатес', 3, 3, 50, 10, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'-4 day') || ' 18:00', 'Бокс: группа новичков', 4, 4, 90, 8, 'Зал единоборств'),
(date(date('now','localtime','-6 day','weekday 1'),'+3 day') || ' 18:00', 'Бокс: группа новичков', 4, 4, 90, 8, 'Зал единоборств'),
(date(date('now','localtime','-6 day','weekday 1'),'+10 day') || ' 18:00', 'Бокс: группа новичков', 4, 4, 90, 8, 'Зал единоборств'),
(date(date('now','localtime','-6 day','weekday 1'),'-3 day') || ' 10:00', 'Утренняя йога', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+4 day') || ' 10:00', 'Утренняя йога', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+11 day') || ' 10:00', 'Утренняя йога', 1, 1, 60, 15, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'-3 day') || ' 18:00', 'Кроссфит', 2, 2, 60, 12, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'+4 day') || ' 18:00', 'Кроссфит', 2, 2, 60, 12, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'+11 day') || ' 18:00', 'Кроссфит', 2, 2, 60, 12, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'-3 day') || ' 19:00', 'Растяжка', 8, 8, 45, 14, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+4 day') || ' 19:00', 'Растяжка', 8, 8, 45, 14, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'+11 day') || ' 19:00', 'Растяжка', 8, 8, 45, 14, 'Зал №1'),
(date(date('now','localtime','-6 day','weekday 1'),'-2 day') || ' 11:00', 'Фитнес-программа', 5, 6, 60, 20, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'+5 day') || ' 11:00', 'Фитнес-программа', 5, 6, 60, 20, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'+12 day') || ' 11:00', 'Фитнес-программа', 5, 6, 60, 20, 'Зал №2'),
(date(date('now','localtime','-6 day','weekday 1'),'-2 day') || ' 09:00', 'Плавание: техника', 6, 5, 60, 10, 'Бассейн'),
(date(date('now','localtime','-6 day','weekday 1'),'+5 day') || ' 09:00', 'Плавание: техника', 6, 5, 60, 10, 'Бассейн'),
(date(date('now','localtime','-6 day','weekday 1'),'+12 day') || ' 09:00', 'Плавание: техника', 6, 5, 60, 10, 'Бассейн')
#####
INSERT INTO Memberships (ID, ID_Client, ID_MembershipType, PurchasePrice, StartDate, EndDate, Status) VALUES
(1,1,1,3500,date('now','localtime','-5 day'),date('now','localtime','+25 day'),'Активен'),
(2,2,2,2800,date('now','localtime','-10 day'),date('now','localtime','+20 day'),'Активен'),
(3,3,1,3500,date('now','localtime','-40 day'),date('now','localtime','-10 day'),'Неактивен'),
(4,4,3,3800,date('now','localtime','-8 day'),date('now','localtime','+52 day'),'Заморожен'),
(5,5,4,25000,date('now','localtime','-100 day'),date('now','localtime','+265 day'),'Активен'),
(6,7,7,9000,date('now','localtime','-60 day'),date('now','localtime','+30 day'),'Активен'),
(7,8,6,2000,date('now','localtime','-25 day'),date('now','localtime','+5 day'),'Активен'),
(8,9,5,500,date('now','localtime','-15 day'),date('now','localtime','-14 day'),'Закрыт'),
(9,10,9,2500,date('now','localtime','-28 day'),date('now','localtime','+12 day'),'Активен'),
(10,11,8,6500,date('now','localtime','-50 day'),date('now','localtime','+10 day'),'Активен'),
(11,2,5,500,date('now','localtime','-90 day'),date('now','localtime','-89 day'),'Закрыт'),
(12,7,5,500,date('now','localtime','-150 day'),date('now','localtime','-149 day'),'Закрыт')
#####
INSERT INTO Payments (ID, ID_Membership, PaymentDate, Amount, PaymentMethod, Status) VALUES
(1,1,date('now','localtime','-5 day') || ' 12:30',3500,'Онлайн-перевод','Оплачен'),
(2,2,date('now','localtime','-10 day') || ' 18:05',2800,'Банковская карта','Оплачен'),
(3,3,date('now','localtime','-40 day') || ' 11:00',3500,'Наличные','Оплачен'),
(4,4,date('now','localtime','-8 day') || ' 14:20',3800,'Банковская карта','Оплачен'),
(5,5,date('now','localtime','-100 day') || ' 10:15',25000,'Онлайн-перевод','Оплачен'),
(6,6,date('now','localtime','-60 day') || ' 16:40',9000,'Банковская карта','Оплачен'),
(7,7,date('now','localtime','-25 day') || ' 09:50',2000,'Наличные','Оплачен'),
(8,8,date('now','localtime','-15 day') || ' 13:10',500,'Наличные','Оплачен'),
(9,9,date('now','localtime','-28 day') || ' 19:30',2500,'Онлайн-перевод','Оплачен'),
(10,10,date('now','localtime','-50 day') || ' 17:25',6500,'Банковская карта','Оплачен'),
(11,11,date('now','localtime','-90 day') || ' 12:00',500,'Наличные','Оплачен'),
(12,12,date('now','localtime','-150 day') || ' 15:45',500,'Наличные','Оплачен')
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 1, s.ID, s.StartDateTime, 1, 'Пришёл'
FROM WorkoutSessions s
WHERE s.SessionName = 'Утренняя йога' AND datetime(s.StartDateTime) < datetime('now','localtime')
ORDER BY s.StartDateTime DESC LIMIT 1
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 2, s.ID, s.StartDateTime, 1, 'Пришёл'
FROM WorkoutSessions s
WHERE s.SessionName = 'Утренняя йога' AND datetime(s.StartDateTime) < datetime('now','localtime')
ORDER BY s.StartDateTime DESC LIMIT 1
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 5, s.ID, s.StartDateTime, 1, 'Пришёл'
FROM WorkoutSessions s
WHERE s.SessionName = 'Утренняя йога' AND datetime(s.StartDateTime) < datetime('now','localtime')
ORDER BY s.StartDateTime DESC LIMIT 1
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 1, s.ID, s.StartDateTime, 1, 'Пришёл'
FROM WorkoutSessions s
WHERE s.SessionName = 'Кроссфит' AND datetime(s.StartDateTime) < datetime('now','localtime')
ORDER BY s.StartDateTime DESC LIMIT 1
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 7, s.ID, s.StartDateTime, 1, 'Пришёл'
FROM WorkoutSessions s
WHERE s.SessionName = 'Кроссфит' AND datetime(s.StartDateTime) < datetime('now','localtime')
ORDER BY s.StartDateTime DESC LIMIT 1
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 4, s.ID, s.StartDateTime, 1, 'Отменил'
FROM WorkoutSessions s
WHERE s.SessionName = 'Бокс: группа новичков' AND datetime(s.StartDateTime) < datetime('now','localtime')
ORDER BY s.StartDateTime DESC LIMIT 1
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 9, s.ID, s.StartDateTime, 1, 'Пришёл'
FROM WorkoutSessions s
WHERE s.SessionName = 'Бокс: группа новичков' AND datetime(s.StartDateTime) < datetime('now','localtime')
ORDER BY s.StartDateTime DESC LIMIT 1
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 10, s.ID, s.StartDateTime, 1, 'Пришёл'
FROM WorkoutSessions s
WHERE s.SessionName = 'Пилатес' AND datetime(s.StartDateTime) < datetime('now','localtime')
ORDER BY s.StartDateTime DESC LIMIT 1
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 8, s.ID, s.StartDateTime, 1, 'Пришёл'
FROM WorkoutSessions s
WHERE s.SessionName = 'Пилатес' AND datetime(s.StartDateTime) < datetime('now','localtime')
ORDER BY s.StartDateTime DESC LIMIT 1
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 11, s.ID, s.StartDateTime, 1, 'Пришёл'
FROM WorkoutSessions s
WHERE s.SessionName = 'Плавание: техника' AND datetime(s.StartDateTime) < datetime('now','localtime')
ORDER BY s.StartDateTime DESC LIMIT 1
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status) VALUES
(5, NULL, date('now','localtime','-1 day') || ' 09:30', 1, 'Пришёл'),
(1, NULL, date('now','localtime','-2 day') || ' 08:15', 1, 'Пришёл')
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 1, s.ID, s.StartDateTime, 1, 'Записан'
FROM WorkoutSessions s
WHERE s.SessionName = 'Утренняя йога' AND datetime(s.StartDateTime) > datetime('now','localtime')
ORDER BY s.StartDateTime ASC LIMIT 1 OFFSET 0
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 2, s.ID, s.StartDateTime, 1, 'Записан'
FROM WorkoutSessions s
WHERE s.SessionName = 'Утренняя йога' AND datetime(s.StartDateTime) > datetime('now','localtime')
ORDER BY s.StartDateTime ASC LIMIT 1 OFFSET 0
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 1, s.ID, s.StartDateTime, 1, 'Записан'
FROM WorkoutSessions s
WHERE s.SessionName = 'Утренняя йога' AND datetime(s.StartDateTime) > datetime('now','localtime')
ORDER BY s.StartDateTime ASC LIMIT 1 OFFSET 1
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 2, s.ID, s.StartDateTime, 1, 'Записан'
FROM WorkoutSessions s
WHERE s.SessionName = 'Кроссфит' AND datetime(s.StartDateTime) > datetime('now','localtime')
ORDER BY s.StartDateTime ASC LIMIT 1 OFFSET 0
#####
INSERT INTO Attendance (ID_Client, ID_Session, VisitDateTime, Paid, Status)
SELECT 10, s.ID, s.StartDateTime, 1, 'Записан'
FROM WorkoutSessions s
WHERE s.SessionName = 'Растяжка' AND datetime(s.StartDateTime) > datetime('now','localtime')
ORDER BY s.StartDateTime ASC LIMIT 1 OFFSET 0
#####
INSERT INTO Users (ID, Login, PasswordHash, Role, ID_Client, ID_Trainer, FullName) VALUES
(1,'admin','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Администратор',NULL,NULL,'Администратор клуба'),
(2,'buh','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Бухгалтер',NULL,NULL,'Бухгалтерия'),
(3,'trainer1','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Тренер',NULL,1,'Иванова Анна Сергеевна'),
(4,'trainer2','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Тренер',NULL,2,'Петров Дмитрий Александрович'),
(5,'trainer3','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Тренер',NULL,3,'Смирнова Елена Викторовна'),
(6,'trainer4','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Тренер',NULL,4,'Гареев Руслан Маратович'),
(7,'trainer5','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Тренер',NULL,5,'Козлов Максим Игоревич'),
(8,'trainer6','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Тренер',NULL,6,'Ахметзянова Гульнара Рафиковна'),
(9,'trainer7','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Тренер',NULL,7,'Ситников Андрей Олегович'),
(10,'trainer8','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Тренер',NULL,8,'Якимова Наталья Петровна'),
(11,'trainer9','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Тренер',NULL,9,'Валеев Тимур Азатович'),
(12,'trainer10','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Тренер',NULL,10,'Романова Екатерина Сергеевна'),
(13,'client1','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',1,NULL,'Салахов Карим Фанисович'),
(14,'client2','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',2,NULL,'Кузнецова Мария Андреевна'),
(15,'client3','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',3,NULL,'Ахметов Тимур Ринатович'),
(16,'client4','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',4,NULL,'Васильева Ольга Ивановна'),
(17,'client5','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',5,NULL,'Николаев Артём Павлович'),
(18,'client6','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',6,NULL,'Гимадиева Алия Наилевна'),
(19,'client7','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',7,NULL,'Гарипов Ильдар Ринатович'),
(20,'client8','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',8,NULL,'Сафина Регина Марсовна'),
(21,'client9','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',9,NULL,'Морозов Егор Дмитриевич'),
(22,'client10','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',10,NULL,'Латыпова Дина Азатовна'),
(23,'client11','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',11,NULL,'Хайруллин Алан Ринатович'),
(24,'client12','03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4','Клиент',12,NULL,'Ветрова Ксения Павловна')
