package com.gallinero.service;

import com.gallinero.model.EvaluacionPostura;
import com.gallinero.model.Lote;
import com.gallinero.model.Produccion;
import com.gallinero.repository.LoteDAO;
import com.gallinero.repository.ProduccionDAO;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Servicio de lógica de negocio para el registro y análisis de {@link Produccion}.
 * <p>
 * Valida la coherencia de las cargas diarias por lote (tanto de huevos totales
 * como de maples clasificados por tamaño), calcula los porcentajes de postura
 * diaria y semanal en función de la población activa de cada camada y expone
 * consultas de totales, evaluaciones contra la curva ideal y récords históricos.
 * </p>
 */
public class ProduccionService {

    private final LoteDAO loteDAO;
    private final ProduccionDAO produccionDAO;

    /**
     * Construye el servicio inyectando sus dependencias de acceso a datos.
     *
     * @param loteDAO       Implementación de {@link LoteDAO} para consultar lotes y poblaciones.
     * @param produccionDAO Implementación de {@link ProduccionDAO} para persistir y consultar recolecciones.
     */
    public ProduccionService(LoteDAO loteDAO, ProduccionDAO produccionDAO) {
        this.loteDAO = Objects.requireNonNull(loteDAO, "loteDAO no puede ser nulo");
        this.produccionDAO = Objects.requireNonNull(produccionDAO, "produccionDAO no puede ser nulo");
    }

    /**
     * Valida y registra la producción diaria de huevos y maples de un lote.
     *
     * @param produccion Entidad {@link Produccion} a registrar.
     * @throws IllegalArgumentException Si los datos son inválidos, el lote no existe, la fecha es incoherente
     *                                  o ya existe un registro para esa fecha y lote.
     * @throws SQLException             Si ocurre un error de persistencia.
     */
    public void registrarProduccion(Produccion produccion) throws SQLException {
        if (produccion == null) {
            throw new IllegalArgumentException("La produccion no puede ser nula");
        }

        if (produccion.getNroLote() <= 0) {
            throw new IllegalArgumentException("El numero de lote debe ser mayor a 0");
        }

        LocalDate fecha = produccion.getFechaProduccion();
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de produccion es obligatoria");
        }

        Optional<Lote> loteOpcional = loteDAO.buscarPorNumero(produccion.getNroLote());
        if (loteOpcional.isEmpty()) {
            throw new IllegalArgumentException("El numero de lote debe existir");
        }

        Lote lote = loteOpcional.get();
        if (fecha.isBefore(lote.getFechaNacimiento())) {
            throw new IllegalArgumentException("La fecha no puede ser anterior al nacimiento del lote");
        }

        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha no puede ser futura");
        }

        if (produccion.getCantidadHuevos() < 0) {
            throw new IllegalArgumentException("La cantidad de huevos debe ser positiva");
        }

        if (esMapleInvalido(produccion.getMaplesExtra())
                || esMapleInvalido(produccion.getMaplesGrande())
                || esMapleInvalido(produccion.getMaplesJumbo())
                || esMapleInvalido(produccion.getMaplesMediano())
                || esMapleInvalido(produccion.getMaplesMedianito())
                || esMapleInvalido(produccion.getMaplesPrepostura())) {
            throw new IllegalArgumentException("Las cantidades de maples por tamaño no pueden ser nulas ni negativas");
        }

        BigDecimal sumaMaples = produccion.getMaplesJumbo()
                .add(produccion.getMaplesExtra())
                .add(produccion.getMaplesGrande())
                .add(produccion.getMaplesMediano())
                .add(produccion.getMaplesMedianito())
                .add(produccion.getMaplesPrepostura());

        if (produccion.getCantidadMaples() == null) {
            produccion.setCantidadMaples(BigDecimal.ZERO);
        }

        if (produccion.getCantidadMaples().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("La cantidad total de maples no puede ser negativa");
        }

        if (produccion.getCantidadMaples().compareTo(BigDecimal.ZERO) > 0
                && sumaMaples.compareTo(produccion.getCantidadMaples()) > 0) {
            throw new IllegalArgumentException("La suma de maples por tamaño supera la cantidad total de maples");
        }

        if (produccionDAO.buscarPorFechaYLote(fecha, produccion.getNroLote()).isPresent()) {
            throw new IllegalArgumentException("Ya existe una producción registrada para ese lote en la fecha indicada");
        }

        produccionDAO.insertarProduccion(produccion);
    }

    /**
     * Calcula el porcentaje de postura diaria de un lote en una fecha específica.
     * <p>
     * Fórmula: {@code (cantidadHuevos / cantGallinasActual) * 100}. Si no hay
     * producción registrada para esa fecha y lote, devuelve {@code 0.0}.
     * </p>
     *
     * @param nroLote Número del lote a evaluar.
     * @param fecha   Fecha de recolección.
     * @return Porcentaje de postura diaria (0.0 a 100.0+).
     * @throws IllegalArgumentException Si la fecha es nula, el lote no existe o la fecha es anterior al nacimiento.
     * @throws IllegalStateException    Si el lote no tiene gallinas activas.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public double calcularPorcentajePosturaDiaria(int nroLote, LocalDate fecha) throws SQLException {
        Lote lote = validarPrecondicionesPostura(nroLote, fecha);
        return calcularPosturaDiariaConLote(lote, fecha);
    }

    /**
     * Calcula el porcentaje de postura semanal promedio de un lote en los 7 días
     * que finalizan en {@code fechaFinSemana} (inclusive).
     * <p>
     * Fórmula: {@code (totalHuevosPeriodo / (cantGallinasActual * diasRegistrados)) * 100}.
     * </p>
     *
     * @param nroLote        Número del lote a evaluar.
     * @param fechaFinSemana Último día de la ventana semanal (inclusive).
     * @return Porcentaje de postura semanal promedio, o {@code 0.0} si no hay registros en la semana.
     * @throws IllegalArgumentException Si la fecha es nula, el lote no existe o la fecha es anterior al nacimiento.
     * @throws IllegalStateException    Si el lote no tiene gallinas activas.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public double calcularPorcentajePosturaSemanal(int nroLote, LocalDate fechaFinSemana) throws SQLException {
        Lote lote = validarPrecondicionesPostura(nroLote, fechaFinSemana);
        return calcularPosturaSemanalConLote(lote, fechaFinSemana);
    }

    /**
     * Evalúa la postura diaria real de un lote contra la postura ideal esperada
     * para su edad en semanas y su raza.
     *
     * @param nroLote Número del lote a evaluar.
     * @param fecha   Fecha de la producción a evaluar.
     * @return Evaluación con postura real, ideal, diferencia y estado.
     * @throws IllegalArgumentException Si la fecha es nula, el lote no existe, la raza es inválida o la fecha es anterior al nacimiento del lote.
     * @throws IllegalStateException    Si el lote no tiene gallinas activas.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public EvaluacionPostura evaluarPosturaDiaria(int nroLote, LocalDate fecha) throws SQLException {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula.");
        }

        Optional<Lote> loteOpcional = loteDAO.buscarPorNumero(nroLote);
        if (loteOpcional.isEmpty()) {
            throw new IllegalArgumentException("El número de lote debe existir.");
        }

        Lote lote = loteOpcional.get();
        if (lote.getCantGallinasActual() <= 0) {
            throw new IllegalStateException("El lote no tiene gallinas activas.");
        }

        if (fecha.isBefore(lote.getFechaNacimiento())) {
            throw new IllegalArgumentException("La fecha no puede ser anterior al nacimiento del lote.");
        }

        long semanasDeVida = ChronoUnit.WEEKS.between(lote.getFechaNacimiento(), fecha);
        BigDecimal posturaReal = BigDecimal.valueOf(calcularPorcentajePosturaDiaria(nroLote, fecha));
        BigDecimal posturaIdeal = obtenerPosturaIdealPorSemana(semanasDeVida, lote.getRaza());
        BigDecimal diferencia = posturaReal.subtract(posturaIdeal);
        EvaluacionPostura.EstadoPostura estado = clasificarEstadoPostura(semanasDeVida, diferencia.doubleValue());

        return new EvaluacionPostura(nroLote, semanasDeVida, posturaReal.doubleValue(), posturaIdeal.doubleValue(), diferencia.doubleValue(), estado);
    }

    /**
     * Evalúa la postura semanal real de un lote contra la postura ideal esperada
     * para su edad en semanas y su raza al final de la ventana evaluada.
     *
     * @param nroLote        Número del lote a evaluar.
     * @param fechaFinSemana Fecha final de la ventana semanal evaluada.
     * @return Evaluación con postura real, ideal, diferencia y estado.
     * @throws IllegalArgumentException Si la fecha es nula, el lote no existe, la raza es inválida o la fecha es anterior al nacimiento del lote.
     * @throws IllegalStateException    Si el lote no tiene gallinas activas.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public EvaluacionPostura evaluarPosturaSemanal(int nroLote, LocalDate fechaFinSemana) throws SQLException {
        if (fechaFinSemana == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula.");
        }

        Optional<Lote> loteOpcional = loteDAO.buscarPorNumero(nroLote);
        if (loteOpcional.isEmpty()) {
            throw new IllegalArgumentException("El número de lote debe existir.");
        }

        Lote lote = loteOpcional.get();
        if (lote.getCantGallinasActual() <= 0) {
            throw new IllegalStateException("El lote no tiene gallinas activas.");
        }

        if (fechaFinSemana.isBefore(lote.getFechaNacimiento())) {
            throw new IllegalArgumentException("La fecha no puede ser anterior al nacimiento del lote.");
        }

        long semanasDeVida = ChronoUnit.WEEKS.between(lote.getFechaNacimiento(), fechaFinSemana);
        BigDecimal posturaReal = BigDecimal.valueOf(calcularPorcentajePosturaSemanal(nroLote, fechaFinSemana));
        BigDecimal posturaIdeal = obtenerPosturaIdealPorSemana(semanasDeVida, lote.getRaza());
        BigDecimal diferencia = posturaReal.subtract(posturaIdeal);
        EvaluacionPostura.EstadoPostura estado = clasificarEstadoPostura(semanasDeVida, diferencia.doubleValue());

        return new EvaluacionPostura(nroLote, semanasDeVida, posturaReal.doubleValue(), posturaIdeal.doubleValue(), diferencia.doubleValue(), estado);
    }

    /**
     * Devuelve el porcentaje de postura ideal esperado según la edad del lote en semanas.
     * <p>
     * Mantiene la curva estándar Lohmann Brown por compatibilidad cuando no se indica raza.
     * </p>
     *
     * @param semanasDeVida Semanas de vida cumplidas por el lote.
     * @return Porcentaje de postura ideal esperado.
     */
    public double obtenerPosturaIdealPorSemana(long semanasDeVida) {
        return obtenerPosturaIdealPorSemana(semanasDeVida, "LOHMANN_BROWN").doubleValue();
    }

    /**
     * Devuelve el porcentaje de postura ideal esperado según la edad del lote en semanas y su raza.
     *
     * @param semanasDeVida Semanas de vida cumplidas por el lote.
     * @param raza          Raza del lote evaluado.
     * @return Porcentaje de postura ideal esperado.
     * @throws IllegalArgumentException Si la raza es nula, vacía o no está soportada.
     */
    public BigDecimal obtenerPosturaIdealPorSemana(long semanasDeVida, String raza) {
        if (raza == null || raza.trim().isEmpty()) {
            throw new IllegalArgumentException("La raza del lote es obligatoria.");
        }
        if ("LOHMANN_BROWN".equals(raza)) {
            return obtenerPosturaIdealLohmannBrown(semanasDeVida);
        }
        if ("RHODE_ISLAND_RED".equals(raza)) {
            return obtenerPosturaIdealRhodeIslandRed(semanasDeVida);
        }
        throw new IllegalArgumentException("La raza del lote no es válida: " + raza);
    }

    private BigDecimal obtenerPosturaIdealLohmannBrown(long semanasDeVida) {
        if (semanasDeVida < 18) {
            return BigDecimal.ZERO;
        }
        if (semanasDeVida <= 19) {
            return new BigDecimal("30.00");
        }
        if (semanasDeVida <= 21) {
            return new BigDecimal("75.00");
        }
        if (semanasDeVida <= 24) {
            return new BigDecimal("92.00");
        }
        if (semanasDeVida <= 35) {
            return new BigDecimal("95.00");
        }
        if (semanasDeVida <= 50) {
            return new BigDecimal("90.00");
        }
        if (semanasDeVida <= 65) {
            return new BigDecimal("84.00");
        }
        if (semanasDeVida <= 80) {
            return new BigDecimal("78.00");
        }
        return new BigDecimal("70.00");
    }

    private BigDecimal obtenerPosturaIdealRhodeIslandRed(long semanasDeVida) {
        if (semanasDeVida < 20) {
            return BigDecimal.ZERO;
        }
        if (semanasDeVida <= 22) {
            return new BigDecimal("35.00");
        }
        if (semanasDeVida <= 25) {
            return new BigDecimal("65.00");
        }
        if (semanasDeVida <= 36) {
            return new BigDecimal("80.00");
        }
        if (semanasDeVida <= 50) {
            return new BigDecimal("75.00");
        }
        if (semanasDeVida <= 65) {
            return new BigDecimal("70.00");
        }
        if (semanasDeVida <= 80) {
            return new BigDecimal("65.00");
        }
        return new BigDecimal("60.00");
    }

    /**
     * Obtiene la jornada histórica de mayor recolección de un lote.
     *
     * @param nroLote Número del lote.
     * @return Un {@link Optional} con la producción máxima del lote.
     * @throws IllegalArgumentException Si el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public Optional<Produccion> obtenerMayorProduccion(int nroLote) throws SQLException {
        validarExistenciaLote(nroLote);
        return produccionDAO.obtenerMayorProduccion(nroLote);
    }

    /**
     * Obtiene la jornada histórica de menor recolección de un lote.
     *
     * @param nroLote Número del lote.
     * @return Un {@link Optional} con la producción mínima del lote.
     * @throws IllegalArgumentException Si el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public Optional<Produccion> obtenerMenorProduccion(int nroLote) throws SQLException {
        validarExistenciaLote(nroLote);
        return produccionDAO.obtenerMenorProduccion(nroLote);
    }

    /**
     * Calcula la suma total de huevos recolectados de un lote en un rango de fechas inclusive.
     *
     * @param nroLote    Número del lote.
     * @param fechaDesde Fecha inicial (inclusive).
     * @param fechaHasta Fecha final (inclusive).
     * @return Total acumulado de huevos en el período.
     * @throws IllegalArgumentException Si las fechas son nulas, el rango es inválido o el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public int calcularTotalHuevosPeriodo(int nroLote, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        if (fechaDesde == null || fechaHasta == null) {
            throw new IllegalArgumentException("Las fechas del período son obligatorias");
        }

        if (fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final");
        }

        validarExistenciaLote(nroLote);

        List<Produccion> producciones = produccionDAO.listarPorLoteYRangoFechas(nroLote, fechaDesde, fechaHasta);
        int huevosTotales = 0;
        for (Produccion p : producciones) {
            huevosTotales += p.getCantidadHuevos();
        }

        return huevosTotales;
    }

    private double calcularPosturaDiariaConLote(Lote lote, LocalDate fecha) throws SQLException {
        Optional<Produccion> produccionOpcional = produccionDAO.buscarPorFechaYLote(fecha, lote.getNroLote());
        if (produccionOpcional.isEmpty()) {
            return 0.0;
        }

        return (produccionOpcional.get().getCantidadHuevos() * 100.0) / lote.getCantGallinasActual();
    }

    private double calcularPosturaSemanalConLote(Lote lote, LocalDate fechaFinSemana) throws SQLException {
        LocalDate fechaInicioSemana = fechaFinSemana.minusDays(6);
        List<Produccion> registros = produccionDAO.listarPorLoteYRangoFechas(lote.getNroLote(), fechaInicioSemana, fechaFinSemana);

        if (registros.isEmpty()) {
            return 0.0;
        }

        int totalHuevos = 0;
        for (Produccion p : registros) {
            totalHuevos += p.getCantidadHuevos();
        }

        return (totalHuevos * 100.0) / ((double) lote.getCantGallinasActual() * registros.size());
    }

    private EvaluacionPostura.EstadoPostura clasificarEstadoPostura(long semanasDeVida, double diferencia) {
        if (semanasDeVida < 18) {
            return EvaluacionPostura.EstadoPostura.SIN_POSTURA_ESPERADA;
        }
        if (diferencia >= -5.0) {
            return EvaluacionPostura.EstadoPostura.OPTIMO;
        }
        if (diferencia >= -12.0) {
            return EvaluacionPostura.EstadoPostura.ALERTA;
        }
        return EvaluacionPostura.EstadoPostura.CRITICO;
    }

    private boolean esMapleInvalido(BigDecimal cantidad) {
        return cantidad == null || cantidad.compareTo(BigDecimal.ZERO) < 0;
    }

    private void validarExistenciaLote(int nroLote) throws SQLException {
        if (loteDAO.buscarPorNumero(nroLote).isEmpty()) {
            throw new IllegalArgumentException("El número de lote debe existir.");
        }
    }

    private Lote validarPrecondicionesPostura(int nroLote, LocalDate fecha) throws SQLException {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula.");
        }

        Optional<Lote> loteOpcional = loteDAO.buscarPorNumero(nroLote);
        if (loteOpcional.isEmpty()) {
            throw new IllegalArgumentException("El número de lote debe existir.");
        }

        Lote lote = loteOpcional.get();
        if (lote.getCantGallinasActual() <= 0) {
            throw new IllegalStateException("El lote no tiene gallinas activas.");
        }

        if (fecha.isBefore(lote.getFechaNacimiento())) {
            throw new IllegalArgumentException("La fecha no puede ser anterior al nacimiento del lote.");
        }

        return lote;
    }
}