package com.gymfuerza.model;

import com.gymfuerza.util.ValidadorUtil;

// C1: Subtipo 1 - PlanMusculacion
public class PlanMusculacion extends PlanEntrenamiento {
    private String nivel;
    private int ejerciciosSesion;

    public PlanMusculacion(String codigo, String nombrePlan, int duracionMeses,
                           int sesionesSemana, EstadoPlan estado, Socio socio,
                           String nivel, int ejerciciosSesion) {
        super(codigo, nombrePlan, duracionMeses, sesionesSemana, estado, socio);
        setNivel(nivel);
        setEjerciciosSesion(ejerciciosSesion);
    }

    @Override
    protected String getPrefijoEsperado() {
        return "MUS";
    }

    @Override
    public String getTipoNombre() {
        return "Musculación";
    }

    @Override
    public int calcularCostoMensual() {
        int costo = 25000;
        if ("Intermedio".equalsIgnoreCase(nivel)) {
            costo = costo + 5000;
        } else if ("Avanzado".equalsIgnoreCase(nivel)) {
            costo = costo + 10000;
        }
        return costo;
    }

    // C3: Evalua exigencia planificada segun sesiones y ejercicios (no progreso real del socio)
    @Override
    public String evaluarProgreso() {
        if (getSesionesSemana() >= 4 && ejerciciosSesion >= 8) {
            return "Exigencia planificada alta";
        }
        return "Exigencia planificada moderada";
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        if (nivel == null) {
            throw new IllegalArgumentException("El nivel es obligatorio.");
        }
        String texto = nivel.trim();
        if (texto.equalsIgnoreCase("Principiante")) {
            this.nivel = "Principiante";
        } else if (texto.equalsIgnoreCase("Intermedio")) {
            this.nivel = "Intermedio";
        } else if (texto.equalsIgnoreCase("Avanzado")) {
            this.nivel = "Avanzado";
        } else {
            throw new IllegalArgumentException("Nivel inválido. Opciones permitidas: Principiante, Intermedio, Avanzado.");
        }
    }

    public int getEjerciciosSesion() {
        return ejerciciosSesion;
    }

    public void setEjerciciosSesion(int ejerciciosSesion) {
        ValidadorUtil.validarRango(ejerciciosSesion, 4, 15, "Ejercicios por sesión");
        this.ejerciciosSesion = ejerciciosSesion;
    }
}
