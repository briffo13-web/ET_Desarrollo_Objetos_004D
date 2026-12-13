package com.gymfuerza.service;

import com.gymfuerza.dao.PlanDAO;
import com.gymfuerza.dao.SocioDAO;
import com.gymfuerza.model.EstadoPlan;
import com.gymfuerza.model.PlanCardio;
import com.gymfuerza.model.PlanEntrenamiento;
import com.gymfuerza.model.PlanMusculacion;
import com.gymfuerza.model.Socio;
import java.sql.SQLException;
import java.util.List;

public class GymService {
    private final SocioDAO socioDAO = new SocioDAO();
    private final PlanDAO planDAO = new PlanDAO();

    public List<Socio> obtenerSocios() throws SQLException {
        return socioDAO.listarTodos();
    }

    public List<PlanEntrenamiento> obtenerPlanes() throws SQLException {
        return planDAO.listarTodos();
    }

    public Socio registrarSocio(String rut, String nombre, String telefono) throws SQLException {
        Socio nuevo = new Socio(rut, nombre, telefono);
        Socio existente = socioDAO.buscarPorRut(nuevo.getRut());
        if (existente != null) {
            throw new IllegalArgumentException("Ya existe un socio registrado con el RUT " + nuevo.getRut() + ".");
        }
        socioDAO.insertar(nuevo);
        return nuevo;
    }

    public void registrarPlan(PlanEntrenamiento plan) throws SQLException {
        if (planDAO.existeCodigo(plan.getCodigo())) {
            throw new IllegalArgumentException("El código " + plan.getCodigo() + " ya existe en el sistema.");
        }

        int totalPorSocio = planDAO.contarPlanesPorSocio(plan.getSocio().getRut());
        if (totalPorSocio >= 3) {
            throw new IllegalArgumentException("El socio " + plan.getSocio().getNombreCompleto()
                    + " ya alcanzó el límite máximo de 3 planes registrados.");
        }

        if (plan.getEstado() != EstadoPlan.FINALIZADO) {
            if (plan instanceof PlanMusculacion) {
                int activosMus = planDAO.contarPlanesActivosPorTipo("MUSCULACION");
                if (activosMus >= 10) {
                    throw new IllegalArgumentException("Se alcanzó la capacidad máxima de 10 planes activos de Musculación.");
                }
            } else if (plan instanceof PlanCardio) {
                int activosCar = planDAO.contarPlanesActivosPorTipo("CARDIO");
                if (activosCar >= 8) {
                    throw new IllegalArgumentException("Se alcanzó la capacidad máxima de 8 planes activos de Cardio.");
                }
            }
        }

        planDAO.insertar(plan);
    }

    // R1: Solo avanzar al siguiente estado en orden y prohibir editar planes Finalizados
    public void editarPlan(PlanEntrenamiento planEditado, EstadoPlan estadoAnterior) throws SQLException {
        if (estadoAnterior == EstadoPlan.FINALIZADO) {
            throw new IllegalArgumentException("Regla R1: Un plan en estado Finalizado no se puede editar.");
        }

        if (planEditado.getEstado() != estadoAnterior && !estadoAnterior.puedeAvanzarA(planEditado.getEstado())) {
            EstadoPlan siguiente = estadoAnterior.siguienteEstado();
            String textoSiguiente = (siguiente != null) ? siguiente.getEtiqueta() : "ninguno";
            throw new IllegalArgumentException(
                    "Regla R1: El estado solo puede avanzar al siguiente en orden ("
                    + estadoAnterior.getEtiqueta() + " -> " + textoSiguiente + ")."
            );
        }

        planDAO.actualizar(planEditado);
    }

    // R1: Prohibir eliminar planes en estado Finalizado
    public void eliminarPlan(PlanEntrenamiento plan) throws SQLException {
        if (plan == null) {
            throw new IllegalArgumentException("Debe seleccionar un plan válido.");
        }
        if (plan.getEstado() == EstadoPlan.FINALIZADO) {
            throw new IllegalArgumentException("Regla R1: Un plan en estado Finalizado no se puede eliminar.");
        }
        planDAO.eliminar(plan.getCodigo());
    }
}
