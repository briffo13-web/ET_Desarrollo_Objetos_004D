package com.gymfuerza.model;

import com.gymfuerza.util.ValidadorUtil;

// C4: Entidad relacionada Socio
public class Socio {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Socio(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        ValidadorUtil.validarRut(rut);
        this.rut = rut.trim().toUpperCase().replace(".", "");
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    // C4: Longitud definida entre 3 y 100 caracteres
    public void setNombreCompleto(String nombreCompleto) {
        ValidadorUtil.validarLongitudTexto(nombreCompleto, 3, 100, "Nombre completo del socio");
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        ValidadorUtil.validarTelefono(telefono);
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
