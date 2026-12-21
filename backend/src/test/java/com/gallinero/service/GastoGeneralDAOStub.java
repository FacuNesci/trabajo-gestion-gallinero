package com.gallinero.service;

import com.gallinero.model.GastoGeneral;
import com.gallinero.repository.GastoGeneralDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación en memoria de {@link GastoGeneralDAO} para pruebas unitarias.
 */
public class GastoGeneralDAOStub implements GastoGeneralDAO {

    private final List<GastoGeneral> gastos = new ArrayList<GastoGeneral>();
    private int secuenciaId = 1;

    @Override
    public void insertarGasto(GastoGeneral gasto) throws SQLException {
        GastoGeneral copia = copiarGasto(gasto);
        if (copia.getIdGasto() <= 0) {
            copia.setIdGasto(secuenciaId);
            secuenciaId = secuenciaId + 1;
            gasto.setIdGasto(copia.getIdGasto());
        }
        gastos.add(copia);
    }

    @Override
    public Optional<GastoGeneral> buscarPorId(int idGasto) throws SQLException {
        for (int i = 0; i < gastos.size(); i++) {
            GastoGeneral gasto = gastos.get(i);
            if (gasto.getIdGasto() == idGasto) {
                return Optional.of(copiarGasto(gasto));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<GastoGeneral> listarTodos() throws SQLException {
        List<GastoGeneral> resultado = new ArrayList<GastoGeneral>();
        for (int i = 0; i < gastos.size(); i++) {
            resultado.add(copiarGasto(gastos.get(i)));
        }
        return resultado;
    }

    @Override
    public List<GastoGeneral> listarPorRangoFechas(LocalDate desde, LocalDate hasta) throws SQLException {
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
    public void actualizar(GastoGeneral gasto) throws SQLException {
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

    public void agregarGasto(GastoGeneral gasto) {
        GastoGeneral copia = copiarGasto(gasto);
        if (copia.getIdGasto() <= 0) {
            copia.setIdGasto(secuenciaId);
            secuenciaId = secuenciaId + 1;
        }
        gastos.add(copia);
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
