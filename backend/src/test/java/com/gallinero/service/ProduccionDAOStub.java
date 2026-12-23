package com.gallinero.service;

import com.gallinero.model.Produccion;
import com.gallinero.repository.ProduccionDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementación en memoria de {@link ProduccionDAO} para pruebas unitarias.
 */
public class ProduccionDAOStub implements ProduccionDAO {

    private final Map<Integer, List<Produccion>> produccionesPorUsuario = new HashMap<Integer, List<Produccion>>();

    @Override
    public void insertarProduccion(int idUsuario, Produccion produccion) throws SQLException {
        obtenerProducciones(idUsuario).add(copiarProduccion(produccion));
    }

    @Override
    public Optional<Produccion> buscarPorFechaYLote(int idUsuario, LocalDate fecha, int nroLote) throws SQLException {
        List<Produccion> producciones = obtenerProducciones(idUsuario);
        for (int i = 0; i < producciones.size(); i++) {
            Produccion produccion = producciones.get(i);
            if (produccion.getNroLote() == nroLote && produccion.getFechaProduccion().equals(fecha)) {
                return Optional.of(copiarProduccion(produccion));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Produccion> listarTodas(int idUsuario) throws SQLException {
        List<Produccion> producciones = obtenerProducciones(idUsuario);
        List<Produccion> copia = new ArrayList<Produccion>();
        for (int i = 0; i < producciones.size(); i++) {
            copia.add(copiarProduccion(producciones.get(i)));
        }
        return copia;
    }

    @Override
    public List<Produccion> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        List<Produccion> producciones = obtenerProducciones(idUsuario);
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
    public List<Produccion> listarPorLote(int idUsuario, int nroLote) throws SQLException {
        List<Produccion> producciones = obtenerProducciones(idUsuario);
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
    public List<Produccion> listarPorLoteYRangoFechas(int idUsuario, int nroLote, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        List<Produccion> producciones = obtenerProducciones(idUsuario);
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
    public Optional<Produccion> obtenerMayorProduccion(int idUsuario, int nroLote) throws SQLException {
        List<Produccion> producciones = obtenerProducciones(idUsuario);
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
    public Optional<Produccion> obtenerMenorProduccion(int idUsuario, int nroLote) throws SQLException {
        List<Produccion> producciones = obtenerProducciones(idUsuario);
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
    public void actualizar(int idUsuario, Produccion produccion) throws SQLException {
        List<Produccion> producciones = obtenerProducciones(idUsuario);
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

    public void agregarProduccion(int idUsuario, Produccion produccion) {
        obtenerProducciones(idUsuario).add(copiarProduccion(produccion));
    }

    private List<Produccion> obtenerProducciones(int idUsuario) {
        List<Produccion> producciones = produccionesPorUsuario.get(idUsuario);
        if (producciones == null) {
            producciones = new ArrayList<Produccion>();
            produccionesPorUsuario.put(idUsuario, producciones);
        }
        return producciones;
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
