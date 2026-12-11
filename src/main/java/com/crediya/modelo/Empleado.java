package com.crediya.modelo;

/**
 * Empleado de CrediYa: los asesores que aprueban los préstamos, los cobradores, etc.
 * De Persona hereda id, nombre, documento y correo; aquí solo agrego rol y salario.
 */
public class Empleado extends Persona {

    private String rol;
    private double salario;

    public Empleado(int id, String nombre, String documento, String correo,
                    String rol, double salario) {
        super(id, nombre, documento, correo);
        this.rol = rol;
        this.salario = salario;
    }

    @Override
    public String getTipo() {
        return "Empleado";
    }

    @Override
    public String mostrarInfo() {
        return String.format("[%s #%d] %s | Doc: %s | Rol: %s | Correo: %s | Salario: $%,.2f",
                getTipo(), getId(), getNombre(), getDocumento(), rol, getCorreo(), salario);
    }

    @Override
    public String toLineaArchivo() {
        // mismo orden de columnas que la tabla empleados
        return getId() + ";" + getNombre() + ";" + getDocumento() + ";" + rol + ";"
                + getCorreo() + ";" + salario;
    }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public double getSalario() { return salario; }
    public void setSalario(double salario) { this.salario = salario; }
}
