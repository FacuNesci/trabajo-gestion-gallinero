package com.gallinero.service;

import com.gallinero.model.BajaGallina;
import com.gallinero.repository.BajaGallinaDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación en memoria de {@link BajaGallinaDAO} para pruebas unitarias.
 */
public class BajaGallinaDAOStub implements BajaGallinaDAO {

    private final Map<Integer, List<BajaGallina>> bajasPorUsuario = new HashMap<Integer, List<BajaGallina>>();
    private int secuenciaId = 1;

    @Override
    public void insertarBaja(int idUsuario, BajaGallina baja) throws SQLException {
        guardarBaja(idUsuario, baja);
    }

    @Override
    public Optional<BajaGallina> buscarPorId(int idUsuario, int idBaja) throws SQLException {
        List<BajaGallina> bajas = obtenerBajas(idUsuario);
        for (int i = 0; i < bajas.size(); i++) {
            BajaGallina baja = bajas.get(i);
            if (baja.getIdBaja() == idBaja) {
                return Optional.of(copiarBaja(baja));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<BajaGallina> listarPorLote(int idUsuario, int nroLote) throws SQLException {
        List<BajaGallina> bajas = obtenerBajas(idUsuario);
        List<BajaGallina> resultado = new ArrayList<BajaGallina>();
        for (int i = 0; i < bajas.size(); i++) {
            BajaGallina baja = bajas.get(i);
            if (baja.getNroLote() == nroLote) {
                resultado.add(copiarBaja(baja));
            }
        }
        return resultado;
    }

    @Override
    public List<BajaGallina> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        List<BajaGallina> bajas = obtenerBajas(idUsuario);
        List<BajaGallina> resultado = new ArrayList<BajaGallina>();
        for (int i = 0; i < bajas.size(); i++) {
            BajaGallina baja = bajas.get(i);
            LocalDate fecha = baja.getFechaBaja();
            boolean desdeOk = !fecha.isBefore(fechaDesde);
            boolean hastaOk = !fecha.isAfter(fechaHasta);
            if (desdeOk && hastaOk) {
                resultado.add(copiarBaja(baja));
            }
        }
        return resultado;
    }

    @Override
    public void actualizar(int idUsuario, BajaGallina baja) throws SQLException {
        List<BajaGallina> bajas = obtenerBajas(idUsuario);
        for (int i = 0; i < bajas.size(); i++) {
            BajaGallina guardada = bajas.get(i);
            if (guardada.getIdBaja() == baja.getIdBaja()) {
                guardada.setNroLote(baja.getNroLote());
                guardada.setFechaBaja(baja.getFechaBaja());
                guardada.setCantidadBajas(baja.getCantidadBajas());
                guardada.setMotivo(baja.getMotivo());
                return;
            }
        }
        throw new IllegalArgumentException("No existe una baja registrada con el ID: " + baja.getIdBaja());
    }

    public void agregarBaja(int idUsuario, BajaGallina baja) {
        guardarBaja(idUsuario, baja);
    }

    private void guardarBaja(int idUsuario, BajaGallina baja) {
        BajaGallina copia = copiarBaja(baja);
        if (copia.getIdBaja() <= 0) {
            copia.setIdBaja(secuenciaId);
            secuenciaId = secuenciaId + 1;
            baja.setIdBaja(copia.getIdBaja());
        }
        obtenerBajas(idUsuario).add(copia);
    }

    private List<BajaGallina> obtenerBajas(int idUsuario) {
        List<BajaGallina> bajas = bajasPorUsuario.get(idUsuario);
        if (bajas == null) {
            bajas = new ArrayList<BajaGallina>();
            bajasPorUsuario.put(idUsuario, bajas);
        }
        return bajas;
    }

    private BajaGallina copiarBaja(BajaGallina baja) {
        if (baja == null) {
            return null;
        }
        return new BajaGallina(
                baja.getIdBaja(),
                baja.getNroLote(),
                baja.getFechaBaja(),
                baja.getCantidadBajas(),
                baja.getMotivo()
        );
    }

    @Override
    public List<BajaGallina> listarTodas(int idUsuario) throws SQLException {
        throw new UnsupportedOperationException("Unimplemented method 'listarTodas'");
    }
}
