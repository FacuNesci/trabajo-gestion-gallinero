package com.gallinero.repository;

import com.gallinero.model.Produccion;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Define el contrato de persistencia para la entidad {@link Produccion}.
 * <p>
 * Gestiona la recolección diaria consolidada de todo el gallinero (sin distinción
 * por lote, dado que las camadas comparten el mismo espacio de postura) y sus
 * consultas históricas por fecha o período.
 * </p>
 */
public interface ProduccionDAO {

    /**
     * Registra la recolección de huevos de una jornada.
     *
     * @param produccion Entidad {@link Produccion} con los totales del día.
     * @throws SQLException Si ya existe un registro para esa fecha o hay un error de integridad.
     */
    void insertarProduccion(Produccion produccion) throws SQLException;

    /**
     * Busca el registro de producción correspondiente a una fecha específica.
     *
     * @param fecha Fecha de recolección.
     * @return Un {@link Optional} con la producción del día, o vacío si aún no se cargó.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<Produccion> buscarPorFecha(LocalDate fecha) throws SQLException;

    /**
     * Lista todos los registros históricos de producción ordenados por fecha descendente.
     *
     * @return Lista completa de jornadas registradas.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Produccion> listarTodas() throws SQLException;

    /**
     * Lista los registros de producción comprendidos en un rango de fechas inclusive.
     *
     * @param fechaDesde Fecha inicial del período (inclusive).
     * @param fechaHasta Fecha final del período (inclusive).
     * @return Lista de registros dentro del rango ordenados cronológicamente.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Produccion> listarPorRangoFechas(LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException;

    /**
     * Obtiene el registro histórico con la mayor cantidad de huevos recolectados.
     *
     * @return Un {@link Optional} con la jornada de mayor producción, o vacío si no hay datos.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<Produccion> obtenerMayorProduccion() throws SQLException;

    /**
     * Obtiene el registro histórico con la menor cantidad de huevos recolectados.
     *
     * @return Un {@link Optional} con la jornada de menor producción, o vacío si no hay datos.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<Produccion> obtenerMenorProduccion() throws SQLException;
}