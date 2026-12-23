package com.gallinero.repository;

import com.gallinero.model.CompraAlimento;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz de acceso a datos (DAO) para gestionar la persistencia de compras de alimento
 * balanceado ({@link CompraAlimento}) en el establecimiento avícola.
 */
public interface CompraAlimentoDAO {

    /**
     * Inserta un nuevo registro de compra de alimento en la base de datos.
     *
     * @param idUsuario Identificador del usuario propietario de la compra.
     * @param compra Objeto {@link CompraAlimento} con los datos de la compra a registrar.
     * @throws SQLException Si ocurre un error de acceso o inserción en la base de datos.
     */
    void insertarCompra(int idUsuario, CompraAlimento compra) throws SQLException;

    /**
     * Actualiza una compra de alimento existente.
     *
     * @param idUsuario Identificador del usuario propietario de la compra.
     * @param compra Entidad {@link CompraAlimento} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    void actualizar(int idUsuario, CompraAlimento compra) throws SQLException;

    /**
     * Busca una compra de alimento por su identificador único.
     *
     * @param idUsuario Identificador del usuario propietario de la compra.
     * @param idCompra Identificador único de la compra.
     * @return Un {@link Optional} que contiene la {@link CompraAlimento} si existe, o vacío si no se encuentra.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<CompraAlimento> buscarPorId(int idUsuario, int idCompra) throws SQLException;

    /**
     * Obtiene el listado completo de compras de alimento registradas, ordenadas cronológicamente
     * desde la más reciente.
     *
     * @param idUsuario Identificador del usuario propietario de las compras.
     * @return Lista de todas las {@link CompraAlimento} registradas.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<CompraAlimento> listarTodas(int idUsuario) throws SQLException;

    /**
     * Lista las compras de alimento efectuadas dentro de un rango de fechas inclusivo.
     *
     * @param idUsuario  Identificador del usuario propietario de las compras.
     * @param fechaDesde Fecha inicial del rango de consulta (inclusive).
     * @param fechaHasta Fecha final del rango de consulta (inclusive).
     * @return Lista de {@link CompraAlimento} realizadas dentro del período indicado.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<CompraAlimento> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException;

}