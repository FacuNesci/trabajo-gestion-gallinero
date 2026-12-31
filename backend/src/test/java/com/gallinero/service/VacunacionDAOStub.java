package com.gallinero.service;

import com.gallinero.model.Vacunacion;
import com.gallinero.repository.VacunacionDAO;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación en memoria de {@link VacunacionDAO} para pruebas unitarias.
 */
public class VacunacionDAOStub implements VacunacionDAO {

    private final Map<Integer, List<Vacunacion>> vacunacionesPorUsuario = new HashMap<Integer, List<Vacunacion>>();
    private int secuenciaId = 1;
    private LocalDate ultimaFechaLimiteConsultada;

    @Override
    public void insertarVacunacion(int idUsuario, Vacunacion vacunacion) throws SQLException {
        guardarVacunacion(idUsuario, vacunacion);
    }

    @Override
    public Optional<Vacunacion> buscarPorId(int idUsuario, int idVacunacion) throws SQLException {
        List<Vacunacion> vacunaciones = obtenerVacunaciones(idUsuario);
        for (int i = 0; i < vacunaciones.size(); i++) {
            Vacunacion vacunacion = vacunaciones.get(i);
            if (vacunacion.getIdVacunacion() == idVacunacion) {
                return Optional.of(copiarVacunacion(vacunacion));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Vacunacion> listarPorLote(int idUsuario, int nroLote) throws SQLException {
        List<Vacunacion> vacunaciones = obtenerVacunaciones(idUsuario);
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
    public List<Vacunacion> listarProximasVacunaciones(int idUsuario, LocalDate fechaLimite) throws SQLException {
        ultimaFechaLimiteConsultada = fechaLimite;
        List<Vacunacion> vacunaciones = obtenerVacunaciones(idUsuario);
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
    public void actualizar(int idUsuario, Vacunacion vacunacion) throws SQLException {
        List<Vacunacion> vacunaciones = obtenerVacunaciones(idUsuario);
        for (int i = 0; i < vacunaciones.size(); i++) {
            Vacunacion guardada = vacunaciones.get(i);
            if (guardada.getIdVacunacion() == vacunacion.getIdVacunacion()) {
                guardada.setNroLote(vacunacion.getNroLote());
                guardada.setFechaVacunacion(vacunacion.getFechaVacunacion());
                guardada.setTipoVacuna(vacunacion.getTipoVacuna());
                guardada.setDosisOVia(vacunacion.getDosisOVia());
                guardada.setProximaFecha(vacunacion.getProximaFecha());
                guardada.setObservaciones(vacunacion.getObservaciones());
                guardada.setMonto(vacunacion.getMonto());
                return;
            }
        }
        throw new IllegalArgumentException("No existe una vacunación registrada con el ID: " + vacunacion.getIdVacunacion());
    }

    public void agregarVacunacion(int idUsuario, Vacunacion vacunacion) {
        guardarVacunacion(idUsuario, vacunacion);
    }

    public LocalDate getUltimaFechaLimiteConsultada() {
        return ultimaFechaLimiteConsultada;
    }

    private void guardarVacunacion(int idUsuario, Vacunacion vacunacion) {
        Vacunacion copia = copiarVacunacion(vacunacion);
        if (copia.getIdVacunacion() <= 0) {
            copia.setIdVacunacion(secuenciaId);
            secuenciaId = secuenciaId + 1;
            vacunacion.setIdVacunacion(copia.getIdVacunacion());
        }
        obtenerVacunaciones(idUsuario).add(copia);
    }

    private List<Vacunacion> obtenerVacunaciones(int idUsuario) {
        List<Vacunacion> vacunaciones = vacunacionesPorUsuario.get(idUsuario);
        if (vacunaciones == null) {
            vacunaciones = new ArrayList<Vacunacion>();
            vacunacionesPorUsuario.put(idUsuario, vacunaciones);
        }
        return vacunaciones;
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
                vacunacion.getObservaciones(),
                vacunacion.getMonto()
        );
    }

    @Override
    public List<Vacunacion> listarTodas(int idUsuario) throws SQLException {
        List<Vacunacion> vacunaciones = obtenerVacunaciones(idUsuario);
        List<Vacunacion> resultado = new ArrayList<Vacunacion>();
        for (int i = 0; i < vacunaciones.size(); i++) {
            resultado.add(copiarVacunacion(vacunaciones.get(i)));
        }
        return resultado;
    }

    @Override
    public List<Vacunacion> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        List<Vacunacion> vacunaciones = obtenerVacunaciones(idUsuario);
        List<Vacunacion> resultado = new ArrayList<Vacunacion>();
        for (int i = 0; i < vacunaciones.size(); i++) {
            Vacunacion vacunacion = vacunaciones.get(i);
            LocalDate fecha = vacunacion.getFechaVacunacion();
            if (fecha != null && !fecha.isBefore(fechaDesde) && !fecha.isAfter(fechaHasta)) {
                resultado.add(copiarVacunacion(vacunacion));
            }
        }
        return resultado;
    }
}
