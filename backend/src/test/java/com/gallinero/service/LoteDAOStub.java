package com.gallinero.service;

import com.gallinero.model.Lote;
import com.gallinero.repository.LoteDAO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación en memoria de {@link LoteDAO} para pruebas unitarias.
 */
public class LoteDAOStub implements LoteDAO {

    private final Map<Integer, List<Lote>> lotesPorUsuario = new HashMap<Integer, List<Lote>>();

    @Override
    public void insertarLote(int idUsuario, Lote lote) throws SQLException {
        obtenerLotes(idUsuario).add(copiarLote(lote));
    }

    @Override
    public Optional<Lote> buscarPorNumero(int idUsuario, int nroLote) throws SQLException {
        List<Lote> lotes = obtenerLotes(idUsuario);
        for (int i = 0; i < lotes.size(); i++) {
            Lote lote = lotes.get(i);
            if (lote.getNroLote() == nroLote) {
                return Optional.of(copiarLote(lote));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Lote> listarLotes(int idUsuario) throws SQLException {
        List<Lote> lotes = obtenerLotes(idUsuario);
        List<Lote> copia = new ArrayList<Lote>();
        for (int i = 0; i < lotes.size(); i++) {
            copia.add(copiarLote(lotes.get(i)));
        }
        return copia;
    }

    @Override
    public void actualizarCantidades(int idUsuario, int nroLote, int nuevaCantidad) throws SQLException {
        List<Lote> lotes = obtenerLotes(idUsuario);
        for (int i = 0; i < lotes.size(); i++) {
            Lote lote = lotes.get(i);
            if (lote.getNroLote() == nroLote) {
                lote.setCantGallinasActual(nuevaCantidad);
                return;
            }
        }
    }

    @Override
    public void actualizarLote(int idUsuario, Lote lote) throws SQLException {
        List<Lote> lotes = obtenerLotes(idUsuario);
        for (int i = 0; i < lotes.size(); i++) {
            Lote loteGuardado = lotes.get(i);
            if (loteGuardado.getNroLote() == lote.getNroLote()) {
                loteGuardado.setFechaNacimiento(lote.getFechaNacimiento());
                loteGuardado.setCantidadGallinasInicial(lote.getCantidadGallinasInicial());
                loteGuardado.setCantGallinasActual(lote.getCantGallinasActual());
                loteGuardado.setRaza(lote.getRaza());
                return;
            }
        }
        throw new IllegalArgumentException("No existe el lote número " + lote.getNroLote());
    }

    @Override
    public void actualizar(int idUsuario, Lote lote) throws SQLException {
        actualizarLote(idUsuario, lote);
    }

    public void agregarLote(int idUsuario, Lote lote) {
        obtenerLotes(idUsuario).add(copiarLote(lote));
    }

    private List<Lote> obtenerLotes(int idUsuario) {
        List<Lote> lotes = lotesPorUsuario.get(idUsuario);
        if (lotes == null) {
            lotes = new ArrayList<Lote>();
            lotesPorUsuario.put(idUsuario, lotes);
        }
        return lotes;
    }

    private Lote copiarLote(Lote lote) {
        if (lote == null) {
            return null;
        }
        return new Lote(
                lote.getNroLote(),
                lote.getFechaNacimiento(),
                lote.getCantidadGallinasInicial(),
                lote.getCantGallinasActual(),
                lote.getRaza()
        );
    }
}
