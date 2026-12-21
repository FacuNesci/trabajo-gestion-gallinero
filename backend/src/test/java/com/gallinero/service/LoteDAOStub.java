package com.gallinero.service;

import com.gallinero.model.Lote;
import com.gallinero.repository.LoteDAO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación en memoria de {@link LoteDAO} para pruebas unitarias.
 */
public class LoteDAOStub implements LoteDAO {

    private final List<Lote> lotes = new ArrayList<Lote>();

    @Override
    public void insertarLote(Lote lote) throws SQLException {
        lotes.add(copiarLote(lote));
    }

    @Override
    public Optional<Lote> buscarPorNumero(int nroLote) throws SQLException {
        for (int i = 0; i < lotes.size(); i++) {
            Lote lote = lotes.get(i);
            if (lote.getNroLote() == nroLote) {
                return Optional.of(copiarLote(lote));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Lote> listarLotes() throws SQLException {
        List<Lote> copia = new ArrayList<Lote>();
        for (int i = 0; i < lotes.size(); i++) {
            copia.add(copiarLote(lotes.get(i)));
        }
        return copia;
    }

    @Override
    public void actualizarCantidades(int nroLote, int nuevaCantidad) throws SQLException {
        for (int i = 0; i < lotes.size(); i++) {
            Lote lote = lotes.get(i);
            if (lote.getNroLote() == nroLote) {
                lote.setCantGallinasActual(nuevaCantidad);
                return;
            }
        }
    }

    @Override
    public void actualizarLote(Lote lote) throws SQLException {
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
    public void actualizar(Lote lote) throws SQLException {
        actualizarLote(lote);
    }

    public void agregarLote(Lote lote) {
        lotes.add(copiarLote(lote));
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
