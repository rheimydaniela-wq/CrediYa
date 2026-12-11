package com.crediya.modelo;

/**
 * Datos que comparten los empleados y los clientes de CrediYa.
 *
 * La dejé abstracta porque en el sistema nunca se registra una "persona" sola:
 * siempre es un empleado o un cliente. Los atributos son privados y desde
 * afuera solo se usan con los get y set.
 */
public abstract class Persona implements Exportable {

    private int id;
    private String nombre;
    private String documento;
    private String correo;

    public Persona(int id, String nombre, String documento, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.documento = documento;
        this.correo = correo;
    }

    /** "Empleado" o "Cliente", según quién sea. */
    public abstract String getTipo();

    /**
     * Cada hijo arma su ficha con sus propios datos: el empleado muestra rol y
     * salario, el cliente su teléfono. En la opción 6 del menú recorro una sola
     * lista de Persona y cada objeto se muestra a su manera.
     */
    public abstract String mostrarInfo();

    @Override
    public String toString() {
        return mostrarInfo();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
}
