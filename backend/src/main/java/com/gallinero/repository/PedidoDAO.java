package com.gallinero.repository;

import com.gallinero.model.Pedido;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz de acceso a datos (DAO) para gestionar la persistencia de pedidos y ventas
 * de maples de huevos ({@link Pedido}) en el establecimiento avícola.
 */
public interface PedidoDAO {

    /**
     * Inserta un nuevo pedido en la base de datos.
     *
     * @param idUsuario Identificador del usuario propietario del pedido.
     * @param pedido Objeto {@link Pedido} con los datos del pedido a registrar.
     * @throws SQLException Si ocurre un error de acceso o inserción en la base de datos.
     */
    void insertarPedido(int idUsuario, Pedido pedido) throws SQLException;

    /**
     * Actualiza un pedido existente.
     *
     * @param idUsuario Identificador del usuario propietario del pedido.
     * @param pedido Entidad {@link Pedido} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    void actualizar(int idUsuario, Pedido pedido) throws SQLException;

    /**
     * Busca un pedido por su identificador único.
     *
     * @param idUsuario Identificador del usuario propietario del pedido.
     * @param idPedido Identificador único del pedido.
     * @return Un {@link Optional} que contiene el {@link Pedido} si existe, o vacío si no se encuentra.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<Pedido> buscarPorId(int idUsuario, int idPedido) throws SQLException;

    /**
     * Obtiene el listado completo de pedidos registrados, ordenados cronológicamente
     * desde el más reciente.
     *
     * @param idUsuario Identificador del usuario propietario de los pedidos.
     * @return Lista de todos los {@link Pedido} registrados.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Pedido> listarTodos(int idUsuario) throws SQLException;

    /**
     * Lista los pedidos filtrando por su estado de entrega/venta.
     *
     * @param idUsuario Identificador del usuario propietario de los pedidos.
     * @param estado Estado del pedido: {@code PENDIENTE}, {@code ENTREGADO} o {@code VENDIDO}.
     * @return Lista de {@link Pedido} que coinciden con el estado indicado.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Pedido> listarPorEstado(int idUsuario, String estado) throws SQLException;

    /**
     * Lista los pedidos cuya fecha pactada se encuentra dentro de un rango de fechas inclusivo.
     *
     * @param idUsuario  Identificador del usuario propietario de los pedidos.
     * @param fechaDesde Fecha inicial del rango de consulta (inclusive).
     * @param fechaHasta Fecha final del rango de consulta (inclusive).
     * @return Lista de {@link Pedido} programados dentro del período indicado.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Pedido> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException;

    /**
     * Actualiza el estado de un pedido existente.
     *
     * @param idUsuario Identificador del usuario propietario del pedido.
     * @param idPedido Identificador único del pedido a actualizar.
     * @param estado Nuevo estado del pedido: {@code PENDIENTE}, {@code ENTREGADO} o {@code VENDIDO}.
     * @return {@code true} si se actualizó el registro; {@code false} si no existía un pedido con ese ID.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    boolean actualizarEstado(int idUsuario, int idPedido, String estado) throws SQLException;
}