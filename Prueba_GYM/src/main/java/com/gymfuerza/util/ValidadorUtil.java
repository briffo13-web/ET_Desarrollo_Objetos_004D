package com.gymfuerza.util;

public class ValidadorUtil {

    // C4: Valida formato (ej: 16482913-8) y digito verificador chileno
    public static void validarRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del socio es obligatorio.");
        }
        String rutLimpio = rut.trim().toUpperCase().replace(".", "");
        if (!rutLimpio.matches("^[0-9]{7,8}-[0-9K]$")) {
            throw new IllegalArgumentException("Formato de RUT inválido. Use formato sin puntos y con guion (ej: 16482913-8).");
        }

        String[] partes = rutLimpio.split("-");
        int cuerpo = Integer.parseInt(partes[0]);
        char dvIngresado = partes[1].charAt(0);
        char dvCalculado = calcularDv(cuerpo);

        if (dvIngresado != dvCalculado) {
            throw new IllegalArgumentException("El dígito verificador del RUT es incorrecto (esperado: " + dvCalculado + ").");
        }
    }

    private static char calcularDv(int rut) {
        int m = 0;
        int s = 1;
        while (rut != 0) {
            s = (s + (rut % 10) * (9 - (m % 6))) % 11;
            rut = rut / 10;
            m++;
        }
        if (s != 0) {
            return (char) (s + 47);
        } else {
            return 'K';
        }
    }

    public static void validarTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^[0-9]{9}$")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos (ej: 912345678).");
        }
    }

    public static void validarTextoNoVacio(String valor, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' es obligatorio y no puede quedar vacío.");
        }
    }

    // C4: Valida largo minimo y maximo del texto (ej: nombre completo entre 3 y 100 caracteres)
    public static void validarLongitudTexto(String valor, int min, int max, String nombreCampo) {
        validarTextoNoVacio(valor, nombreCampo);
        int largo = valor.trim().length();
        if (largo < min || largo > max) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe tener entre " + min + " y " + max + " caracteres.");
        }
    }

    public static void validarRango(int valor, int min, int max, String nombreCampo) {
        if (valor < min || valor > max) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe estar entre " + min + " y " + max + ".");
        }
    }
}
