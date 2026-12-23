package com.gallinero.service;

import com.gallinero.dto.BajaGallinaUpdateDTO;
import com.gallinero.model.BajaGallina;
import com.gallinero.model.Lote;
import com.gallinero.repository.BajaGallinaDAO;
import com.gallinero.repository.LoteDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Servicio de lógica de negocio para la gestión de bajas o mortalidad de aves
 * en los lotes del establecimiento avícola.
 * <p>
 * Coordina las validaciones de existencia de lote, integridad de cantidades,
 * disponibilidad de población activa y coherencia temporal antes de delegar
 * la persistencia en {@link BajaGallinaDAO}.
 * </p>
 *
 * @see BajaGallinaDAO
 * @see LoteDAO
 * @see BajaGallina
 */
public class BajaGallinaService {

    private final LoteDAO loteDAO;
    private final BajaGallinaDAO bajaGallinaDAO;

    /**
     * Construye el servicio inyectando las dependencias de acceso a datos necesarias.
     *
     * @param loteDAO        DAO encargado de consultar y validar la existencia y población de los lotes.
     * @param bajaGallinaDAO DAO encargado de la persistencia de registros de bajas.
     * @throws NullPointerException Si alguno de los DAOs proporcionados es {@code null}.
     */
    public BajaGallinaService(LoteDAO loteDAO, BajaGallinaDAO bajaGallinaDAO) {
        this.loteDAO = Objects.requireNonNull(loteDAO, "loteDAO no puede ser nulo");
        this.bajaGallinaDAO = Objects.requireNonNull(bajaGallinaDAO, "bajaGallinaDAO no puede ser nulo");
    }

    /**
     * Valida y registra una baja de gallinas sobre un lote existente.
     * <p>
     * Verifica que los datos obligatorios sean válidos, que la cantidad de bajas sea
     * estrictamente positiva, que el lote exista, que la fecha de baja no sea anterior
     * al nacimiento del lote y que la cantidad de bajas no supere la población activa
     * actual del lote.
     * </p>
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param baja Entidad {@link BajaGallina} a registrar.
     * @throws IllegalArgumentException Si algún dato es inválido, el lote no existe, las fechas
     *                                  son incoherentes o la cantidad supera las aves activas.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public void registrarBaja(int idUsuario, BajaGallina baja) throws SQLException {
        if(baja == null){
            throw new IllegalArgumentException("El registro de baja no puede ser nulo");
        }
        if(baja.getFechaBaja() == null){
            throw new IllegalArgumentException("La fecha de baja es obligatoria");
        }
        if(baja.getCantidadBajas() <= 0){
            throw new IllegalArgumentException("La cantidad de bajas debe ser mayor a cero");
        }

        Optional<Lote> loteOptional = loteDAO.buscarPorNumero(idUsuario, baja.getNroLote());
        if(loteOptional.isEmpty()){
            throw new IllegalArgumentException("No existe un lote registrado con el número:" + baja.getNroLote());
        }

        Lote lote = loteOptional.get();

        if (lote.getFechaNacimiento() != null && baja.getFechaBaja().isBefore(lote.getFechaNacimiento())) {
            throw new IllegalArgumentException("La fecha de baja no puede ser anterior a la fecha de nacimiento del lote");
        }

        if (baja.getCantidadBajas() > lote.getCantGallinasActual()) {
            throw new IllegalArgumentException( "La cantidad de bajas (" + baja.getCantidadBajas() + ") no puede superar la población activa actual del lote (" 
                                                                                                                            + lote.getCantGallinasActual() + ")");
        }

        bajaGallinaDAO.insertarBaja(idUsuario, baja);
    }   

    /**
     * Aplica una actualización parcial a un registro de baja existente.
     *
     * @param idUsuario Identificador del usuario propietario de la baja.
     * @param idBaja Identificador único de la baja a modificar.
     * @param dto    Campos a actualizar. Solo se aplican los valores no nulos.
     * @return La baja con los valores ya actualizados.
     * @throws IllegalArgumentException Si el identificador es inválido, la baja no existe o los datos finales no son válidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public BajaGallina actualizarBaja(int idUsuario, int idBaja, BajaGallinaUpdateDTO dto) throws SQLException {
        if (idBaja <= 0) {
            throw new IllegalArgumentException("El idBaja debe ser mayor a cero");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de actualización de la baja son obligatorios");
        }

        Optional<BajaGallina> bajaOpcional = bajaGallinaDAO.buscarPorId(idUsuario, idBaja);
        if (bajaOpcional.isEmpty()) {
            throw new IllegalArgumentException("No existe una baja registrada con el ID: " + idBaja);
        }

        BajaGallina baja = bajaOpcional.get();
        if (dto.getNroLote() != null) {
            baja.setNroLote(dto.getNroLote());
        }
        if (dto.getFechaBaja() != null) {
            baja.setFechaBaja(dto.getFechaBaja());
        }
        if (dto.getCantidadBajas() != null) {
            baja.setCantidadBajas(dto.getCantidadBajas());
        }
        if (dto.getMotivo() != null) {
            baja.setMotivo(dto.getMotivo().trim());
        }

        validarBajaActualizada(idUsuario, baja);
        bajaGallinaDAO.actualizar(idUsuario, baja);
        return baja;
    }

    private void validarBajaActualizada(int idUsuario, BajaGallina baja) throws SQLException {
        if (baja.getNroLote() <= 0) {
            throw new IllegalArgumentException("El número de lote debe ser mayor a cero");
        }
        if (baja.getFechaBaja() == null) {
            throw new IllegalArgumentException("La fecha de baja es obligatoria");
        }
        if (baja.getCantidadBajas() <= 0) {
            throw new IllegalArgumentException("La cantidad de bajas debe ser mayor a cero");
        }

        Optional<Lote> loteOptional = loteDAO.buscarPorNumero(idUsuario, baja.getNroLote());
        if (loteOptional.isEmpty()) {
            throw new IllegalArgumentException("No existe un lote registrado con el número:" + baja.getNroLote());
        }

        Lote lote = loteOptional.get();
        if (lote.getFechaNacimiento() != null && baja.getFechaBaja().isBefore(lote.getFechaNacimiento())) {
            throw new IllegalArgumentException("La fecha de baja no puede ser anterior a la fecha de nacimiento del lote");
        }
        if (baja.getCantidadBajas() > lote.getCantGallinasActual()) {
            throw new IllegalArgumentException("La cantidad de bajas (" + baja.getCantidadBajas()
                    + ") no puede superar la población activa actual del lote (" + lote.getCantGallinasActual() + ")");
        }
    }

    /**
     * Busca un registro de baja específico por su identificador único.
     *
     * @param idUsuario Identificador del usuario propietario de la baja.
     * @param idBaja Identificador único de la baja.
     * @return Un {@link Optional} con la {@link BajaGallina} encontrada, o vacío si no existe.
     * @throws IllegalArgumentException Si el identificador es menor o igual a cero.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public Optional<BajaGallina> buscarPorId(int idUsuario, int idBaja) throws SQLException {
        if(idBaja <= 0){
            throw new IllegalArgumentException("El idBaja debe ser mayor a cero");
        }
        return bajaGallinaDAO.buscarPorId(idUsuario, idBaja);
    }

    /**
     * Obtiene el historial completo de bajas registradas para un lote específico.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número identificador del lote.
     * @return Lista de {@link BajaGallina} ordenadas de más reciente a más antigua.
     * @throws IllegalArgumentException Si el lote indicado no existe.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<BajaGallina> obtenerHistorialPorLote(int idUsuario, int nroLote) throws SQLException {
        if(loteDAO.buscarPorNumero(idUsuario, nroLote).isEmpty()){
            throw new IllegalArgumentException("No existe el lote con numero: " + nroLote);
        }
        return bajaGallinaDAO.listarPorLote(idUsuario, nroLote);
    }

    /**
     * Obtiene todas las bajas registradas en el establecimiento dentro de un rango de fechas.
     *
     * @param idUsuario  Identificador del usuario propietario de las bajas.
     * @param fechaDesde Fecha inicial del período (inclusive).
     * @param fechaHasta Fecha final del período (inclusive).
     * @return Lista de {@link BajaGallina} ocurridas dentro del rango indicado.
     * @throws IllegalArgumentException Si alguna fecha es nula o {@code fechaDesde} es posterior a {@code fechaHasta}.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<BajaGallina> obtenerBajasPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        if(fechaDesde == null || fechaHasta == null){
            throw new IllegalArgumentException("Las fechas desde y hasta no deben ser nulas");
        }
        if(fechaDesde.isAfter(fechaHasta)){
            throw new IllegalArgumentException("La fecha desde no puede ser posterior a la fecha hasta");
        }

        return bajaGallinaDAO.listarPorRangoFechas(idUsuario, fechaDesde, fechaHasta);
    }

    /**
     * Lista todos los registros históricos de bajas ordenados por fecha descendente.
     *
     * @param idUsuario Identificador del usuario propietario de las bajas.
     * @return Lista completa de bajas registradas.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<BajaGallina> listarTodas(int idUsuario) throws SQLException {
        return bajaGallinaDAO.listarTodas(idUsuario);
    }

    /**
     * Lista las bajas registradas para un lote específico.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número del lote a consultar.
     * @return Lista de bajas del lote ordenadas por fecha descendente.
     * @throws IllegalArgumentException Si el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<BajaGallina> listarPorLote(int idUsuario, int nroLote) throws SQLException {
        if (loteDAO.buscarPorNumero(idUsuario, nroLote).isEmpty()) {
            throw new IllegalArgumentException("El número de lote debe existir.");
        }
        return bajaGallinaDAO.listarPorLote(idUsuario, nroLote);
    }
}