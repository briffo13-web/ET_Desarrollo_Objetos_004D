package com.gymfuerza.model;

// C6 y R1: Lista cerrada de estados en orden secuencial
public enum EstadoPlan {
    INSCRITO("Inscrito"),
    EN_CURSO("En curso"),
    FINALIZADO("Finalizado");

    private final String etiqueta;

    EstadoPlan(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    // R1: Devuelve el unico estado siguiente permitido
    public EstadoPlan siguienteEstado() {
        if (this == INSCRITO) {
            return EN_CURSO;
        } else if (this == EN_CURSO) {
            return FINALIZADO;
        } else {
            return null;
        }
    }

    // R1: Verifica si el estado nuevo es exactamente el siguiente en orden
    public boolean puedeAvanzarA(EstadoPlan nuevoEstado) {
        if (nuevoEstado == null) {
            return false;
        }
        return this.siguienteEstado() == nuevoEstado;
    }

    public static EstadoPlan fromEtiqueta(String texto) {
        EstadoPlan[] estados = values();
        for (int i = 0; i < estados.length; i++) {
            EstadoPlan e = estados[i];
            if (e.etiqueta.equalsIgnoreCase(texto) || e.name().equalsIgnoreCase(texto)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado inválido: " + texto + ". Valores permitidos: Inscrito, En curso, Finalizado.");
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
