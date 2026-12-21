package com.gallinero.service;

import com.gallinero.model.Produccion;
import com.gallinero.repository.ProduccionDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación en memoria de {@link ProduccionDAO} para pruebas unitarias.
 */
public class ProduccionDAOStub implements ProduccionDAO {

    private final List<Produccion> producciones = new ArrayList<Produccion>();

    @Override
    public void insertarProduccion(Produccion produccion) throws SQLException {
        producciones.add(copiarProduccion(produccion));
    }

    @Override
    public Optional<Produccion> buscarPorFechaYLote(LocalDate fecha, int nroLote) throws SQLException {
        for (int i = 0; i < producciones.size(); i++) {
            Produccion produccion = producciones.get(i);
            if (produccion.getNroLote() == nroLote && produccion.getFechaProduccion().equals(fecha)) {
                return Optional.of(copiarProduccion(produccion));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Produccion> listarTodas() throws SQLException {
        List<Produccion> copia = new ArrayList<Produccion>();
        for (int i = 0; i < producciones.size(); i++) {
            copia.add(copiarProduccion(producciones.get(i)));
        }
        return copia;
    }

    @Override
    public List<Produccion> listarPorRangoFechas(LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        List<Produccion> resultado = new ArrayList<Produccion>();
        for (int i = 0; i < producciones.size(); i++) {
            Produccion produccion = producciones.get(i);
            LocalDate fecha = produccion.getFechaProduccion();
            boolean desdeOk = !fecha.isBefore(fechaDesde);
            boolean hastaOk = !fecha.isAfter(fechaHasta);
            if (desdeOk && hastaOk) {
                resultado.add(copiarProduccion(produccion));
            }
        }
        return resultado;
    }

    @Override
    public List<Produccion> listarPorLote(int nroLote) throws SQLException {
        List<Produccion> resultado = new ArrayList<Produccion>();
        for (int i = 0; i < producciones.size(); i++) {
            Produccion produccion = producciones.get(i);
            if (produccion.getNroLote() == nroLote) {
                resultado.add(copiarProduccion(produccion));
            }
        }
        return resultado;
    }

    @Override
    public List<Produccion> listarPorLoteYRangoFechas(int nroLote, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        List<Produccion> resultado = new ArrayList<Produccion>();
        for (int i = 0; i < producciones.size(); i++) {
            Produccion produccion = producciones.get(i);
            if (produccion.getNroLote() != nroLote) {
                continue;
            }
            LocalDate fecha = produccion.getFechaProduccion();
            boolean desdeOk = !fecha.isBefore(fechaDesde);
            boolean hastaOk = !fecha.isAfter(fechaHasta);
            if (desdeOk && hastaOk) {
                resultado.add(copiarProduccion(produccion));
            }
        }
        return resultado;
    }

    @Override
    public Optional<Produccion> obtenerMayorProduccion(int nroLote) throws SQLException {
        Produccion mayor = null;
        for (int i = 0; i < producciones.size(); i++) {
            Produccion produccion = producciones.get(i);
            if (produccion.getNroLote() != nroLote) {
                continue;
            }
            if (mayor == null || produccion.getCantidadHuevos() > mayor.getCantidadHuevos()) {
                mayor = produccion;
            }
        }
        if (mayor == null) {
            return Optional.empty();
        }
        return Optional.of(copiarProduccion(mayor));
    }

    @Override
    public Optional<Produccion> obtenerMenorProduccion(int nroLote) throws SQLException {
        Produccion menor = null;
        for (int i = 0; i < producciones.size(); i++) {
            Produccion produccion = producciones.get(i);
            if (produccion.getNroLote() != nroLote) {
                continue;
            }
            if (menor == null || produccion.getCantidadHuevos() < menor.getCantidadHuevos()) {
                menor = produccion;
            }
        }
        if (menor == null) {
            return Optional.empty();
        }
        return Optional.of(copiarProduccion(menor));
    }

    @Override
    public void actualizar(Produccion produccion) throws SQLException {
        for (int i = 0; i < producciones.size(); i++) {
            Produccion guardada = producciones.get(i);
            if (guardada.getNroLote() == produccion.getNroLote()
                    && guardada.getFechaProduccion().equals(produccion.getFechaProduccion())) {
                guardada.setCantidadMaples(produccion.getCantidadMaples());
                guardada.setCantidadHuevos(produccion.getCantidadHuevos());
                guardada.setMaplesJumbo(produccion.getMaplesJumbo());
                guardada.setMaplesExtra(produccion.getMaplesExtra());
                guardada.setMaplesGrande(produccion.getMaplesGrande());
                guardada.setMaplesMediano(produccion.getMaplesMediano());
                guardada.setMaplesMedianito(produccion.getMaplesMedianito());
                guardada.setMaplesPrepostura(produccion.getMaplesPrepostura());
                return;
            }
        }
        throw new IllegalArgumentException("No existe una producción registrada para ese lote en la fecha indicada");
    }

    public void agregarProduccion(Produccion produccion) {
        producciones.add(copiarProduccion(produccion));
    }

    private Produccion copiarProduccion(Produccion produccion) {
        if (produccion == null) {
            return null;
        }
        return new Produccion(
                produccion.getFechaProduccion(),
                produccion.getNroLote(),
                produccion.getCantidadMaples(),
                produccion.getCantidadHuevos(),
                produccion.getMaplesJumbo(),
                produccion.getMaplesExtra(),
                produccion.getMaplesGrande(),
                produccion.getMaplesMediano(),
                produccion.getMaplesMedianito(),
                produccion.getMaplesPrepostura()
        );
    }
}
