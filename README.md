# CrediYa S.A.S. – Sistema de Cobros de Cartera

Programa de consola en Java para manejar los **empleados, clientes, préstamos y pagos** de CrediYa S.A.S., que hasta ahora llevaba todo en hojas de cálculo.
La información se guarda en **MySQL (JDBC)** y además en **archivos `.txt`** dentro de la carpeta `datos/`.

**Autora:** Heimy Daniela Romero Pinto – Campuslands

---

## Qué hace

| Módulo | Opciones |
|---|---|
| **Empleados** | Registrar, listar y buscar por id (id, nombre, documento, rol, correo, salario) |
| **Clientes** | Registrar, listar y ver los préstamos de un cliente |
| **Préstamos** | Crear un préstamo (cliente + empleado que lo aprueba), calcular el total y la cuota mensual, cambiar el estado entre PENDIENTE y PAGADO |
| **Gestión mensual** | Registrar en memoria préstamos con interés mensual, listarlos, buscarlos por estado (ACTIVO, PAGADO o MORA) y guardarlos en MySQL |
| **Pagos** | Registrar abonos (el saldo baja solo y si llega a 0 el préstamo pasa a PAGADO), ver el histórico por préstamo o completo |
| **Reportes** | Préstamos activos, vencidos, con cuotas atrasadas y pagados; clientes morosos; total de cartera; préstamos por empleado; deuda por cliente. Todos hechos con lambdas y Stream API |
| **Archivos** | Consultar desde el menú lo que quedó guardado en cada `.txt` |

### Cómo se calcula

En el flujo anterior se mantiene el cálculo de interés total una sola vez. La opción
**Gestión mensual de préstamos** usa la fórmula del examen:

```
Total a pagar = monto + (monto × interés mensual / 100 × plazo en meses)
```

Ejemplo: 500.000 al 2,5 % mensual durante 6 meses → total 575.000.

El cálculo histórico sigue siendo:

```
Total anterior = monto + (monto × interés / 100)      interés simple, se cobra una vez
Cuota mensual  = total a pagar / número de cuotas
Vencimiento    = fecha de inicio + número de cuotas (en meses)
Vencido        = sigue PENDIENTE y ya pasó la fecha de vencimiento
Atrasado       = lo abonado es menos de lo que debería llevar pagado según los meses que van
Moroso         = cliente con al menos un préstamo atrasado
```

Ejemplo: 1.000.000 al 10 % en 10 cuotas → total 1.100.000, cuota de 110.000.

---

## Requisitos

- Java **JDK 17** o superior
- **MySQL 8**
- **Maven** (NetBeans y VS Code ya lo traen). El conector de MySQL se descarga solo, no hay que copiar ningún `.jar`.

---

## Cómo ejecutarlo

### 1. Crear la base de datos
Abrir `sql/crediya_db.sql` en MySQL Workbench y ejecutarlo completo (el rayo).
Crea la base `crediya_db`, las 4 tablas y datos de ejemplo. También agrega clientes
con id 4 y 5 para probar el nuevo flujo mensual.

> El script borra las tablas si ya existen, así que sirve para volver a empezar desde cero.
> **Atención:** ejecutar el script elimina y vuelve a crear las tablas y sus datos; haz
> copia de seguridad antes si necesitas conservar información existente.

### 2. Poner el usuario y la clave de MySQL
En `src/main/java/com/crediya/conexion/ConexionBD.java`:

```java
private static final String USUARIO = System.getProperty("db.usuario", "root");
private static final String CLAVE = System.getProperty("db.clave", "tu_clave_aqui");   // ← cambiar
```

### 3a. En NetBeans
1. *File → Open Project* y elegir la carpeta `CrediYa` (NetBeans la reconoce como proyecto Maven por el `pom.xml`).
2. Clic en **Run Project** (F6). La primera vez tarda un poco mientras descarga el conector de MySQL.

### 3b. En VS Code
1. *File → Open Folder* → carpeta `CrediYa` (con el *Extension Pack for Java* instalado).
2. Abrir `Main.java` y darle **Run**.

### 3c. Desde la terminal
```bash
mvn compile exec:java
```
Sin cambiar el código también se puede mandar la clave al ejecutar:
```bash
mvn compile exec:java -Ddb.usuario=root -Ddb.clave=MiClave
```

> El programa se debe ejecutar desde la carpeta del proyecto para que los `.txt` queden en `CrediYa/datos/` (NetBeans y VS Code ya lo hacen así).

### Probar Gestión mensual de préstamos

En el menú principal selecciona **8. Gestión mensual de préstamos**:

1. Registra el préstamo con id `1`, cliente `5`, monto `500000`, interés mensual `2.5`,
   plazo `6` y estado `Activo`. El total mostrado debe ser `575000.00`.
2. Usa **Listar préstamos** y busca por los estados `Activo`, `Pagado` y `Mora`.
3. Para validar datos inválidos, intenta registrar otro préstamo con monto `0`, plazo `0`,
   interés negativo o un estado distinto de esos tres; el menú debe mostrar un error.
4. Selecciona **Guardar préstamo en MySQL** e indica el id registrado. El DAO usa un
   `PreparedStatement` y el id definitivo lo asigna MySQL para evitar colisiones con
   préstamos existentes. Requiere que el cliente exista; el script deja el cliente 5
   disponible.

Los préstamos de esta opción se mantienen en memoria durante la sesión hasta que se
guarden expresamente. Los módulos anteriores de empleados, clientes, préstamos, pagos
y reportes siguen disponibles sin cambios en su flujo.

---

## Ejemplos de uso

Salidas reales del programa con los datos de ejemplo del script (recortadas donde se repiten las listas).

**Al arrancar**
```
Conectando con MySQL (crediya_db)...
Conexión lista.
Archivos .txt actualizados en la carpeta datos.

============================================================
  CREDIYA S.A.S. - Préstamos y Cobros de Cartera
============================================================
1. Empleados
2. Clientes
3. Préstamos
4. Pagos
5. Reportes
6. Ver empleados y clientes juntos
7. Consultar archivos .txt
0. Salir
Elige una opción:
```

**Crear un préstamo** (menú 3 → 1)
```
Id del cliente: 4
Id del empleado que aprueba: 3
Monto a prestar: 1000000
Interés total en % (ej: 10): 10
Número de cuotas (meses): 10
Fecha de inicio (AAAA-MM-DD, Enter = hoy):

Préstamo #5 creado:
   Total a pagar con interés: $1.100.000,00
   Cuota mensual: $110.000,00 x 10 meses
   Vence el: 2027-10-11
```

**Registrar un abono** (menú 4 → 1)
```
Id del préstamo: 2
Cliente: María Fernanda Díaz | Saldo pendiente: $700.000,00 | Cuota: $350.000,00
Valor del abono: 700000
Fecha del pago (AAAA-MM-DD, Enter = hoy): 2026-12-01

Pago registrado. Nuevo saldo: $0,00 | Estado: PAGADO
```

**Errores controlados** (el programa avisa y vuelve al menú, no se cierra)
```
ERROR: El pago ($9.000.000,00) supera el saldo pendiente ($1.100.000,00).
ERROR: La fecha del pago no puede ser una fecha futura.
ERROR: El préstamo #3 ya está PAGADO, no recibe más abonos.
ERROR: Ya existe un cliente con el documento 1007654321
ERROR: El campo 'documento' solo puede tener números (sin puntos ni espacios).
ERROR: No se puede volver a PENDIENTE: los pagos ya cubren el total.
```

**Clientes morosos** (menú 5 → 4)
```
[Cliente #1] Carlos Pérez | Doc: 1102345678 | Correo: carlos.perez@gmail.com | Tel: 3001234567
[Cliente #2] María Fernanda Díaz | Doc: 1100987654 | Correo: mafe.diaz@gmail.com | Tel: 3109876543
```

**Total de cartera** (menú 5 → 6) y **deuda por cliente** (menú 5 → 8)
```
Total por cobrar: $5.050.000,00

Carlos Pérez (#1) -> $4.350.000,00
María Fernanda Díaz (#2) -> $700.000,00
```

**Consultar un archivo** (menú 7 → 3)
```
datos/prestamos.txt
id | cliente_id | empleado_id | monto | interes | cuotas | fecha_inicio | estado | saldo_pendiente
------------------------------------------------------------
1 | 1 | 1 | 1000000.0 | 10.0 | 10 | 2026-09-01 | PENDIENTE | 990000.0
2 | 2 | 2 | 2000000.0 | 5.0 | 6 | 2026-05-15 | PENDIENTE | 700000.0
...
```

> Los reportes de vencidos, atrasados y morosos dependen de la fecha del computador. Los datos de ejemplo están pensados para diciembre de 2026.

---

## Archivos `.txt`

Están en `datos/`. Se reescriben cada vez que se registra o cambia algo, y también al arrancar el programa, para que siempre coincidan con MySQL. La primera línea (con `#`) dice qué es cada columna y los campos van separados con `;`.

| Archivo | Columnas |
|---|---|
| `empleados.txt` | `id;nombre;documento;rol;correo;salario` |
| `clientes.txt` | `id;nombre;documento;correo;telefono` |
| `prestamos.txt` | `id;cliente_id;empleado_id;monto;interes;cuotas;fecha_inicio;estado;saldo_pendiente` |
| `pagos.txt` | `id;prestamo_id;fecha_pago;monto` |

---

## Cambios que le hice al script SQL base

1. Columna nueva `prestamos.saldo_pendiente`, para saber lo que se debe sin sumar los pagos cada vez.
2. `documento` es `UNIQUE` en empleados y clientes.
3. `NOT NULL` y `CHECK` para que no entren campos vacíos, montos negativos ni cuotas en 0.
4. `estado` conserva `PENDIENTE` y admite también `ACTIVO`, `PAGADO` y `MORA`.
5. `pagos.monto` quedó en `DECIMAL(12,2)` igual que `prestamos.monto` (con `DECIMAL(10,2)` no cabía un abono grande).
6. `interes_mensual` y `plazo_meses` registran los parámetros del cálculo mensual; `empleado_id` puede ser nulo en este flujo.
7. Datos de ejemplo con un caso de cada tipo: préstamo atrasado, vencido, pagado y al día, además de clientes de prueba 4 y 5.

---

## Dónde está cada tema del curso

| Tema | Dónde |
|---|---|
| Encapsulamiento | Atributos `private` con get/set en todo el paquete `modelo` |
| Herencia | `Empleado` y `Cliente` heredan de la clase abstracta `Persona`; las excepciones heredan de `CrediYaException` |
| Polimorfismo | `getTipo()` y `mostrarInfo()` en cada hijo de `Persona` (opción 6 del menú); `ArchivoUtil.guardar()` recibe cualquier `Exportable` |
| Interfaces | `Exportable`, `GenericDAO<T>` |
| Colecciones | `List`, `Set` (clientes morosos sin repetir), `Map` (reportes agrupados), `Optional` (búsquedas por id) |
| Archivos | `ArchivoUtil` escribe y lee los `.txt` con `BufferedWriter` / `BufferedReader` en UTF-8 |
| JDBC | `ConexionBD` y los DAO con `PreparedStatement`; registrar un pago usa una **transacción** (`commit` / `rollback`) |
| Lambdas y Stream API | `ReporteService`: `filter`, `map`, `sorted`, `groupingBy`, `counting`, `summingDouble`, `mapToDouble().sum()` |
| Excepciones | `CrediYaException`, `DatoInvalidoException`, `EntidadNoEncontradaException`, `PagoInvalidoException` |
| SOLID | Cada clase hace una sola cosa (menú, lógica, SQL, archivos); los servicios reciben sus DAO por el constructor desde `Main` |
| Patrones | **DAO** para el acceso a datos y organización por **capas**: vista → servicio → dao. El flujo mensual reutiliza `PrestamoDAO` |

---

## Estructura

```
CrediYa/
├── pom.xml                        proyecto Maven (Java 17 + conector MySQL)
├── sql/crediya_db.sql             script de la base de datos con datos de ejemplo
├── datos/                         archivos .txt que genera el programa
├── docs/
│   ├── diagrama-clases.png        diagrama UML de clases
│   ├── diagrama-clases.svg        el mismo diagrama en SVG
│   └── UML.md                     explicación del diagrama + versión Mermaid
└── src/main/java/com/crediya/
    ├── Main.java                  arranca el programa y conecta las capas
    ├── modelo/                    Persona, Empleado, Cliente, Prestamo, Pago, EstadoPrestamo, Exportable
    ├── conexion/                  ConexionBD
    ├── dao/                       GenericDAO, EmpleadoDAO, ClienteDAO, PrestamoDAO, PagoDAO
    ├── servicio/                  servicios de cada módulo, ReporteService y Validador
    ├── archivos/                  ArchivoUtil
    ├── excepciones/               excepciones propias
    └── vista/                     MenuPrincipal y ConsolaUtil
```

---

## Diagrama UML

![Diagrama de clases](docs/diagrama-clases.png)

Más detalle en [docs/UML.md](docs/UML.md).
