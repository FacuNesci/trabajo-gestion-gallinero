package com.gallinero.service;

import com.gallinero.model.Lote;
import com.gallinero.model.Produccion;
import com.gallinero.repository.LoteDAO;
import com.gallinero.repository.ProduccionDAO;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Servicio de lógica de negocio para el registro y análisis de {@link Produccion}.
 * <p>
 * Valida la coherencia de las cargas diarias por lote (tanto de huevos totales
 * como de maples clasificados por tamaño), calcula los porcentajes de postura
 * diaria y semanal en función de la población activa de cada camada y expone
 * consultas de totales y récords históricos.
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
        if (produccion == null) throw new IllegalArgumentException("La produccion no puede ser nula");

        if (produccion.getNroLote() <= 0) throw new IllegalArgumentException("El numero de lote debe ser mayor a 0");

        LocalDate fecha = produccion.getFechaProduccion();
        if (fecha == null) throw new IllegalArgumentException("La fecha de produccion es obligatoria");

        Optional<Lote> loteOpcional = loteDAO.buscarPorNumero(produccion.getNroLote());
        if (loteOpcional.isEmpty()) throw new IllegalArgumentException("El numero de lote debe existir");

        Lote lote = loteOpcional.get();
        if (fecha.isBefore(lote.getFechaNacimiento())) {
            throw new IllegalArgumentException("La fecha no puede ser anterior al nacimiento del lote");
        }

        if (fecha.isAfter(LocalDate.now())) throw new IllegalArgumentException("La fecha no puede ser futura");

        if (produccion.getCantidadHuevos() < 0) throw new IllegalArgumentException("La cantidad de huevos debe ser positiva");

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

        if (produccion.getCantidadMaples() == null) produccion.setCantidadMaples(BigDecimal.ZERO);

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
     * @throws IllegalArgumentException Si la fecha es nula o el lote no existe.
     * @throws IllegalStateException    Si el lote no tiene gallinas activas.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public double calcularPorcentajePosturaDiaria(int nroLote, LocalDate fecha) throws SQLException {
        Lote lote = validarPrecondicionesPostura(nroLote, fecha);

        Optional<Produccion> produccionOpcional = produccionDAO.buscarPorFechaYLote(fecha, nroLote);
        if (produccionOpcional.isEmpty()) return 0.0;

        return (produccionOpcional.get().getCantidadHuevos() * 100.0) / lote.getCantGallinasActual();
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
     * @throws IllegalArgumentException Si la fecha es nula o el lote no existe.
     * @throws IllegalStateException    Si el lote no tiene gallinas activas.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public double calcularPorcentajePosturaSemanal(int nroLote, LocalDate fechaFinSemana) throws SQLException {
        Lote lote = validarPrecondicionesPostura(nroLote, fechaFinSemana);

        LocalDate fechaInicioSemana = fechaFinSemana.minusDays(6);
        List<Produccion> registros = produccionDAO.listarPorLoteYRangoFechas(nroLote, fechaInicioSemana, fechaFinSemana);

        if (registros.isEmpty()) return 0.0;

        int totalHuevos = 0;
        for (Produccion p : registros) {
            totalHuevos += p.getCantidadHuevos();
        }

        return (totalHuevos * 100.0) / ((double) lote.getCantGallinasActual() * registros.size());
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

        return lote;
    }
}