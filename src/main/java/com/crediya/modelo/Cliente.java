package com.crediya.modelo;

/**
 * Cliente que solicita préstamos. Aparte de lo que hereda de Persona solo le
 * pedimos el teléfono, que es el dato que más usa cobranza.
 */
public class Cliente extends Persona {

    private String telefono;

    public Cliente(int id, String nombre, String documento, String correo, String telefono) {
        super(id, nombre, documento, correo);
        this.telefono = telefono;
    }

    @Override
    public String getTipo() {
        return "Cliente";
    }

    @Override
    public String mostrarInfo() {
        return String.format("[%s #%d] %s | Doc: %s | Correo: %s | Tel: %s",
                getTipo(), getId(), getNombre(), getDocumento(), getCorreo(), telefono);
    }

    @Override
    public String toLineaArchivo() {
        return getId() + ";" + getNombre() + ";" + getDocumento() + ";"
                + getCorreo() + ";" + telefono;
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}
