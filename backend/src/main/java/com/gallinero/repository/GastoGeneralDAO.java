package com.gallinero.repository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.gallinero.model.GastoGeneral;

/**
* Interfaz de acceso a datos (DAO) para gestionar la persistencia de gastos operativos
* y generales ({@link GastoGeneral}) en el establecimiento avícola.
*/
public interface GastoGeneralDAO {

    /**
     * Inserta un nuevo gasto general en la base de datos.
     *
     * @param idUsuario Identificador del usuario propietario del gasto.
     * @param gasto Objeto {@link GastoGeneral} con los datos del gasto a registrar.
     * @throws SQLException Si ocurre un error de acceso o inserción en la base de datos.
     */
    void insertarGasto(int idUsuario, GastoGeneral gasto)throws SQLException;

    /**
     * Actualiza un gasto general existente.
     *
     * @param idUsuario Identificador del usuario propietario del gasto.
     * @param gasto Entidad {@link GastoGeneral} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    void actualizar(int idUsuario, GastoGeneral gasto) throws SQLException;

    /**
     * Busca un gasto general por su identificador único.
     *
     * @param idUsuario Identificador del usuario propietario del gasto.
     * @param idGasto Identificador único del gasto.
     * @return Un {@link Optional} que contiene el {@link GastoGeneral} si existe, o vacío si no se encuentra.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<GastoGeneral> buscarPorId(int idUsuario, int idGasto) throws SQLException;

    /**
     * Obtiene el listado completo de gastos generales registrados, ordenados cronológicamente
     * desde el más reciente.
     *
     * @param idUsuario Identificador del usuario propietario de los gastos.
     * @return Lista de todos los {@link GastoGeneral} registrados.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<GastoGeneral> listarTodos(int idUsuario) throws SQLException;

    /**
     * Lista los gastos generales ocurridos dentro de un rango de fechas inclusivo.
     *
     * @param idUsuario Identificador del usuario propietario de los gastos.
     * @param fechaDesde Fecha inicial del rango de consulta (inclusive).
     * @param fechaHasta Fecha final del rango de consulta (inclusive).
     * @return Lista de {@link GastoGeneral} registrados dentro del período indicado.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<GastoGeneral> listarPorRangoFechas(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException;
}
