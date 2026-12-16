-- =====================================================================
--  CrediYa S.A.S. - Base de datos crediya_db
--
--  Partí del script base que nos dieron y le hice estos cambios:
--   1. prestamos.saldo_pendiente: para saber cuánto debe el cliente sin
--      tener que sumar todos sus pagos cada vez.
--   2. documento UNIQUE en empleados y clientes: no se puede registrar
--      dos veces a la misma persona.
--   3. NOT NULL y CHECK: nada de campos vacíos, montos negativos ni cuotas en 0.
--   4. estado con DEFAULT 'PENDIENTE' y los estados PENDIENTE, ACTIVO, PAGADO o MORA.
--   5. pagos.monto pasó a DECIMAL(12,2), igual que prestamos.monto
--      (con DECIMAL(10,2) no cabía un abono grande).
--   6. Préstamos mensuales: interes_mensual, plazo_meses y estados ACTIVO/MORA.
--   7. Datos de ejemplo para probar los reportes y cliente id 5 para el examen.
--
--  OJO: borra las tablas si ya existen, así que se puede correr varias veces
--  para volver a empezar con los datos de ejemplo.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS crediya_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE crediya_db;

-- en este orden por las llaves foráneas (primero las tablas "hijas")
DROP TABLE IF EXISTS pagos;
DROP TABLE IF EXISTS prestamos;
DROP TABLE IF EXISTS clientes;
DROP TABLE IF EXISTS empleados;

CREATE TABLE empleados (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  nombre     VARCHAR(80)   NOT NULL,
  documento  VARCHAR(30)   NOT NULL UNIQUE,
  rol        VARCHAR(30)   NOT NULL,
  correo     VARCHAR(80)   NOT NULL,
  salario    DECIMAL(10,2) NOT NULL CHECK (salario > 0)
);

CREATE TABLE clientes (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  nombre     VARCHAR(80) NOT NULL,
  documento  VARCHAR(30) NOT NULL UNIQUE,
  correo     VARCHAR(80) NOT NULL,
  telefono   VARCHAR(20) NOT NULL
);

CREATE TABLE prestamos (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  cliente_id       INT           NOT NULL,
  empleado_id      INT           NULL,
  monto            DECIMAL(12,2) NOT NULL CHECK (monto > 0),
  interes          DECIMAL(5,2)  NOT NULL CHECK (interes >= 0),
  cuotas           INT           NOT NULL CHECK (cuotas > 0),
  interes_mensual  DECIMAL(5,2)  NULL CHECK (interes_mensual IS NULL OR interes_mensual >= 0),
  plazo_meses      INT           NULL CHECK (plazo_meses IS NULL OR plazo_meses > 0),
  fecha_inicio     DATE          NOT NULL,
  estado           VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE'
                   CHECK (estado IN ('PENDIENTE', 'ACTIVO', 'PAGADO', 'MORA')),
  saldo_pendiente  DECIMAL(12,2) NOT NULL CHECK (saldo_pendiente >= 0),
  FOREIGN KEY (cliente_id)  REFERENCES clientes(id),
  FOREIGN KEY (empleado_id) REFERENCES empleados(id)
);

CREATE TABLE pagos (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  prestamo_id  INT           NOT NULL,
  fecha_pago   DATE          NOT NULL,
  monto        DECIMAL(12,2) NOT NULL CHECK (monto > 0),
  FOREIGN KEY (prestamo_id) REFERENCES prestamos(id)
);

-- =====================================================================
--  Datos de ejemplo (uno de cada caso para que los reportes muestren algo)
-- =====================================================================
INSERT INTO empleados (nombre, documento, rol, correo, salario) VALUES
  ('Laura Gómez',  '1098765432', 'Asesor',   'laura.gomez@crediya.com',  2800000),
  ('Andrés Rojas', '1095123456', 'Cobrador', 'andres.rojas@crediya.com', 2300000);

INSERT INTO clientes (nombre, documento, correo, telefono) VALUES
  ('Carlos Pérez',        '1102345678', 'carlos.perez@gmail.com',     '3001234567'),
  ('María Fernanda Díaz', '1100987654', 'mafe.diaz@gmail.com',        '3109876543'),
  ('Jorge Martínez',      '1096543210', 'jorge.martinez@hotmail.com', '3204567890'),
  ('Ana Prueba',          '1000000004', 'ana.prueba@crediya.com',     '3000000004'),
  ('Luis Prueba',         '1000000005', 'luis.prueba@crediya.com',    '3000000005');

-- saldo_pendiente = (monto + monto*interes/100) - lo que ya pagó
INSERT INTO prestamos (cliente_id, empleado_id, monto, interes, cuotas, fecha_inicio, estado, saldo_pendiente) VALUES
  (1, 1, 1000000, 10, 10, '2026-09-01', 'PENDIENTE',  990000),  -- solo ha pagado 1 cuota de 3 -> moroso
  (2, 2, 2000000,  5,  6, '2026-05-15', 'PENDIENTE',  700000),  -- se le pasó la fecha final -> vencido
  (3, 1,  500000,  8,  4, '2026-03-10', 'PAGADO',          0),  -- ya pagó todo
  (1, 2, 3000000, 12, 12, '2026-12-01', 'PENDIENTE', 3360000);  -- recién creado, al día

INSERT INTO pagos (prestamo_id, fecha_pago, monto) VALUES
  (1, '2026-10-01', 110000),
  (2, '2026-06-15', 350000),
  (2, '2026-07-15', 350000),
  (2, '2026-08-15', 350000),
  (2, '2026-09-15', 350000),
  (3, '2026-06-10', 540000);

-- para revisar que todo quedó bien
SELECT * FROM prestamos;
