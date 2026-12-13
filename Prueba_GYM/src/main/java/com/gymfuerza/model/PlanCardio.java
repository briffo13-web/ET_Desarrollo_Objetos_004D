package com.gymfuerza.model;

import com.gymfuerza.util.ValidadorUtil;

// C1: Subtipo 2 - PlanCardio
public class PlanCardio extends PlanEntrenamiento {
    private String equipo;
    private int minutosSesion;

    public PlanCardio(String codigo, String nombrePlan, int duracionMeses,
                      int sesionesSemana, EstadoPlan estado, Socio socio,
                      String equipo, int minutosSesion) {
        super(codigo, nombrePlan, duracionMeses, sesionesSemana, estado, socio);
        setEquipo(equipo);
        setMinutosSesion(minutosSesion);
    }

    @Override
    protected String getPrefijoEsperado() {
        return "CAR";
    }

    @Override
    public String getTipoNombre() {
        return "Cardio";
    }

    @Override
    public int calcularCostoMensual() {
        int costo = 20000;
        if (minutosSesion > 45) {
            costo = costo + 5000;
        }
        return costo;
    }

    // C3: Evalua exigencia planificada segun sesiones y minutos (no progreso real del socio)
    @Override
    public String evaluarProgreso() {
        if (getSesionesSemana() >= 4 && minutosSesion > 45) {
            return "Exigencia planificada alta";
        }
        return "Exigencia planificada moderada";
    }

    public String getEquipo() {
        return equipo;
    }

    public void setEquipo(String equipo) {
        if (equipo == null) {
            throw new IllegalArgumentException("El equipo de cardio es obligatorio.");
        }
        String normalizado = equipo.trim().replace("í", "i").replace("Í", "I");
        if (normalizado.equalsIgnoreCase("Cinta")) {
            this.equipo = "Cinta";
        } else if (normalizado.equalsIgnoreCase("Bicicleta")) {
            this.equipo = "Bicicleta";
        } else if (normalizado.equalsIgnoreCase("Eliptica")) {
            this.equipo = "Eliptica";
        } else {
            throw new IllegalArgumentException("Equipo inválido. Opciones permitidas: Cinta, Bicicleta, Eliptica.");
        }
    }

    public int getMinutosSesion() {
        return minutosSesion;
    }

    public void setMinutosSesion(int minutosSesion) {
        ValidadorUtil.validarRango(minutosSesion, 15, 90, "Minutos por sesión");
        this.minutosSesion = minutosSesion;
    }
}
