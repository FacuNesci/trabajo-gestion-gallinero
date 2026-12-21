package com.gallinero.service;

import com.gallinero.model.Vacunacion;
import com.gallinero.repository.VacunacionDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación en memoria de {@link VacunacionDAO} para pruebas unitarias.
 */
public class VacunacionDAOStub implements VacunacionDAO {

    private final List<Vacunacion> vacunaciones = new ArrayList<Vacunacion>();
    private int secuenciaId = 1;
    private LocalDate ultimaFechaLimiteConsultada;

    @Override
    public void insertarVacunacion(Vacunacion vacunacion) throws SQLException {
        Vacunacion copia = copiarVacunacion(vacunacion);
        if (copia.getIdVacunacion() <= 0) {
            copia.setIdVacunacion(secuenciaId);
            secuenciaId = secuenciaId + 1;
            vacunacion.setIdVacunacion(copia.getIdVacunacion());
        }
        vacunaciones.add(copia);
    }

    @Override
    public Optional<Vacunacion> buscarPorId(int idVacunacion) throws SQLException {
        for (int i = 0; i < vacunaciones.size(); i++) {
            Vacunacion vacunacion = vacunaciones.get(i);
            if (vacunacion.getIdVacunacion() == idVacunacion) {
                return Optional.of(copiarVacunacion(vacunacion));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Vacunacion> listarPorLote(int nroLote) throws SQLException {
        List<Vacunacion> resultado = new ArrayList<Vacunacion>();
        for (int i = 0; i < vacunaciones.size(); i++) {
            Vacunacion vacunacion = vacunaciones.get(i);
            if (vacunacion.getNroLote() == nroLote) {
                resultado.add(copiarVacunacion(vacunacion));
            }
        }
        return resultado;
    }

    @Override
    public List<Vacunacion> listarProximasVacunaciones(LocalDate fechaLimite) throws SQLException {
        ultimaFechaLimiteConsultada = fechaLimite;
        List<Vacunacion> resultado = new ArrayList<Vacunacion>();
        for (int i = 0; i < vacunaciones.size(); i++) {
            Vacunacion vacunacion = vacunaciones.get(i);
            LocalDate proximaFecha = vacunacion.getProximaFecha();
            if (proximaFecha != null && !proximaFecha.isAfter(fechaLimite)) {
                resultado.add(copiarVacunacion(vacunacion));
            }
        }
        return resultado;
    }

    @Override
    public void actualizar(Vacunacion vacunacion) throws SQLException {
        for (int i = 0; i < vacunaciones.size(); i++) {
            Vacunacion guardada = vacunaciones.get(i);
            if (guardada.getIdVacunacion() == vacunacion.getIdVacunacion()) {
                guardada.setNroLote(vacunacion.getNroLote());
                guardada.setFechaVacunacion(vacunacion.getFechaVacunacion());
                guardada.setTipoVacuna(vacunacion.getTipoVacuna());
                guardada.setDosisOVia(vacunacion.getDosisOVia());
                guardada.setProximaFecha(vacunacion.getProximaFecha());
                guardada.setObservaciones(vacunacion.getObservaciones());
                return;
            }
        }
        throw new IllegalArgumentException("No existe una vacunación registrada con el ID: " + vacunacion.getIdVacunacion());
    }

    public void agregarVacunacion(Vacunacion vacunacion) {
        Vacunacion copia = copiarVacunacion(vacunacion);
        if (copia.getIdVacunacion() <= 0) {
            copia.setIdVacunacion(secuenciaId);
            secuenciaId = secuenciaId + 1;
        }
        vacunaciones.add(copia);
    }

    public LocalDate getUltimaFechaLimiteConsultada() {
        return ultimaFechaLimiteConsultada;
    }

    private Vacunacion copiarVacunacion(Vacunacion vacunacion) {
        if (vacunacion == null) {
            return null;
        }
        return new Vacunacion(
                vacunacion.getIdVacunacion(),
                vacunacion.getNroLote(),
                vacunacion.getFechaVacunacion(),
                vacunacion.getTipoVacuna(),
                vacunacion.getDosisOVia(),
                vacunacion.getProximaFecha(),
                vacunacion.getObservaciones()
        );
    }

    @Override
    public List<Vacunacion> listarTodas() throws SQLException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'listarTodas'");
    }
}
