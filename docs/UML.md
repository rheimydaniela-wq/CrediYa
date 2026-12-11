# Diagrama UML de clases – CrediYa

![Diagrama de clases de CrediYa](diagrama-clases.png)

La imagen también está en [`diagrama-clases.svg`](diagrama-clases.svg) (se puede ampliar sin que se pixele).

## Qué muestra

- **modelo**: `Empleado` y `Cliente` heredan de la clase abstracta `Persona`. `Persona`, `Prestamo` y `Pago` implementan `Exportable`, que es lo que permite guardarlos en los `.txt` con el mismo método.
- Un cliente puede tener muchos préstamos, un empleado aprueba muchos préstamos y un préstamo recibe muchos pagos (1 a 0..*).
- **vista → servicio → dao**: el menú solo habla con los servicios, los servicios con los DAO y solo los DAO escriben SQL usando `ConexionBD`.
- Los cuatro DAO implementan `GenericDAO<T>`.
- Las excepciones propias heredan de `CrediYaException`, que a su vez hereda de `Exception`.

## Versión en Mermaid

GitHub dibuja este bloque automáticamente. También se puede pegar en https://mermaid.live

```mermaid
classDiagram
    direction TB

    class Exportable {
        <<interface>>
        +toLineaArchivo() String
    }
    class Persona {
        <<abstract>>
        -int id
        -String nombre
        -String documento
        -String correo
        +getTipo()* String
        +mostrarInfo()* String
    }
    class Empleado {
        -String rol
        -double salario
        +getTipo() String
        +mostrarInfo() String
        +toLineaArchivo() String
    }
    class Cliente {
        -String telefono
        +getTipo() String
        +mostrarInfo() String
        +toLineaArchivo() String
    }
    class EstadoPrestamo {
        <<enumeration>>
        PENDIENTE
        PAGADO
    }
    class Prestamo {
        -int id
        -int clienteId
        -int empleadoId
        -double monto
        -double interes
        -int cuotas
        -LocalDate fechaInicio
        -EstadoPrestamo estado
        -double saldoPendiente
        +getMontoTotal() double
        +getValorCuota() double
        +getTotalPagado() double
        +getFechaVencimiento() LocalDate
        +estaVencido() boolean
        +estaAtrasado() boolean
    }
    class Pago {
        -int id
        -int prestamoId
        -LocalDate fechaPago
        -double monto
    }

    class GenericDAO~T~ {
        <<interface>>
        +insertar(T)
        +listar() List~T~
        +buscarPorId(int) Optional~T~
    }
    class EmpleadoDAO
    class ClienteDAO
    class PrestamoDAO
    class PagoDAO {
        +registrarPagoYActualizarPrestamo(...)
    }
    class ConexionBD {
        +getConexion()$ Connection
    }
    class ArchivoUtil {
        +guardar(archivo, columnas, datos)$
        +leer(archivo)$ List~String~
    }

    class EmpleadoService
    class ClienteService
    class PrestamoService {
        +crear(...) Prestamo
        +cambiarEstado(...) Prestamo
    }
    class PagoService {
        +registrarPago(...) Prestamo
    }
    class ReporteService {
        +prestamosActivos() List~Prestamo~
        +prestamosVencidos() List~Prestamo~
        +prestamosAtrasados() List~Prestamo~
        +clientesMorosos() List~Cliente~
        +totalCarteraPendiente() double
    }
    class MenuPrincipal {
        +iniciar()
    }

    Exportable <|.. Persona
    Exportable <|.. Prestamo
    Exportable <|.. Pago
    Persona <|-- Empleado
    Persona <|-- Cliente
    Prestamo --> EstadoPrestamo
    Cliente "1" -- "0..*" Prestamo : pide
    Empleado "1" -- "0..*" Prestamo : aprueba
    Prestamo "1" -- "0..*" Pago : recibe

    GenericDAO <|.. EmpleadoDAO
    GenericDAO <|.. ClienteDAO
    GenericDAO <|.. PrestamoDAO
    GenericDAO <|.. PagoDAO
    EmpleadoDAO ..> ConexionBD
    ClienteDAO ..> ConexionBD
    PrestamoDAO ..> ConexionBD
    PagoDAO ..> ConexionBD

    EmpleadoService --> EmpleadoDAO
    ClienteService --> ClienteDAO
    PrestamoService --> PrestamoDAO
    PrestamoService --> ClienteService
    PrestamoService --> EmpleadoService
    PagoService --> PagoDAO
    PagoService --> PrestamoService
    ReporteService --> PrestamoService
    ReporteService --> ClienteService
    MenuPrincipal --> ReporteService
    MenuPrincipal --> PagoService
    MenuPrincipal --> PrestamoService
    PagoService ..> ArchivoUtil
```
