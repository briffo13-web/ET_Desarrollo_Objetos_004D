package com.gymfuerza.model;

import com.gymfuerza.util.ValidadorUtil;

// C1: Clase abstracta base PlanEntrenamiento
public abstract class PlanEntrenamiento implements Evaluable {
    private final String codigo;
    private String nombrePlan;
    private int duracionMeses;
    private int sesionesSemana;
    private EstadoPlan estado;
    private Socio socio;

    public PlanEntrenamiento(String codigo, String nombrePlan, int duracionMeses,
                             int sesionesSemana, EstadoPlan estado, Socio socio) {
        validarCodigo(codigo);
        this.codigo = codigo.trim().toUpperCase();
        setNombrePlan(nombrePlan);
        setDuracionMeses(duracionMeses);
        setSesionesSemana(sesionesSemana);
        if (estado != null) {
            setEstado(estado);
        } else {
            setEstado(EstadoPlan.INSCRITO);
        }
        setSocio(socio);
    }

    protected abstract String getPrefijoEsperado();
    public abstract String getTipoNombre();
    public abstract int calcularCostoMensual();

    private void validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del plan es obligatorio.");
        }
        String cod = codigo.trim().toUpperCase();
        String regex = "^" + getPrefijoEsperado() + "-[0-9]{3}$";
        if (!cod.matches(regex)) {
            throw new IllegalArgumentException("Código inválido para " + getTipoNombre()
                    + ". Debe tener formato " + getPrefijoEsperado() + "-000 (ej: " + getPrefijoEsperado() + "-001).");
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombrePlan() {
        return nombrePlan;
    }

    public void setNombrePlan(String nombrePlan) {
        ValidadorUtil.validarTextoNoVacio(nombrePlan, "Nombre del plan");
        this.nombrePlan = nombrePlan.trim();
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        ValidadorUtil.validarRango(duracionMeses, 1, 12, "Duración en meses");
        this.duracionMeses = duracionMeses;
    }

    public int getSesionesSemana() {
        return sesionesSemana;
    }

    public void setSesionesSemana(int sesionesSemana) {
        ValidadorUtil.validarRango(sesionesSemana, 1, 7, "Sesiones por semana");
        this.sesionesSemana = sesionesSemana;
    }

    public EstadoPlan getEstado() {
        return estado;
    }

    public void setEstado(EstadoPlan estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del plan es obligatorio.");
        }
        this.estado = estado;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        if (socio == null) {
            throw new IllegalArgumentException("Todo plan debe estar asociado a un socio válido.");
        }
        this.socio = socio;
    }
}
