package com.gallinero.repository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.gallinero.model.Vacunacion;

/**
 * Interfaz de acceso a datos (DAO) para gestionar la persistencia de registros
 * de vacunación ({@link Vacunacion}) en el sistema avícola.
 */
public interface VacunacionDAO {

    /**
     * Inserta un nuevo registro de vacunación en la base de datos.
     *
     * @param idUsuario  Identificador del usuario propietario de la vacunación.
     * @param vacunacion Objeto {@link Vacunacion} con los datos de la aplicación sanitaria a registrar.
     * @throws SQLException Si ocurre un error de acceso o inserción en la base de datos.
     */
    void insertarVacunacion(int idUsuario, Vacunacion vacunacion) throws SQLException;

    /**
     * Actualiza un registro de vacunación existente.
     *
     * @param idUsuario  Identificador del usuario propietario de la vacunación.
     * @param vacunacion Entidad {@link Vacunacion} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    void actualizar(int idUsuario, Vacunacion vacunacion) throws SQLException;

    /**
     * Busca un registro de vacunación por su identificador único.
     *
     * @param idUsuario    Identificador del usuario propietario de la vacunación.
     * @param idVacunacion Identificador único de la vacunación.
     * @return Un {@link Optional} que contiene la {@link Vacunacion} si existe, o vacío si no se encuentra.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<Vacunacion> buscarPorId(int idUsuario, int idVacunacion) throws SQLException;

    /**
     * Obtiene el historial completo de vacunaciones aplicadas a un lote específico,
     * ordenadas cronológicamente desde la más reciente.
     *
     * @param idUsuario Identificador del usuario propietario de las vacunaciones.
     * @param nroLote Número identificador del lote de gallinas.
     * @return Lista de {@link Vacunacion} registradas para el lote indicado.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Vacunacion> listarPorLote(int idUsuario, int nroLote) throws SQLException;

    /**
     * Lista las vacunaciones que tienen una próxima dosis programada hasta una fecha límite inclusive.
     *
     * @param idUsuario   Identificador del usuario propietario de las vacunaciones.
     * @param fechaLimite Fecha máxima de vencimiento o refuerzo a consultar.
     * @return Lista de {@link Vacunacion} con refuerzos pendientes o próximos dentro del rango indicado.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Vacunacion> listarProximasVacunaciones(int idUsuario, LocalDate fechaLimite) throws SQLException;

    /**
     * Lista todos los registros de vacunación ordenados por fecha descendente.
     *
     * @param idUsuario Identificador del usuario propietario de las vacunaciones.
     * @return Lista completa de vacunaciones registradas.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Vacunacion> listarTodas(int idUsuario) throws SQLException;

    /**
     * Lista las vacunaciones cuya fecha de aplicación se encuentra dentro de un rango inclusivo.
     *
     * @param idUsuario   Identificador del usuario propietario de las vacunaciones.
     * @param fechaDesde  Fecha inicial del período (inclusive).
     * @param fechaHasta  Fecha final del período (inclusive).
     * @return Lista de {@link Vacunacion} ordenadas por fecha ascendente.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Vacunacion> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException;
}