------------------------------------------------------------
-- 1. ELIMINAR Y CREAR BASE DE DATOS
------------------------------------------------------------
USE master;  -- Cambiamos al contexto principal del servidor
GO
-- Si existe la base de datos, la eliminamos para crearla limpia
IF DB_ID('TurismoLunahuana') IS NOT NULL
BEGIN
    ALTER DATABASE TurismoLunahuana SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE TurismoLunahuana;
END;
GO
-- Crear la base de datos
CREATE DATABASE TurismoLunahuana;
GO
-- Usar la base de datos recién creada
USE TurismoLunahuana;
GO

------------------------------------------------------------
-- 2. CREACIÓN DE ESQUEMAS
------------------------------------------------------------
CREATE SCHEMA Turismo;   -- Esquema principal del sistema de turismo
GO
CREATE SCHEMA Finanzas;  -- Esquema para área financiera
GO

------------------------------------------------------------
-- 3. TIPOS DE DATOS PERSONALIZADOS
------------------------------------------------------------
CREATE TYPE Turismo.DniType            FROM VARCHAR(15)   NOT NULL;  -- Tipo para documentos
GO
CREATE TYPE Turismo.EmailType          FROM VARCHAR(120)  NOT NULL;  -- Tipo para emails
GO
CREATE TYPE Turismo.MoneyType          FROM DECIMAL(10,2);           -- Tipo para montos
GO
CREATE TYPE Turismo.JsonDescription    FROM NVARCHAR(MAX);           -- Tipo para descripciones JSON
GO
CREATE TYPE Finanzas.MoneyType         FROM DECIMAL(10,2);
GO
CREATE TYPE Finanzas.PaymentMethodType FROM VARCHAR(20);
GO
CREATE TYPE Finanzas.CurrencyType      FROM CHAR(3);
GO

------------------------------------------------------------
-- 4. TABLAS MAESTRAS
------------------------------------------------------------
-- ========================================================
-- TABLA: ACTIVITY (MAESTRA)
-- Contiene todas las actividades turísticas
-- Cumple con: PK / CHECK / DEFAULT / UNIQUE
-- ========================================================

CREATE TABLE Turismo.activity (
    id_activity INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    description NVARCHAR(MAX) NOT NULL,
    duration_hours INT CHECK (duration_hours > 0),
    max_quota INT CHECK (max_quota > 0),
    price DECIMAL(10,2) CHECK (price >= 0),
    location NVARCHAR(100) NOT NULL,
    difficulty INT CHECK (difficulty BETWEEN 1 AND 5),
    activity_date DATE DEFAULT GETDATE(),
    state BIT NOT NULL DEFAULT 1,
    CONSTRAINT UQ_activity_name UNIQUE (name)
);
GO

-- ========================================================
-- TABLA: CUSTOMER (MAESTRA)
-- Contiene clientes registrados
-- Incluye: PK, UNIQUE, CHECK, DEFAULT
-- ========================================================
CREATE TABLE Turismo.customer
(
    id_customer INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    last_name NVARCHAR(100) NOT NULL,
    birth_date DATE,
    doc_type CHAR(3) CHECK (doc_type IN ('DNI','CE')),
    doc_number Turismo.DniType UNIQUE,
    email Turismo.EmailType UNIQUE,
    phone_number VARCHAR(15),
    state BIT DEFAULT 1
);
GO

-- ========================================================
-- TABLA: GUIDE (MAESTRA)
-- Guías turísticos registrados
-- ========================================================
CREATE TABLE Turismo.guide
(
    id_guide INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    last_name NVARCHAR(100) NOT NULL,
    license VARCHAR(50) UNIQUE,
    hire_date DATE,
    hourly_rate SMALLMONEY,
    specialty VARCHAR(50),
    certifications NVARCHAR(MAX) CHECK (ISJSON(certifications)=1),
    state BIT DEFAULT 1
);
GO

-- ========================================================
-- TABLA: EQUIPMENT (MAESTRA)
-- Equipos disponibles
-- ========================================================
CREATE TABLE Turismo.equipment
(
    id_equipment INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description NVARCHAR(MAX),
    size CHAR(3),
    quantity_total SMALLINT CHECK (quantity_total >= 0),
    quantity_available SMALLINT CHECK (quantity_available >= 0),
    purchase_date DATE,
    state BIT DEFAULT 1
);
GO

-- ========================================================
-- TABLA: TRANSPORT (MAESTRA)
-- Vehículos del sistema
-- ========================================================
CREATE TABLE Turismo.transport
(
    id_transport INT IDENTITY(1,1) PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    plate VARCHAR(10) UNIQUE,
    capacity TINYINT CHECK (capacity > 0),
    model_year SMALLINT,
    last_revision DATE,
    fuel_type CHAR(1) CHECK (fuel_type IN ('G','D','E')),
    driver_name NVARCHAR(100),
    state BIT DEFAULT 1
);
GO

------------------------------------------------------------
-- 5. TABLAS TRANSACCIONALES
------------------------------------------------------------
-- ========================================================
-- TABLA: ACTIVITY_SCHEDULE
-- Horarios de actividades con guías asignados
-- ========================================================
CREATE TABLE Turismo.activity_schedule
(
    id_schedule INT IDENTITY(1,1) PRIMARY KEY,
    id_activity INT NOT NULL,
    id_guide INT NOT NULL,
    start_date_time DATETIME2 NOT NULL,
    end_date_time DATETIME2 NOT NULL,
    current_quota SMALLINT DEFAULT 0 CHECK (current_quota >= 0),
    state BIT DEFAULT 1,
    CONSTRAINT CK_schedule_dates CHECK (end_date_time > start_date_time)
);
GO

-- ========================================================
-- TABLA: BOOKING
-- Reservas de los clientes
-- ========================================================
CREATE TABLE Turismo.booking
(
    -- <<<< ÚNICO CAMBIO: INT en vez de UNIQUEIDENTIFIER
    id_booking INT IDENTITY(1,1) PRIMARY KEY,
    id_customer INT NOT NULL,
    -- <<<< INT igual que customer.id_customer
    booking_date DATETIME2 DEFAULT SYSDATETIME(),
    total_pay SMALLMONEY DEFAULT 0,
    state BIT DEFAULT 1
);
GO

-- ========================================================
-- TABLA: BOOKING_DETAIL
-- Detalle de las reservas (actividades)
-- ========================================================
CREATE TABLE Turismo.booking_detail
(
    id_detail INT IDENTITY(1,1) PRIMARY KEY,
    id_booking INT NOT NULL,
    id_schedule INT NOT NULL,
    personnel_quantity TINYINT CHECK (personnel_quantity > 0),
    sub_total SMALLMONEY CHECK (sub_total >= 0),
    discount SMALLMONEY DEFAULT 0 CHECK (discount >= 0),
    state_detail CHAR(1) CHECK (state_detail IN ('P','C','A'))
);
GO

-- ========================================================
-- TABLA: BOOKING_EQUIPMENT
-- Relación entre reservas y equipos
-- ========================================================
CREATE TABLE Turismo.booking_equipment
(
    id_booking_equipment INT IDENTITY(1,1) PRIMARY KEY,
    id_detail INT NOT NULL,
    id_equipment INT NOT NULL,
    quantity_assigned TINYINT CHECK (quantity_assigned > 0),
    returned BIT DEFAULT 0,
    return_date DATETIME2 NULL,
    UNIQUE (id_detail, id_equipment)
);
GO

------------------------------------------------------------
-- 6. TABLA FINANZAS (ESQUEMA FINANZAS)
------------------------------------------------------------
CREATE TABLE Finanzas.payment
(
    id_pay INT IDENTITY(1,1) PRIMARY KEY,
    id_booking INT NOT NULL,
    amount Finanzas.MoneyType CHECK (amount > 0),
    pay_date DATETIME2 DEFAULT SYSDATETIME(),
    payment_method Finanzas.PaymentMethodType CHECK (payment_method IN ('Tarjeta','Efectivo','Yape','Transferencia')),
    currency Finanzas.CurrencyType DEFAULT 'PEN',
    state BIT DEFAULT 1
);
GO

------------------------------------------------------------
-- 7. RELACIONES (FOREIGN KEYS)
------------------------------------------------------------
ALTER TABLE Turismo.activity_schedule
    ADD CONSTRAINT FK_schedule_activity FOREIGN KEY (id_activity) REFERENCES Turismo.activity(id_activity),
        CONSTRAINT FK_schedule_guide    FOREIGN KEY (id_guide)    REFERENCES Turismo.guide(id_guide);
GO

ALTER TABLE Turismo.booking
    ADD CONSTRAINT FK_booking_customer FOREIGN KEY (id_customer) REFERENCES Turismo.customer(id_customer);
GO

ALTER TABLE Turismo.booking_detail
    ADD CONSTRAINT FK_detail_booking  FOREIGN KEY (id_booking)  REFERENCES Turismo.booking(id_booking),
        CONSTRAINT FK_detail_schedule FOREIGN KEY (id_schedule) REFERENCES Turismo.activity_schedule(id_schedule);
GO
ALTER TABLE Turismo.booking_equipment
ADD CONSTRAINT FK_beq_detail    FOREIGN KEY (id_detail)    REFERENCES Turismo.booking_detail(id_detail),
CONSTRAINT FK_beq_equipment FOREIGN KEY (id_equipment) REFERENCES Turismo.equipment(id_equipment);
GO
ALTER TABLE Finanzas.payment
ADD CONSTRAINT FK_payment_booking FOREIGN KEY (id_booking) REFERENCES Turismo.booking(id_booking);
GO
-- 8. TABLA DE DEMOSTRACIÓN DE RESTRICCIONES
CREATE TABLE Turismo.hotel
(
    id_hotel INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL UNIQUE,
    rooms INT CHECK (rooms > 0),
    location NVARCHAR(200) DEFAULT 'Centro',
    stars TINYINT CHECK (stars BETWEEN 1 AND 5),
    phone VARCHAR(15),
    state BIT DEFAULT 1
);
GO
INSERT INTO Turismo.activity
(name, description, duration_hours, max_quota, price, location, difficulty, activity_date, state)
VALUES
('Canotaje', N'{"nivel":"intermedio"}', 2, 15, 150.00, 'Lunahuaná', 3, '2023-11-01', 1),
('Caminata ecológica', N'{"nivel":"básico"}', 3, 20, 80.00, 'Oxapampa', 2, '2023-11-03', 1),
('Escalada en roca', N'{"nivel":"avanzado"}', 4, 10, 200.00, 'Huaraz', 5, '2023-11-05', 1),
('Parapente', N'{"nivel":"avanzado"}', 1, 8, 250.00, 'Lima', 4, '2023-11-07', 1),
('Bicicleta de montaña', N'{"nivel":"intermedio"}', 3, 12, 120.00, 'Cusco', 3, '2023-11-09', 1),
('Sandboard', N'{"nivel":"intermedio"}', 2, 15, 110.00, 'Ica', 3, '2023-11-11', 1),
('Visita a bodegas', N'{"nivel":"básico"}', 2, 25, 60.00, 'Lunahuaná', 1, '2023-11-13', 1),
('Cabalgata turística', N'{"nivel":"básico"}', 3, 10, 90.00, 'Arequipa', 2, '2023-11-15', 1),
('Tirolesa', N'{"nivel":"intermedio"}', 2, 10, 140.00, 'Chiclayo', 3, '2023-11-17', 1),
('Trekking ', N'{"nivel":"avanzado"}', 5, 10, 220.00, 'Ancash', 5, '2023-11-19', 1);
GO


INSERT INTO Turismo.customer
    (name, last_name, birth_date, doc_type, doc_number, email, phone_number, state)
VALUES
    (N'Carlos', N'Pérez', '1990-05-10', 'DNI', '12345678', 'carlos.perez@mail.com', '987654321', 1),
    (N'María', N'Lopez', '1985-11-20', 'DNI', '87654321', 'maria.lopez@mail.com', '912345678', 1),
    (N'Luis', N'Ramírez', '1992-01-15', 'DNI', '45678912', 'luis.ramirez@mail.com', '923456789', 1),
    (N'Ana', N'Gonzales', '1995-07-08', 'DNI', '65432198', 'ana.gonzales@mail.com', '934567891', 1),
    (N'Pedro', N'Fernández', '1988-03-25', 'DNI', '78912345', 'pedro.fernandez@mail.com', '945678912', 1),
    (N'Lucía', N'Torres', '1993-09-30', 'DNI', '32198765', 'lucia.torres@mail.com', '956789123', 1),
    (N'Jorge', N'Sánchez', '1991-06-12', 'DNI', '15975348', 'jorge.sanchez@mail.com', '967891234', 1),
    (N'Elena', N'Castro', '1987-12-22', 'DNI', '85236974', 'elena.castro@mail.com', '978912345', 1),
    (N'Sofía', N'Mendoza', '1994-02-18', 'DNI', '95175382', 'sofia.mendoza@mail.com', '989123456', 1),
    (N'Miguel', N'Vargas', '1990-11-05', 'DNI', '75395146', 'miguel.vargas@mail.com', '999123456', 1);
GO
INSERT INTO Turismo.guide
    (name, last_name, license, hire_date, hourly_rate, specialty, certifications, state)
VALUES
    ('Ana', N'Castillo', 'LIC123', '2021-03-01', 50.00, 'Ciclismo', N'{"cursos":["primeros auxilios"]}', 1),
    ('José', N'Ramírez', 'LIC124', '2020-07-15', 45.00, 'Canotaje', N'{"cursos":["rescate acuático"]}', 1),
    ('Camila', N'Paredes', 'LIC125', '2022-01-20', 55.00, 'Trekking', N'{"cursos":["orientación","campismo"]}', 1),
    ('Raúl', N'Gutiérrez', 'LIC126', '2019-10-05', 60.00, 'Escalada', N'{"cursos":["supervivencia","primeros auxilios"]}', 1),
    ('Fiorella', N'Mendoza', 'LIC127', '2023-02-10', 52.00, 'Turismo cultural', N'{"cursos":["historia del Perú"]}', 1),
    ('Mario', N'Delgado', 'LIC128', '2021-08-30', 48.00, 'Cabalgata', N'{"cursos":["manejo de animales","seguridad turística"]}', 1),
    ('Sandra', N'Palacios', 'LIC129', '2020-09-25', 50.00, 'Sandboard', N'{"cursos":["guía de aventura"]}', 1),
    ('Diego', N'Zapata', 'LIC130', '2022-05-12', 47.00, 'Visitas guiadas', N'{"cursos":["historia regional"]}', 1),
    ('Lucero', N'Martínez', 'LIC131', '2021-11-01', 53.00, 'Tirolesa', N'{"cursos":["seguridad aérea"]}', 1),
    ('Fernando', N'Vargas', 'LIC132', '2023-03-22', 58.00, 'Escalada', N'{"cursos":["rescate en altura"]}', 1);
GO
INSERT INTO Turismo.hotel
    (name, rooms, stars, phone)
VALUES
    ('Hotel Valle Encantado', 20, 4, '987654321'),
    ('Hotel Andino Real', 35, 3, '987111000'),
    ('Hotel Sol de Cusco', 40, 5, '986222111'),
    ('Hotel Paraíso Amazónico', 25, 4, '985333222'),
    ('Hostal Montaña Azul', 15, 2, '984444333'),
    ('Hotel Rivera del Mar', 30, 4, '983555444'),
    ('Posada de los Valles', 18, 3, '982666555'),
    ('Hotel Cielo Serrano', 22, 4, '981777666'),
    ('Hostal Camino Inca', 12, 2, '980888777'),
    ('EcoHotel Pachamama', 28, 5, '979999888');
GO
-- 10. INSERCIONES CON FOREIGN KEYS -- (Se quitó el DECLARE UNIQUEIDENTIFIER; ahora todo es INT)
INSERT INTO Turismo.activity_schedule
    (id_activity, id_guide, start_date_time, end_date_time)
VALUES
    (1, 1, '2023-11-01 09:00', '2023-11-01 11:00'),
    (2, 2, '2023-11-03 08:30', '2023-11-03 10:30'),
    (3, 3, '2023-11-05 07:00', '2023-11-05 09:00'),
    (4, 4, '2023-11-07 10:00', '2023-11-07 12:00'),
    (5, 5, '2023-11-09 09:00', '2023-11-09 11:00'),
    (6, 6, '2023-11-11 08:00', '2023-11-11 10:00'),
    (7, 7, '2023-11-13 07:30', '2023-11-13 09:30'),
    (8, 8, '2023-11-15 08:00', '2023-11-15 10:00'),
    (9, 9, '2023-11-17 09:30', '2023-11-17 11:30'),
    (10, 10, '2023-11-19 08:30', '2023-11-19 10:30');
GO
INSERT INTO Turismo.booking
    (id_customer, booking_date, total_pay, state)
VALUES
    (1, '2023-11-02', 200, 1),
    (2, '2023-11-04', 250, 1),
    (3, '2023-11-06', 180, 1),
    (4, '2023-11-08', 300, 1),
    (5, '2023-11-10', 400, 1),
    (6, '2023-11-12', 220, 1),
    (7, '2023-11-14', 270, 1),
    (8, '2023-11-16', 310, 1),
    (9, '2023-11-18', 190, 1),
    (10, '2023-11-20', 260, 1);
GO
INSERT INTO Turismo.booking_detail
    (id_booking, id_schedule, personnel_quantity, sub_total, discount, state_detail)
VALUES
    (1, 1, 2, 300, 0, 'P'),
    (2, 2, 3, 375, 25, 'P'),
    (3, 3, 1, 180, 0, 'P'),
    (4, 4, 4, 480, 80, 'P'),
    (5, 5, 2, 400, 0, 'P'),
    (6, 6, 3, 330, 30, 'P'),
    (7, 7, 2, 270, 0, 'P'),
    (8, 8, 2, 310, 0, 'P'),
    (9, 9, 1, 190, 0, 'P'),
    (10, 10, 2, 260, 0, 'P');
GO
INSERT INTO Finanzas.payment
    (id_booking, amount, payment_method)
VALUES
    (1, 300, 'Efectivo'),
    (2, 350, 'Tarjeta'),
    (3, 180, 'Yape'),
    (4, 400, 'Transferencia'),
    (5, 400, 'Efectivo'),
    (6, 220, 'Yape'),
    (7, 270, 'Tarjeta'),
    (8, 310, 'Efectivo'),
    (9, 190, 'Transferencia'),
    (10, 260, 'Efectivo');
GO
-- 11. ACTUALIZACIÓN DE DATOS
UPDATE Turismo.activity
SET price = price * 1.1
WHERE difficulty >= 3;
GO
UPDATE Turismo.booking
SET total_pay = total_pay + 50
WHERE total_pay < 300;
GO
-- 12. LISTADO DE DATOS
SELECT a.name AS Actividad, g.name AS Guia, a.price, s.start_date_time
FROM Turismo.activity a
    JOIN Turismo.activity_schedule s ON a.id_activity = s.id_activity
    JOIN Turismo.guide g ON s.id_guide = g.id_guide;
SELECT c.name AS Cliente, c.email, b.booking_date, b.total_pay
FROM Turismo.customer c
    JOIN Turismo.booking b ON c.id_customer = b.id_customer;
SELECT b.id_booking, p.amount, p.payment_method, p.currency, p.pay_date
FROM Finanzas.payment p
    JOIN Turismo.booking b ON p.id_booking = b.id_booking;
SELECT *
FROM Turismo.activity;
SELECT *
FROM Turismo.customer;
SELECT *
FROM Turismo.guide;
SELECT *
FROM Turismo.booking;
SELECT *
FROM Finanzas.payment;
GO