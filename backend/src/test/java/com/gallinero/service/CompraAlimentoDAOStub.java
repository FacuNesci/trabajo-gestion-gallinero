package com.gallinero.service;

import com.gallinero.model.CompraAlimento;
import com.gallinero.repository.CompraAlimentoDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación en memoria de {@link CompraAlimentoDAO} para pruebas unitarias.
 */
public class CompraAlimentoDAOStub implements CompraAlimentoDAO {

    private final Map<Integer, List<CompraAlimento>> comprasPorUsuario = new HashMap<Integer, List<CompraAlimento>>();
    private int secuenciaId = 1;

    @Override
    public void insertarCompra(int idUsuario, CompraAlimento compra) throws SQLException {
        guardarCompra(idUsuario, compra);
    }

    @Override
    public Optional<CompraAlimento> buscarPorId(int idUsuario, int idCompra) throws SQLException {
        List<CompraAlimento> compras = obtenerCompras(idUsuario);
        for (int i = 0; i < compras.size(); i++) {
            CompraAlimento compra = compras.get(i);
            if (compra.getIdCompra() == idCompra) {
                return Optional.of(copiarCompra(compra));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<CompraAlimento> listarTodas(int idUsuario) throws SQLException {
        List<CompraAlimento> compras = obtenerCompras(idUsuario);
        List<CompraAlimento> resultado = new ArrayList<CompraAlimento>();
        for (int i = 0; i < compras.size(); i++) {
            resultado.add(copiarCompra(compras.get(i)));
        }
        return resultado;
    }

    @Override
    public List<CompraAlimento> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        List<CompraAlimento> compras = obtenerCompras(idUsuario);
        List<CompraAlimento> resultado = new ArrayList<CompraAlimento>();
        for (int i = 0; i < compras.size(); i++) {
            CompraAlimento compra = compras.get(i);
            LocalDate fecha = compra.getFechaCompra();
            boolean desdeOk = !fecha.isBefore(fechaDesde);
            boolean hastaOk = !fecha.isAfter(fechaHasta);
            if (desdeOk && hastaOk) {
                resultado.add(copiarCompra(compra));
            }
        }
        return resultado;
    }

    @Override
    public void actualizar(int idUsuario, CompraAlimento compra) throws SQLException {
        List<CompraAlimento> compras = obtenerCompras(idUsuario);
        for (int i = 0; i < compras.size(); i++) {
            CompraAlimento guardada = compras.get(i);
            if (guardada.getIdCompra() == compra.getIdCompra()) {
                guardada.setFechaCompra(compra.getFechaCompra());
                guardada.setTipoAlimento(compra.getTipoAlimento());
                guardada.setCantidadBolsas(compra.getCantidadBolsas());
                guardada.setPrecioPorBolsa(compra.getPrecioPorBolsa());
                guardada.setProveedor(compra.getProveedor());
                return;
            }
        }
        throw new IllegalArgumentException("No existe una compra registrada con el ID: " + compra.getIdCompra());
    }

    public void agregarCompra(int idUsuario, CompraAlimento compra) {
        guardarCompra(idUsuario, compra);
    }

    private void guardarCompra(int idUsuario, CompraAlimento compra) {
        CompraAlimento copia = copiarCompra(compra);
        if (copia.getIdCompra() <= 0) {
            copia.setIdCompra(secuenciaId);
            secuenciaId = secuenciaId + 1;
            compra.setIdCompra(copia.getIdCompra());
        }
        obtenerCompras(idUsuario).add(copia);
    }

    private List<CompraAlimento> obtenerCompras(int idUsuario) {
        List<CompraAlimento> compras = comprasPorUsuario.get(idUsuario);
        if (compras == null) {
            compras = new ArrayList<CompraAlimento>();
            comprasPorUsuario.put(idUsuario, compras);
        }
        return compras;
    }

    private CompraAlimento copiarCompra(CompraAlimento compra) {
        if (compra == null) {
            return null;
        }
        return new CompraAlimento(
                compra.getIdCompra(),
                compra.getFechaCompra(),
                compra.getTipoAlimento(),
                compra.getCantidadBolsas(),
                compra.getPrecioPorBolsa(),
                compra.getProveedor()
        );
    }
}
