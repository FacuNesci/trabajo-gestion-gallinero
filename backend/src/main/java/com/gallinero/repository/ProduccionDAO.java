package com.gallinero.repository;

import com.gallinero.model.Produccion;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Define el contrato de persistencia para la entidad {@link Produccion}.
 * <p>
 * Gestiona la recolección diaria de huevos por lote y sus consultas históricas
 * por fecha, por lote o por ambos criterios combinados.
 * </p>
 */
public interface ProduccionDAO {

    /**
     * Registra la recolección de huevos de una jornada para un lote.
     *
     * @param idUsuario  Identificador del usuario propietario de la producción.
     * @param produccion Entidad {@link Produccion} con los totales del día y su lote.
     * @throws SQLException Si ya existe un registro para esa fecha y lote o hay un error de integridad.
     */
    void insertarProduccion(int idUsuario, Produccion produccion) throws SQLException;

    /**
     * Actualiza un registro de producción existente identificado por fecha y lote.
     *
     * @param idUsuario  Identificador del usuario propietario de la producción.
     * @param produccion Entidad {@link Produccion} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    void actualizar(int idUsuario, Produccion produccion) throws SQLException;

    /**
     * Busca el registro de producción correspondiente a una fecha y un lote específicos.
     *
     * @param idUsuario Identificador del usuario propietario de la producción.
     * @param fecha   Fecha de recolección.
     * @param nroLote Número del lote.
     * @return Un {@link Optional} con la producción del día para el lote, o vacío si no existe.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<Produccion> buscarPorFechaYLote(int idUsuario, LocalDate fecha, int nroLote) throws SQLException;

    /**
     * Lista todos los registros históricos de producción ordenados por fecha descendente.
     *
     * @param idUsuario Identificador del usuario propietario de las producciones.
     * @return Lista completa de jornadas registradas.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Produccion> listarTodas(int idUsuario) throws SQLException;

    /**
     * Lista los registros de producción comprendidos en un rango de fechas inclusive.
     *
     * @param idUsuario  Identificador del usuario propietario de las producciones.
     * @param fechaDesde Fecha inicial del período (inclusive).
     * @param fechaHasta Fecha final del período (inclusive).
     * @return Lista de registros dentro del rango ordenados cronológicamente.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Produccion> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException;

    /**
     * Lista los registros de producción de un lote ordenados por fecha descendente.
     *
     * @param idUsuario Identificador del usuario propietario de las producciones.
     * @param nroLote Número del lote a consultar.
     * @return Lista de producciones del lote.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Produccion> listarPorLote(int idUsuario, int nroLote) throws SQLException;

    /**
     * Lista los registros de producción de un lote dentro de un rango de fechas inclusive.
     *
     * @param idUsuario  Identificador del usuario propietario de las producciones.
     * @param nroLote    Número del lote a consultar.
     * @param fechaDesde Fecha inicial del período (inclusive).
     * @param fechaHasta Fecha final del período (inclusive).
     * @return Lista de registros del lote dentro del rango ordenados cronológicamente.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Produccion> listarPorLoteYRangoFechas(int idUsuario, int nroLote, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException;

    /**
     * Obtiene el registro histórico de un lote con la mayor cantidad de huevos recolectados.
     *
     * @param idUsuario Identificador del usuario propietario de las producciones.
     * @param nroLote Número del lote a consultar.
     * @return Un {@link Optional} con la jornada de mayor producción del lote, o vacío si no hay datos.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<Produccion> obtenerMayorProduccion(int idUsuario, int nroLote) throws SQLException;

    /**
     * Obtiene el registro histórico de un lote con la menor cantidad de huevos recolectados.
     *
     * @param idUsuario Identificador del usuario propietario de las producciones.
     * @param nroLote Número del lote a consultar.
     * @return Un {@link Optional} con la jornada de menor producción del lote, o vacío si no hay datos.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<Produccion> obtenerMenorProduccion(int idUsuario, int nroLote) throws SQLException;
}
