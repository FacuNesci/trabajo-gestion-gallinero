package com.gallinero.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.gallinero.dto.LoteUpdateDTO;
import com.gallinero.model.Lote;
import com.gallinero.repository.LoteDAO;


/**
 * Servicio de lógica de negocio para la gestión de {@link Lote}.
 * <p>
 * Encapsula las reglas de validación previa a la persistencia (unicidad del
 * número de lote, coherencia de fechas y poblaciones) y el cálculo de edad en
 * semanas para evaluar curvas de postura.
 * </p>
 */
public class LoteService {
    
    private final LoteDAO loteDAO;


    /**
     * Construye el servicio inyectando su dependencia de acceso a datos.
     *
     * @param loteDAO Implementación de {@link LoteDAO} (JDBC o stub de prueba).
     */
    public LoteService(LoteDAO loteDAO){
        this.loteDAO = Objects.requireNonNull(loteDAO, "loteDAO no puede ser nulo");    
    }


    /**
     * Valida y registra un nuevo lote de gallinas en el sistema.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param lote Entidad {@link Lote} a registrar.
     * @throws IllegalArgumentException Si los datos del lote son inválidos o el número de lote ya existe.
     * @throws SQLException             Si ocurre un error de persistencia.
     */
    public void registrarLote(int idUsuario, Lote lote) throws SQLException{
        validarDatosLote(lote);

        if(loteDAO.buscarPorNumero(idUsuario, lote.getNroLote()).isPresent()) throw new IllegalArgumentException("Ya existe un lote registrado con el número " + lote.getNroLote() + ".");

        loteDAO.insertarLote(idUsuario, lote);
    }

    /**
     * Valida los datos obligatorios y las reglas de negocio comunes de un lote.
     *
     * @param lote Entidad {@link Lote} a validar.
     * @throws IllegalArgumentException Si el lote es nulo o alguno de sus datos es inválido.
     */
    private void validarDatosLote(Lote lote) {
        if(lote == null) throw new IllegalArgumentException("El lote no puede ser nulo");

        if(lote.getNroLote() <= 0) throw new IllegalArgumentException("El nro_lote debe ser mayor a 0");

        if(lote.getFechaNacimiento() == null) throw new IllegalArgumentException("La fecha del lote es obligatoria");

        if (lote.getFechaNacimiento().isAfter(LocalDate.now())) throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura");

        if(lote.getCantidadGallinasInicial() <= 0) throw new IllegalArgumentException("La cantidad de gallinas iniciales debe ser mayor a 0");

        if(lote.getCantGallinasActual() < 0 || lote.getCantGallinasActual() > lote.getCantidadGallinasInicial()) throw new IllegalArgumentException(
                                                                                                         "La cantidad actual de gallinas debe estar entre 0 y la cantidad inicial ("
                                                                                                         + lote.getCantidadGallinasInicial() + ").");

        if(lote.getRaza() == null || lote.getRaza().trim().isEmpty()) throw new IllegalArgumentException("La raza del lote es obligatoria");

        if(!esRazaValida(lote.getRaza())) throw new IllegalArgumentException("La raza del lote no es válida. Valores permitidos: RHODE_ISLAND_RED, LOHMANN_BROWN");
    }

    /**
     * Valida y actualiza un lote existente.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param lote Entidad {@link Lote} con los datos actualizados a persistir.
     * @throws IllegalArgumentException Si los datos son inválidos o el lote no existe.
     * @throws SQLException             Si ocurre un error de persistencia.
     */
    public void actualizarLote(int idUsuario, Lote lote) throws SQLException{
        validarDatosLote(lote);

        if(loteDAO.buscarPorNumero(idUsuario, lote.getNroLote()).isEmpty()) throw new IllegalArgumentException("No existe el lote número " + lote.getNroLote() + ".");

        loteDAO.actualizarLote(idUsuario, lote);
    }

    /**
     * Aplica una actualización parcial a un lote existente.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número identificador del lote a modificar.
     * @param dto     Campos a actualizar. Solo se aplican los valores no nulos.
     * @return El lote con los valores ya actualizados.
     * @throws IllegalArgumentException Si el identificador es inválido, el lote no existe o los datos finales no son válidos.
     * @throws SQLException             Si ocurre un error de persistencia.
     */
    public Lote actualizarLote(int idUsuario, int nroLote, LoteUpdateDTO dto) throws SQLException {
        if (nroLote <= 0) {
            throw new IllegalArgumentException("El nro_lote debe ser mayor a 0");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de actualización del lote son obligatorios");
        }

        Optional<Lote> loteOpcional = loteDAO.buscarPorNumero(idUsuario, nroLote);
        if (loteOpcional.isEmpty()) {
            throw new IllegalArgumentException("No existe el lote número " + nroLote + ".");
        }

        Lote lote = loteOpcional.get();
        if (dto.getFechaNacimiento() != null) {
            lote.setFechaNacimiento(dto.getFechaNacimiento());
        }
        if (dto.getCantidadGallinasInicial() != null) {
            lote.setCantidadGallinasInicial(dto.getCantidadGallinasInicial());
        }
        if (dto.getCantGallinasActual() != null) {
            lote.setCantGallinasActual(dto.getCantGallinasActual());
        }
        if (dto.getRaza() != null) {
            lote.setRaza(dto.getRaza().trim());
        }

        validarDatosLote(lote);
        loteDAO.actualizar(idUsuario, lote);
        return lote;
    }


    /**
     * Verifica si la raza indicada corresponde a una raza soportada por el sistema.
     *
     * @param raza Raza a validar.
     * @return {@code true} si la raza es válida; {@code false} en caso contrario.
     */
    private boolean esRazaValida(String raza) {
        if (raza == null) {
            return false;
        }
        if (raza.equals("RHODE_ISLAND_RED")) {
            return true;
        }
        if (raza.equals("LOHMANN_BROWN")) {
            return true;
        }
        return false;
    }


    /**
     * Busca un lote por su número identificador.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número del lote.
     * @return Un {@link Optional} con el lote encontrado, o vacío si no existe.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public Optional<Lote> buscarPorNumero(int idUsuario, int nroLote) throws SQLException {
        return loteDAO.buscarPorNumero(idUsuario, nroLote);
    }


    /**
     * Calcula las semanas de vida cumplidas por un lote hasta una fecha dada.
     *
     * @param idUsuario       Identificador del usuario propietario del lote.
     * @param nroLote         Número del lote a consultar.
     * @param fechaReferencia Fecha hasta la cual se calcula la edad.
     * @return Cantidad entera de semanas transcurridas desde el nacimiento.
     * @throws IllegalArgumentException Si la fecha es nula, el lote no existe o la fecha es anterior al nacimiento.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public long calcularSemanasDeVida(int idUsuario, int nroLote, LocalDate fechaReferencia) throws SQLException {
        if (fechaReferencia == null) {
            throw new IllegalArgumentException("La fecha de referencia no puede ser nula.");
        }

        Optional<Lote> loteOpcional = loteDAO.buscarPorNumero(idUsuario, nroLote);

        if (loteOpcional.isEmpty()) {
            throw new IllegalArgumentException("No existe el lote número " + nroLote + ".");
        }

        Lote lote = loteOpcional.get();

        if (fechaReferencia.isBefore(lote.getFechaNacimiento())) {
            throw new IllegalArgumentException(
                            "La fecha de referencia (" + fechaReferencia + ") es anterior al nacimiento del lote ("
                            + lote.getFechaNacimiento() + ").");
        }

        return ChronoUnit.WEEKS.between(lote.getFechaNacimiento(), fechaReferencia);
    }


    /**
    * Lista todos los lotes registrados ordenados por número.
    *
    * @param idUsuario Identificador del usuario propietario de los lotes.
    * @return Lista de lotes existentes.
    * @throws SQLException Si ocurre un error al consultar la base de datos.
    */
    public List<Lote> listarLotes(int idUsuario) throws SQLException {
        return loteDAO.listarLotes(idUsuario);
    }

}
