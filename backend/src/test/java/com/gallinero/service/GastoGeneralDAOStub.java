package com.gallinero.service;

import com.gallinero.model.GastoGeneral;
import com.gallinero.repository.GastoGeneralDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación en memoria de {@link GastoGeneralDAO} para pruebas unitarias.
 */
public class GastoGeneralDAOStub implements GastoGeneralDAO {

    private final Map<Integer, List<GastoGeneral>> gastosPorUsuario = new HashMap<Integer, List<GastoGeneral>>();
    private int secuenciaId = 1;

    @Override
    public void insertarGasto(int idUsuario, GastoGeneral gasto) throws SQLException {
        guardarGasto(idUsuario, gasto);
    }

    @Override
    public Optional<GastoGeneral> buscarPorId(int idUsuario, int idGasto) throws SQLException {
        List<GastoGeneral> gastos = obtenerGastos(idUsuario);
        for (int i = 0; i < gastos.size(); i++) {
            GastoGeneral gasto = gastos.get(i);
            if (gasto.getIdGasto() == idGasto) {
                return Optional.of(copiarGasto(gasto));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<GastoGeneral> listarTodos(int idUsuario) throws SQLException {
        List<GastoGeneral> gastos = obtenerGastos(idUsuario);
        List<GastoGeneral> resultado = new ArrayList<GastoGeneral>();
        for (int i = 0; i < gastos.size(); i++) {
            resultado.add(copiarGasto(gastos.get(i)));
        }
        return resultado;
    }

    @Override
    public List<GastoGeneral> listarPorRangoFechas(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        List<GastoGeneral> gastos = obtenerGastos(idUsuario);
        List<GastoGeneral> resultado = new ArrayList<GastoGeneral>();
        for (int i = 0; i < gastos.size(); i++) {
            GastoGeneral gasto = gastos.get(i);
            LocalDate fecha = gasto.getFechaGasto();
            boolean desdeOk = !fecha.isBefore(desde);
            boolean hastaOk = !fecha.isAfter(hasta);
            if (desdeOk && hastaOk) {
                resultado.add(copiarGasto(gasto));
            }
        }
        return resultado;
    }

    @Override
    public void actualizar(int idUsuario, GastoGeneral gasto) throws SQLException {
        List<GastoGeneral> gastos = obtenerGastos(idUsuario);
        for (int i = 0; i < gastos.size(); i++) {
            GastoGeneral guardado = gastos.get(i);
            if (guardado.getIdGasto() == gasto.getIdGasto()) {
                guardado.setFechaGasto(gasto.getFechaGasto());
                guardado.setDescripcion(gasto.getDescripcion());
                guardado.setMonto(gasto.getMonto());
                return;
            }
        }
        throw new IllegalArgumentException("No existe un gasto registrado con el ID: " + gasto.getIdGasto());
    }

    public void agregarGasto(int idUsuario, GastoGeneral gasto) {
        guardarGasto(idUsuario, gasto);
    }

    private void guardarGasto(int idUsuario, GastoGeneral gasto) {
        GastoGeneral copia = copiarGasto(gasto);
        if (copia.getIdGasto() <= 0) {
            copia.setIdGasto(secuenciaId);
            secuenciaId = secuenciaId + 1;
            gasto.setIdGasto(copia.getIdGasto());
        }
        obtenerGastos(idUsuario).add(copia);
    }

    private List<GastoGeneral> obtenerGastos(int idUsuario) {
        List<GastoGeneral> gastos = gastosPorUsuario.get(idUsuario);
        if (gastos == null) {
            gastos = new ArrayList<GastoGeneral>();
            gastosPorUsuario.put(idUsuario, gastos);
        }
        return gastos;
    }

    private GastoGeneral copiarGasto(GastoGeneral gasto) {
        if (gasto == null) {
            return null;
        }
        return new GastoGeneral(
                gasto.getIdGasto(),
                gasto.getFechaGasto(),
                gasto.getDescripcion(),
                gasto.getMonto()
        );
    }
}
