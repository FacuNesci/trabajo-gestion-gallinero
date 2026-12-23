package com.gallinero.repository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.gallinero.model.Lote;

/**
 * Define el contrato de persistencia para la entidad {@link Lote}.
 * <p>
 * Desacopla la lógica de negocio del mecanismo de almacenamiento subyacente
 * (JDBC/PostgreSQL, memoria para pruebas unitarias, etc.).
 * </p>
 */
public interface LoteDAO {
    

    /**
     * Inserta un nuevo lote en el repositorio.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param lote Entidad {@link Lote} con los datos iniciales a registrar.
     * @throws SQLException Si ocurre un error de integridad o acceso a la base de datos.
     */
    void insertarLote(int idUsuario, Lote lote) throws SQLException;

    /**
     * Busca un lote específico por su número identificador.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número único del lote.
     * @return Un {@link Optional} con el lote encontrado, o vacío si no existe.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<Lote> buscarPorNumero(int idUsuario, int nroLote) throws SQLException;

    /**
     * Recupera todos los lotes registrados ordenados por número de lote.
     *
     * @param idUsuario Identificador del usuario propietario de los lotes.
     * @return Lista de todos los lotes existentes (vacía si no hay registros).
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<Lote> listarLotes(int idUsuario) throws SQLException;


    /**
     * Actualiza la cantidad actual de aves vivas de un lote.
     *
     * @param idUsuario     Identificador del usuario propietario del lote.
     * @param nroLote       Número identificador del lote a modificar.
     * @param nuevaCantidad Nueva cantidad de aves activas (debe ser mayor o igual a 0).
     * @throws SQLException Si ocurre un error al actualizar o el lote no existe.
     */ 
    void actualizarCantidades(int idUsuario, int nroLote, int nuevaCantidad) throws SQLException;

    /**
     * Actualiza los datos principales de un lote existente.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param lote Entidad {@link Lote} con el número de lote y los valores a persistir.
     * @throws SQLException             Si ocurre un error al actualizar la base de datos.
     * @throws IllegalArgumentException Si no existe un lote con el número indicado.
     */
    void actualizarLote(int idUsuario, Lote lote) throws SQLException;

    /**
     * Actualiza los datos de un lote existente.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param lote Entidad {@link Lote} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     * @throws IllegalArgumentException Si no existe un lote con el número indicado.
     */
    void actualizar(int idUsuario, Lote lote) throws SQLException;
}
