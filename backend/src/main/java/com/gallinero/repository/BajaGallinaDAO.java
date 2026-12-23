package com.gallinero.repository;

import com.gallinero.model.BajaGallina;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz de acceso a datos (DAO) para gestionar la persistencia de registros
 * de bajas o mortalidad de aves ({@link BajaGallina}) en el sistema avícola.
 */
public interface BajaGallinaDAO {

    /**
     * Inserta un nuevo registro de baja de aves en la base de datos.
     *
     * @param idUsuario Identificador del usuario propietario de la baja.
     * @param baja Objeto {@link BajaGallina} con los datos de la baja a registrar.
     * @throws SQLException Si ocurre un error de acceso o inserción en la base de datos.
     */
    void insertarBaja(int idUsuario, BajaGallina baja) throws SQLException;

    /**
     * Actualiza un registro de baja existente.
     *
     * @param idUsuario Identificador del usuario propietario de la baja.
     * @param baja Entidad {@link BajaGallina} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    void actualizar(int idUsuario, BajaGallina baja) throws SQLException;

    /**
     * Busca un registro de baja por su identificador único.
     *
     * @param idUsuario Identificador del usuario propietario de la baja.
     * @param idBaja Identificador único de la baja.
     * @return Un {@link Optional} que contiene la {@link BajaGallina} si existe, o vacío si no se encuentra.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<BajaGallina> buscarPorId(int idUsuario, int idBaja) throws SQLException;

    /**
     * Obtiene el historial completo de bajas registradas para un lote específico,
     * ordenadas cronológicamente desde la más reciente.
     *
     * @param idUsuario Identificador del usuario propietario de las bajas.
     * @param nroLote Número identificador del lote de gallinas.
     * @return Lista de {@link BajaGallina} asociadas al lote indicado.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<BajaGallina> listarPorLote(int idUsuario, int nroLote) throws SQLException;

    /**
     * Lista las bajas registradas en todos los lotes dentro de un rango de fechas inclusivo.
     *
     * @param idUsuario  Identificador del usuario propietario de las bajas.
     * @param fechaDesde Fecha inicial del rango de consulta (inclusive).
     * @param fechaHasta Fecha final del rango de consulta (inclusive).
     * @return Lista de {@link BajaGallina} ocurridas dentro del período indicado.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<BajaGallina> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException;

    /**
     * Lista todos los registros históricos de bajas ordenados por fecha descendente.
     *
     * @param idUsuario Identificador del usuario propietario de las bajas.
     * @return Lista completa de bajas registradas.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<BajaGallina> listarTodas(int idUsuario) throws SQLException;
}
