package com.gallinero.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.gallinero.dto.VacunacionUpdateDTO;
import com.gallinero.model.Vacunacion;
import com.gallinero.repository.LoteDAO;
import com.gallinero.repository.VacunacionDAO;

/**
 * Servicio de lógica de negocio para la gestión sanitaria y el calendario de
 * vacunación de los lotes del establecimiento avícola.
 * <p>
 * Coordina las validaciones de existencia de lote, integridad de datos obligatorios
 * y coherencia temporal de refuerzos antes de delegar la persistencia en
 * {@link VacunacionDAO}.
 * </p>
 *
 * @see VacunacionDAO
 * @see LoteDAO
 * @see Vacunacion
 */
public class VacunacionService {
    
    private final LoteDAO loteDAO;
    private final VacunacionDAO vacunacionDAO;

    /**
     * Construye el servicio inyectando las dependencias de acceso a datos necesarias.
     *
     * @param vacunacionDAO DAO encargado de la persistencia de vacunaciones.
     * @param loteDAO       DAO encargado de consultar y validar la existencia de lotes.
     * @throws NullPointerException Si alguno de los DAOs proporcionados es {@code null}.
     */
    public VacunacionService(LoteDAO loteDAO, VacunacionDAO vacunacionDAO){
        this.loteDAO = Objects.requireNonNull(loteDAO, "loteDAO no puede ser nulo");
        this.vacunacionDAO = Objects.requireNonNull(vacunacionDAO, "vacunacionDAO no puede ser nulo");
    }

    /**
     * Valida y registra una nueva aplicación de vacuna sobre un lote existente.
     * <p>
     * Verifica que los campos obligatorios estén presentes, que el lote asociado
     * exista en el sistema y que, en caso de indicarse una fecha de refuerzo
     * ({@code proximaFecha}), esta no sea anterior a la fecha de aplicación.
     * </p>
     *
     * @param idUsuario  Identificador del usuario propietario del lote.
     * @param vacunacion Entidad {@link Vacunacion} a registrar.
     * @throws IllegalArgumentException Si algún dato obligatorio es inválido, el lote no existe
     *                                  o las fechas son incoherentes.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public void registrarVacunacion(int idUsuario, Vacunacion vacunacion) throws SQLException {
        if (vacunacion == null) {
            throw new IllegalArgumentException("La vacunación a registrar no puede ser null.");
        }
        normalizarYValidarMonto(vacunacion);
        if (vacunacion.getFechaVacunacion() == null) {
            throw new IllegalArgumentException("La fecha de vacunación es obligatoria.");
        }
        if (vacunacion.getTipoVacuna() == null || vacunacion.getTipoVacuna().isBlank()) {
            throw new IllegalArgumentException("El tipo de vacuna es obligatorio.");
        }
        if (vacunacion.getProximaFecha() != null
                && vacunacion.getProximaFecha().isBefore(vacunacion.getFechaVacunacion())) {
            throw new IllegalArgumentException(
                    "La fecha del próximo refuerzo no puede ser anterior a la fecha de vacunación."
            );
        }

        if (loteDAO.buscarPorNumero(idUsuario, vacunacion.getNroLote()).isEmpty()) {
            throw new IllegalArgumentException("No existe un lote registrado con el número: " + vacunacion.getNroLote());
        }

        vacunacionDAO.insertarVacunacion(idUsuario, vacunacion);
    }

    /**
     * Aplica una actualización parcial a un registro de vacunación existente.
     *
     * @param idUsuario    Identificador del usuario propietario de la vacunación.
     * @param idVacunacion Identificador único de la vacunación a modificar.
     * @param dto          Campos a actualizar. Solo se aplican los valores no nulos.
     * @return La vacunación con los valores ya actualizados.
     * @throws IllegalArgumentException Si el identificador es inválido, la vacunación no existe o los datos finales no son válidos.
     * @throws SQLException             Si ocurre un error en la capa de persistencia.
     */
    public Vacunacion actualizarVacunacion(int idUsuario, int idVacunacion, VacunacionUpdateDTO dto) throws SQLException {
        if (idVacunacion <= 0) {
            throw new IllegalArgumentException("El id de la vacunacion debe ser mayor que 0");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de actualización de la vacunación son obligatorios");
        }

        Optional<Vacunacion> vacunacionOpcional = vacunacionDAO.buscarPorId(idUsuario, idVacunacion);
        if (vacunacionOpcional.isEmpty()) {
            throw new IllegalArgumentException("No existe una vacunación registrada con el ID: " + idVacunacion);
        }

        Vacunacion vacunacion = vacunacionOpcional.get();
        if (dto.getNroLote() != null) {
            vacunacion.setNroLote(dto.getNroLote());
        }
        if (dto.getFechaVacunacion() != null) {
            vacunacion.setFechaVacunacion(dto.getFechaVacunacion());
        }
        if (dto.getTipoVacuna() != null) {
            vacunacion.setTipoVacuna(dto.getTipoVacuna().trim());
        }
        if (dto.getDosisOVia() != null) {
            vacunacion.setDosisOVia(dto.getDosisOVia().trim());
        }
        if (dto.getProximaFecha() != null) {
            vacunacion.setProximaFecha(dto.getProximaFecha());
        }
        if (dto.getObservaciones() != null) {
            vacunacion.setObservaciones(dto.getObservaciones().trim());
        }
        if (dto.getMonto() != null) {
            vacunacion.setMonto(dto.getMonto());
        }

        validarVacunacionActualizada(idUsuario, vacunacion);
        vacunacionDAO.actualizar(idUsuario, vacunacion);
        return vacunacion;
    }

    private void validarVacunacionActualizada(int idUsuario, Vacunacion vacunacion) throws SQLException {
        normalizarYValidarMonto(vacunacion);
        if (vacunacion.getNroLote() <= 0) {
            throw new IllegalArgumentException("El número de lote debe ser mayor a cero");
        }
        if (vacunacion.getFechaVacunacion() == null) {
            throw new IllegalArgumentException("La fecha de vacunación es obligatoria.");
        }
        if (vacunacion.getTipoVacuna() == null || vacunacion.getTipoVacuna().isBlank()) {
            throw new IllegalArgumentException("El tipo de vacuna es obligatorio.");
        }
        if (vacunacion.getProximaFecha() != null
                && vacunacion.getProximaFecha().isBefore(vacunacion.getFechaVacunacion())) {
            throw new IllegalArgumentException("La fecha del próximo refuerzo no puede ser anterior a la fecha de vacunación.");
        }
        if (loteDAO.buscarPorNumero(idUsuario, vacunacion.getNroLote()).isEmpty()) {
            throw new IllegalArgumentException("No existe un lote registrado con el número: " + vacunacion.getNroLote());
        }
    }

    private void normalizarYValidarMonto(Vacunacion vacunacion) {
        if (vacunacion.getMonto() == null) {
            vacunacion.setMonto(BigDecimal.ZERO);
        }
        if (vacunacion.getMonto().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El monto de la vacunación no puede ser negativo.");
        }
    }

    /**
     * Busca un registro de vacunación específico por su identificador único.
     *
     * @param idUsuario    Identificador del usuario propietario del registro sanitario.
     * @param idVacunacion Identificador único del registro sanitario.
     * @return Un {@link Optional} con la {@link Vacunacion} encontrada, o vacío si no existe.
     * @throws IllegalArgumentException Si el identificador es menor o igual a cero.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public Optional<Vacunacion> buscarPorId(int idUsuario, int idVacunacion) throws SQLException {
        if(idVacunacion <= 0){
            throw new IllegalArgumentException("El id de la vacunacion debe ser mayor que 0");
        }

        return vacunacionDAO.buscarPorId(idUsuario, idVacunacion);
    }

    /**
     * Obtiene el historial sanitario completo de un lote específico.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número identificador del lote.
     * @return Lista de {@link Vacunacion} aplicadas al lote, ordenadas de más reciente a más antigua.
     * @throws IllegalArgumentException Si el lote indicado no existe.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<Vacunacion> obtenerHistorialPorLote(int idUsuario, int nroLote) throws SQLException {
        if (loteDAO.buscarPorNumero(idUsuario, nroLote).isEmpty()) {
            throw new IllegalArgumentException("No existe un lote registrado con el número: " + nroLote);
        }

        return vacunacionDAO.listarPorLote(idUsuario, nroLote);
    }

    /**
     * Consulta las vacunaciones que tienen un refuerzo vencido o programado dentro de los
     * próximos {@code diasAnticipacion} días a partir de la fecha actual.
     *
     * @param idUsuario        Identificador del usuario propietario de las vacunaciones.
     * @param diasAnticipacion Cantidad de días hacia adelante a incluir en la ventana de alerta
     *                         (0 incluye solo vencidas o programadas para hoy).
     * @return Lista de {@link Vacunacion} ordenadas por fecha de refuerzo ascendente.
     * @throws IllegalArgumentException Si {@code diasAnticipacion} es negativo.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<Vacunacion> obtenerProximasVacunas(int idUsuario, int diasAnticipacion) throws SQLException {
        if (diasAnticipacion < 0) {
            throw new IllegalArgumentException("Los días de anticipación no pueden ser negativos.");
        }
        LocalDate fechaLimite = LocalDate.now().plusDays(diasAnticipacion);
        return vacunacionDAO.listarProximasVacunaciones(idUsuario, fechaLimite);
    }

    /**
     * Lista todos los registros de vacunación ordenados por fecha descendente.
     *
     * @param idUsuario Identificador del usuario propietario de las vacunaciones.
     * @return Lista completa de vacunaciones registradas.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<Vacunacion> listarTodas(int idUsuario) throws SQLException {
        return vacunacionDAO.listarTodas(idUsuario);
    }

    /**
     * Lista las vacunaciones registradas para un lote específico.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número del lote a consultar.
     * @return Lista de vacunaciones del lote ordenadas por fecha descendente.
     * @throws IllegalArgumentException Si el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<Vacunacion> listarPorLote(int idUsuario, int nroLote) throws SQLException {
        if (loteDAO.buscarPorNumero(idUsuario, nroLote).isEmpty()) {
            throw new IllegalArgumentException("El número de lote debe existir.");
        }
        return vacunacionDAO.listarPorLote(idUsuario, nroLote);
    }
}
