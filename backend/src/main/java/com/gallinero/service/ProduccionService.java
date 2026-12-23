package com.gallinero.service;

import com.gallinero.dto.ProduccionUpdateDTO;
import com.gallinero.factory.CurvaPosturaFactory;
import com.gallinero.strategy.CurvaPosturaStrategy;
import com.gallinero.strategy.EvaluadorPosturaContext;

import com.gallinero.model.EvaluacionPostura;
import com.gallinero.model.Lote;
import com.gallinero.model.Produccion;
import com.gallinero.observer.MonitorPosturaSujeto;
import com.gallinero.repository.LoteDAO;
import com.gallinero.repository.ProduccionDAO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Servicio de lógica de negocio para el registro y análisis de {@link Produccion}.
 * <p>
 * Valida la coherencia de las cargas diarias por lote (tanto de huevos totales
 * como de maples clasificados por tamaño), calcula los porcentajes de postura
 * diaria y semanal en función de la población activa de cada camada y evalúa
 * el rendimiento contra la curva esperada de cada raza delegando en los patrones
 * {@link CurvaPosturaFactory} y Strategy ({@link EvaluadorPosturaContext}).
 * </p>
 */
public class ProduccionService {

    private final LoteDAO loteDAO;
    private final ProduccionDAO produccionDAO;
    private final MonitorPosturaSujeto monitorPostura;

    /**
     * Construye el servicio inyectando sus dependencias de acceso a datos y un monitor de postura por defecto.
     *
     * @param loteDAO       Implementación de {@link LoteDAO} para consultar lotes y poblaciones.
     * @param produccionDAO Implementación de {@link ProduccionDAO} para persistir y consultar recolecciones.
     */
    public ProduccionService(LoteDAO loteDAO, ProduccionDAO produccionDAO) {
        this(loteDAO, produccionDAO, new MonitorPosturaSujeto());
    }

    /**
     * Construye el servicio inyectando sus dependencias de acceso a datos y el sujeto observable de monitoreo.
     *
     * @param loteDAO        Implementación de {@link LoteDAO} para consultar lotes y poblaciones.
     * @param produccionDAO  Implementación de {@link ProduccionDAO} para persistir y consultar recolecciones.
     * @param monitorPostura Sujeto observable que notificará alertas ante caídas de postura.
     */
    public ProduccionService(LoteDAO loteDAO, ProduccionDAO produccionDAO, MonitorPosturaSujeto monitorPostura) {
        this.loteDAO = Objects.requireNonNull(loteDAO, "loteDAO no puede ser nulo");
        this.produccionDAO = Objects.requireNonNull(produccionDAO, "produccionDAO no puede ser nulo");
        this.monitorPostura = Objects.requireNonNull(monitorPostura, "monitorPostura no puede ser nulo");
    }

    /**
     * Valida y registra la producción diaria de huevos y maples de un lote.
     *
     * @param idUsuario  Identificador del usuario propietario del lote.
     * @param produccion Entidad {@link Produccion} a registrar.
     * @throws IllegalArgumentException Si los datos son inválidos, el lote no existe, la fecha es incoherente
     *                                  o ya existe un registro para esa fecha y lote.
     * @throws SQLException             Si ocurre un error de persistencia.
     */
    public void registrarProduccion(int idUsuario, Produccion produccion) throws SQLException {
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

        Optional<Lote> loteOpcional = loteDAO.buscarPorNumero(idUsuario, produccion.getNroLote());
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

        if (produccion.getCantidadMaples() != null
                && produccion.getCantidadMaples().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("La cantidad total de maples no puede ser negativa");
        }

        validarYCalcularMaples(produccion);

        if (sumaMaples.compareTo(produccion.getCantidadMaples()) > 0) {
            throw new IllegalArgumentException("La suma de maples por tamaño supera la cantidad total de maples");
        }

        if (produccionDAO.buscarPorFechaYLote(idUsuario, fecha, produccion.getNroLote()).isPresent()) {
            throw new IllegalArgumentException("Ya existe una producción registrada para ese lote en la fecha indicada");
        }

        produccionDAO.insertarProduccion(idUsuario, produccion);
        if (lote.getCantGallinasActual() > 0) {
            EvaluacionPostura evaluacion = evaluarPosturaDiaria(idUsuario, produccion.getNroLote(), fecha);
            if (evaluacion.getEstado() == EvaluacionPostura.EstadoPostura.ALERTA || evaluacion.getEstado() == EvaluacionPostura.EstadoPostura.CRITICO) {
                monitorPostura.registrarAlertaPostura(evaluacion);
            }
        }
    }

    /**
     * Aplica una actualización parcial a un registro de producción existente.
     *
     * @param idUsuario      Identificador del usuario propietario del lote.
     * @param fechaProduccion Fecha del registro a modificar.
     * @param nroLote         Número del lote del registro a modificar.
     * @param dto             Campos a actualizar. Solo se aplican los valores no nulos.
     * @return La producción con los valores ya actualizados.
     * @throws IllegalArgumentException Si los identificadores son inválidos, el registro no existe o los datos finales no son válidos.
     * @throws SQLException             Si ocurre un error de persistencia.
     */
    public Produccion actualizarProduccion(int idUsuario, LocalDate fechaProduccion, int nroLote, ProduccionUpdateDTO dto) throws SQLException {
        if (fechaProduccion == null) {
            throw new IllegalArgumentException("La fecha de producción es obligatoria");
        }
        if (nroLote <= 0) {
            throw new IllegalArgumentException("El numero de lote debe ser mayor a 0");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de actualización de la producción son obligatorios");
        }

        Optional<Produccion> produccionOpcional = produccionDAO.buscarPorFechaYLote(idUsuario, fechaProduccion, nroLote);
        if (produccionOpcional.isEmpty()) {
            throw new IllegalArgumentException("No existe una producción registrada para ese lote en la fecha indicada");
        }

        Produccion produccion = produccionOpcional.get();
        if (dto.getCantidadHuevos() != null) {
            produccion.setCantidadHuevos(dto.getCantidadHuevos());
        }
        if (dto.getCantidadMaples() != null) {
            produccion.setCantidadMaples(dto.getCantidadMaples());
        }
        if (dto.getMaplesJumbo() != null) {
            produccion.setMaplesJumbo(dto.getMaplesJumbo());
        }
        if (dto.getMaplesExtra() != null) {
            produccion.setMaplesExtra(dto.getMaplesExtra());
        }
        if (dto.getMaplesGrande() != null) {
            produccion.setMaplesGrande(dto.getMaplesGrande());
        }
        if (dto.getMaplesMediano() != null) {
            produccion.setMaplesMediano(dto.getMaplesMediano());
        }
        if (dto.getMaplesMedianito() != null) {
            produccion.setMaplesMedianito(dto.getMaplesMedianito());
        }
        if (dto.getMaplesPrepostura() != null) {
            produccion.setMaplesPrepostura(dto.getMaplesPrepostura());
        }

        validarProduccionActualizada(idUsuario, produccion);
        produccionDAO.actualizar(idUsuario, produccion);
        return produccion;
    }

    /**
     * Devuelve el monitor de postura utilizado por el servicio para notificar alertas.
     *
     * @return Sujeto observable de monitoreo de postura.
     */
    public MonitorPosturaSujeto getMonitorPostura() {
        return monitorPostura;
    }

    /**
     * Calcula el porcentaje de postura diaria de un lote en una fecha específica.
     * <p>
     * Fórmula: {@code (cantidadHuevos / cantGallinasActual) * 100}. Si no hay
     * producción registrada para esa fecha y lote, devuelve {@code 0.0}.
     * </p>
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número del lote a evaluar.
     * @param fecha   Fecha de recolección.
     * @return Porcentaje de postura diaria (0.0 a 100.0+).
     * @throws IllegalArgumentException Si la fecha es nula, el lote no existe o la fecha es anterior al nacimiento.
     * @throws IllegalStateException    Si el lote no tiene gallinas activas.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public double calcularPorcentajePosturaDiaria(int idUsuario, int nroLote, LocalDate fecha) throws SQLException {
        Lote lote = validarPrecondicionesPostura(idUsuario, nroLote, fecha);
        return calcularPosturaDiariaConLote(idUsuario, lote, fecha);
    }

    /**
     * Calcula el porcentaje de postura semanal promedio de un lote en los 7 días
     * que finalizan en {@code fechaFinSemana} (inclusive).
     * <p>
     * Fórmula: {@code (totalHuevosPeriodo / (cantGallinasActual * diasRegistrados)) * 100}.
     * </p>
     *
     * @param idUsuario      Identificador del usuario propietario del lote.
     * @param nroLote        Número del lote a evaluar.
     * @param fechaFinSemana Último día de la ventana semanal (inclusive).
     * @return Porcentaje de postura semanal promedio, o {@code 0.0} si no hay registros en la semana.
     * @throws IllegalArgumentException Si la fecha es nula, el lote no existe o la fecha es anterior al nacimiento.
     * @throws IllegalStateException    Si el lote no tiene gallinas activas.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public double calcularPorcentajePosturaSemanal(int idUsuario, int nroLote, LocalDate fechaFinSemana) throws SQLException {
        Lote lote = validarPrecondicionesPostura(idUsuario, nroLote, fechaFinSemana);
        return calcularPosturaSemanalConLote(idUsuario, lote, fechaFinSemana);
    }

    /**
     * Evalúa la postura diaria real de un lote contra la postura ideal esperada
     * para su edad en semanas y su raza.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número del lote a evaluar.
     * @param fecha   Fecha de la producción a evaluar.
     * @return Evaluación con postura real, ideal, diferencia y estado.
     * @throws IllegalArgumentException Si la fecha es nula, el lote no existe, la raza es inválida o la fecha es anterior al nacimiento del lote.
     * @throws IllegalStateException    Si el lote no tiene gallinas activas.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public EvaluacionPostura evaluarPosturaDiaria(int idUsuario, int nroLote, LocalDate fecha) throws SQLException {
        Lote lote = validarPrecondicionesPostura(idUsuario, nroLote, fecha);

        long semanasDeVida = ChronoUnit.WEEKS.between(lote.getFechaNacimiento(), fecha);
        double posturaReal = calcularPorcentajePosturaDiaria(idUsuario, nroLote, fecha);
        CurvaPosturaStrategy strategy = CurvaPosturaFactory.obtenerEstrategia(lote.getRaza());
        EvaluadorPosturaContext contexto = new EvaluadorPosturaContext(strategy);
        return contexto.evaluarPorcentaje(nroLote, (int) semanasDeVida, posturaReal);
    }

    /**
     * Evalúa la postura semanal real de un lote contra la postura ideal esperada
     * para su edad en semanas y su raza al final de la ventana evaluada.
     *
     * @param idUsuario      Identificador del usuario propietario del lote.
     * @param nroLote        Número del lote a evaluar.
     * @param fechaFinSemana Fecha final de la ventana semanal evaluada.
     * @return Evaluación con postura real, ideal, diferencia y estado.
     * @throws IllegalArgumentException Si la fecha es nula, el lote no existe, la raza es inválida o la fecha es anterior al nacimiento del lote.
     * @throws IllegalStateException    Si el lote no tiene gallinas activas.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public EvaluacionPostura evaluarPosturaSemanal(int idUsuario, int nroLote, LocalDate fechaFinSemana) throws SQLException {
        Lote lote = validarPrecondicionesPostura(idUsuario, nroLote, fechaFinSemana);

        long semanasDeVida = ChronoUnit.WEEKS.between(lote.getFechaNacimiento(), fechaFinSemana);
        double posturaReal = calcularPorcentajePosturaSemanal(idUsuario, nroLote, fechaFinSemana);
        CurvaPosturaStrategy strategy = CurvaPosturaFactory.obtenerEstrategia(lote.getRaza());
        EvaluadorPosturaContext contexto = new EvaluadorPosturaContext(strategy);
        return contexto.evaluarPorcentaje(nroLote, (int) semanasDeVida, posturaReal);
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
     * Devuelve el porcentaje de postura ideal esperado según la edad del lote en semanas y su raza,
     * resolviendo la estrategia de curva correspondiente mediante {@link CurvaPosturaFactory}.
     *
     * @param semanasDeVida Semanas de vida cumplidas por el lote (debe ser mayor o igual a 0).
     * @param raza          Raza del lote evaluado (ej. {@code "LOHMANN_BROWN"} o {@code "RHODE_ISLAND_RED"}).
     * @return Porcentaje de postura ideal esperado.
     * @throws IllegalArgumentException Si {@code semanasDeVida} es negativo, o si la raza es nula, vacía o no está soportada.
     */
    public BigDecimal obtenerPosturaIdealPorSemana(long semanasDeVida, String raza) {
        if (semanasDeVida < 0) {
            throw new IllegalArgumentException("Las semanas de vida no pueden ser negativas.");
        }
        CurvaPosturaStrategy strategy = CurvaPosturaFactory.obtenerEstrategia(raza);
        EvaluadorPosturaContext contexto = new EvaluadorPosturaContext(strategy);
        return contexto.obtenerPorcentajeEsperado((int) semanasDeVida);
    }

    /**
     * Obtiene la jornada histórica de mayor recolección de un lote.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número del lote.
     * @return Un {@link Optional} con la producción máxima del lote.
     * @throws IllegalArgumentException Si el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public Optional<Produccion> obtenerMayorProduccion(int idUsuario, int nroLote) throws SQLException {
        validarExistenciaLote(idUsuario, nroLote);
        return produccionDAO.obtenerMayorProduccion(idUsuario, nroLote);
    }

    /**
     * Obtiene la jornada histórica de menor recolección de un lote.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número del lote.
     * @return Un {@link Optional} con la producción mínima del lote.
     * @throws IllegalArgumentException Si el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public Optional<Produccion> obtenerMenorProduccion(int idUsuario, int nroLote) throws SQLException {
        validarExistenciaLote(idUsuario, nroLote);
        return produccionDAO.obtenerMenorProduccion(idUsuario, nroLote);
    }

    /**
     * Calcula la suma total de huevos recolectados de un lote en un rango de fechas inclusive.
     *
     * @param idUsuario  Identificador del usuario propietario del lote.
     * @param nroLote    Número del lote.
     * @param fechaDesde Fecha inicial (inclusive).
     * @param fechaHasta Fecha final (inclusive).
     * @return Total acumulado de huevos en el período.
     * @throws IllegalArgumentException Si las fechas son nulas, el rango es inválido o el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public int calcularTotalHuevosPeriodo(int idUsuario, int nroLote, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        if (fechaDesde == null || fechaHasta == null) {
            throw new IllegalArgumentException("Las fechas del período son obligatorias");
        }

        if (fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final");
        }

        validarExistenciaLote(idUsuario, nroLote);

        List<Produccion> producciones = produccionDAO.listarPorLoteYRangoFechas(idUsuario, nroLote, fechaDesde, fechaHasta);
        int huevosTotales = 0;
        for (Produccion p : producciones) {
            huevosTotales += p.getCantidadHuevos();
        }

        return huevosTotales;
    }

    /**
     * Lista todos los registros históricos de producción ordenados por fecha descendente.
     *
     * @param idUsuario Identificador del usuario propietario de los registros.
     * @return Lista completa de jornadas registradas.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<Produccion> listarTodas(int idUsuario) throws SQLException {
        return produccionDAO.listarTodas(idUsuario);
    }

    /**
     * Lista los registros de producción correspondientes a un lote específico.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote Número del lote a consultar.
     * @return Lista de producciones del lote ordenadas por fecha descendente.
     * @throws IllegalArgumentException Si el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<Produccion> listarPorLote(int idUsuario, int nroLote) throws SQLException {
        validarExistenciaLote(idUsuario, nroLote);
        return produccionDAO.listarPorLote(idUsuario, nroLote);
    }

    /**
     * Lista los registros de producción comprendidos en un rango de fechas inclusive.
     *
     * @param idUsuario  Identificador del usuario propietario de los registros.
     * @param fechaDesde Fecha inicial del período (inclusive).
     * @param fechaHasta Fecha final del período (inclusive).
     * @return Lista de registros dentro del rango ordenados cronológicamente.
     * @throws IllegalArgumentException Si alguna fecha es nula o la inicial es posterior a la final.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<Produccion> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        if (fechaDesde == null || fechaHasta == null) {
            throw new IllegalArgumentException("Las fechas del período son obligatorias");
        }
        if (fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final");
        }
        return produccionDAO.listarPorRangoFechas(idUsuario, fechaDesde, fechaHasta);
    }

    /**
     * Lista los registros de producción de un lote dentro de un rango de fechas inclusive.
     *
     * @param idUsuario  Identificador del usuario propietario del lote.
     * @param nroLote    Número del lote a consultar.
     * @param fechaDesde Fecha inicial del período (inclusive).
     * @param fechaHasta Fecha final del período (inclusive).
     * @return Lista de registros del lote dentro del rango ordenados cronológicamente.
     * @throws IllegalArgumentException Si alguna fecha es nula, el rango es inválido o el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public List<Produccion> listarPorLoteYRangoFechas(int idUsuario, int nroLote, LocalDate fechaDesde, LocalDate fechaHasta)
            throws SQLException {
        if (fechaDesde == null || fechaHasta == null) {
            throw new IllegalArgumentException("Las fechas del período son obligatorias");
        }
        if (fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final");
        }
        validarExistenciaLote(idUsuario, nroLote);
        return produccionDAO.listarPorLoteYRangoFechas(idUsuario, nroLote, fechaDesde, fechaHasta);
    }

    /**
     * Busca el registro de producción correspondiente a una fecha y un lote específicos.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param fecha   Fecha de recolección a consultar.
     * @param nroLote Número del lote.
     * @return Un {@link Optional} con la producción del día para el lote, o vacío si no existe.
     * @throws IllegalArgumentException Si la fecha es nula o el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar la base de datos.
     */
    public Optional<Produccion> buscarPorFechaYLote(int idUsuario, LocalDate fecha, int nroLote) throws SQLException {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria");
        }
        validarExistenciaLote(idUsuario, nroLote);
        return produccionDAO.buscarPorFechaYLote(idUsuario, fecha, nroLote);
    }

    /**
     * Construye la serie de postura real e ideal para un lote.
     * Cuando existen registros de producción, devuelve un punto por cada fecha registrada
     * con el porcentaje real, el ideal según la raza y la diferencia. Cuando no existen
     * registros, devuelve puntos semanales con la curva ideal desde la semana 0 hasta la
     * edad actual del lote para permitir visualizar la referencia esperada.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param nroLote   Número del lote a consultar.
     * @return Lista de puntos de la curva de postura ordenados cronológicamente.
     * @throws IllegalArgumentException Si el lote no existe.
     * @throws SQLException             Si ocurre un error al consultar los datos.
     */
    public List<com.gallinero.dto.PuntoCurvaPosturaDTO> obtenerCurvaPostura(int idUsuario, int nroLote) throws SQLException {
        Optional<Lote> loteOpcional = loteDAO.buscarPorNumero(idUsuario, nroLote);
        if (loteOpcional.isEmpty()) {
            throw new IllegalArgumentException("El número de lote debe existir.");
        }

        Lote lote = loteOpcional.get();
        CurvaPosturaStrategy strategy = CurvaPosturaFactory.obtenerEstrategia(lote.getRaza());
        EvaluadorPosturaContext contexto = new EvaluadorPosturaContext(strategy);
        List<Produccion> registros = produccionDAO.listarPorLote(idUsuario, nroLote);
        List<com.gallinero.dto.PuntoCurvaPosturaDTO> puntos = new ArrayList<com.gallinero.dto.PuntoCurvaPosturaDTO>();

        if (registros.isEmpty()) {
            LocalDate fechaReferencia = LocalDate.now();
            if (fechaReferencia.isBefore(lote.getFechaNacimiento())) {
                fechaReferencia = lote.getFechaNacimiento();
            }
            int semanaActual = (int) ChronoUnit.WEEKS.between(lote.getFechaNacimiento(), fechaReferencia);
            if (semanaActual > 100) {
                semanaActual = 100;
            }
            int semana = 0;
            while (semana <= semanaActual) {
                BigDecimal ideal = contexto.obtenerPorcentajeEsperado(semana);
                puntos.add(new com.gallinero.dto.PuntoCurvaPosturaDTO(null, semana, null, ideal.doubleValue(), null, "SIN_DATOS_REALES"));
                semana++;
            }
            return puntos;
        }

        List<Produccion> ordenados = new ArrayList<Produccion>(registros);
        ordenarProduccionesPorFechaAsc(ordenados);

        for (Produccion produccion : ordenados) {
            int semanaVida = (int) ChronoUnit.WEEKS.between(lote.getFechaNacimiento(), produccion.getFechaProduccion());
            if (semanaVida < 0) {
                semanaVida = 0;
            }
            BigDecimal ideal = contexto.obtenerPorcentajeEsperado(semanaVida);
            Double posturaReal = null;
            Double diferencia = null;
            String estado = "SIN_DATOS_REALES";
            if (lote.getCantGallinasActual() > 0) {
                double real = (produccion.getCantidadHuevos() * 100.0) / lote.getCantGallinasActual();
                posturaReal = Double.valueOf(real);
                diferencia = Double.valueOf(real - ideal.doubleValue());
                estado = clasificarEstado(ideal, real);
            }
            puntos.add(new com.gallinero.dto.PuntoCurvaPosturaDTO(
                    produccion.getFechaProduccion(),
                    semanaVida,
                    posturaReal,
                    ideal.doubleValue(),
                    diferencia,
                    estado
            ));
        }

        return puntos;
    }

    private void ordenarProduccionesPorFechaAsc(List<Produccion> producciones) {
        int i = 0;
        while (i < producciones.size()) {
            int j = i + 1;
            while (j < producciones.size()) {
                LocalDate fechaI = producciones.get(i).getFechaProduccion();
                LocalDate fechaJ = producciones.get(j).getFechaProduccion();
                if (fechaI != null && fechaJ != null && fechaI.isAfter(fechaJ)) {
                    Produccion temporal = producciones.get(i);
                    producciones.set(i, producciones.get(j));
                    producciones.set(j, temporal);
                }
                j++;
            }
            i++;
        }
    }

    private String clasificarEstado(BigDecimal posturaIdeal, double posturaReal) {
        if (posturaIdeal.compareTo(BigDecimal.ZERO) <= 0) {
            return "SIN_POSTURA_ESPERADA";
        }
        BigDecimal diferencia = BigDecimal.valueOf(posturaReal).subtract(posturaIdeal);
        if (diferencia.compareTo(new BigDecimal("-5.00")) >= 0) {
            return "OPTIMO";
        }
        if (diferencia.compareTo(new BigDecimal("-12.00")) >= 0) {
            return "ALERTA";
        }
        return "CRITICO";
    }

    private double calcularPosturaDiariaConLote(int idUsuario, Lote lote, LocalDate fecha) throws SQLException {
        Optional<Produccion> produccionOpcional = produccionDAO.buscarPorFechaYLote(idUsuario, fecha, lote.getNroLote());
        if (produccionOpcional.isEmpty()) {
            return 0.0;
        }

        return (produccionOpcional.get().getCantidadHuevos() * 100.0) / lote.getCantGallinasActual();
    }

    private double calcularPosturaSemanalConLote(int idUsuario, Lote lote, LocalDate fechaFinSemana) throws SQLException {
        LocalDate fechaInicioSemana = fechaFinSemana.minusDays(6);
        List<Produccion> registros = produccionDAO.listarPorLoteYRangoFechas(idUsuario, lote.getNroLote(), fechaInicioSemana, fechaFinSemana);

        if (registros.isEmpty()) {
            return 0.0;
        }

        int totalHuevos = 0;
        for (Produccion p : registros) {
            totalHuevos += p.getCantidadHuevos();
        }

        return (totalHuevos * 100.0) / ((double) lote.getCantGallinasActual() * registros.size());
    }

    private boolean esMapleInvalido(BigDecimal cantidad) {
        return cantidad == null || cantidad.compareTo(BigDecimal.ZERO) < 0;
    }

    private void validarProduccionActualizada(int idUsuario, Produccion produccion) throws SQLException {
        if (produccion.getFechaProduccion() == null) {
            throw new IllegalArgumentException("La fecha de produccion es obligatoria");
        }
        if (produccion.getNroLote() <= 0) {
            throw new IllegalArgumentException("El numero de lote debe ser mayor a 0");
        }

        Optional<Lote> loteOpcional = loteDAO.buscarPorNumero(idUsuario, produccion.getNroLote());
        if (loteOpcional.isEmpty()) {
            throw new IllegalArgumentException("El numero de lote debe existir");
        }

        Lote lote = loteOpcional.get();
        if (produccion.getFechaProduccion().isBefore(lote.getFechaNacimiento())) {
            throw new IllegalArgumentException("La fecha no puede ser anterior al nacimiento del lote");
        }
        if (produccion.getFechaProduccion().isAfter(LocalDate.now())) {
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

        if (produccion.getCantidadMaples() != null
                && produccion.getCantidadMaples().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("La cantidad total de maples no puede ser negativa");
        }

        validarYCalcularMaples(produccion);

        BigDecimal sumaMaples = produccion.getMaplesJumbo()
                .add(produccion.getMaplesExtra())
                .add(produccion.getMaplesGrande())
                .add(produccion.getMaplesMediano())
                .add(produccion.getMaplesMedianito())
                .add(produccion.getMaplesPrepostura());
        if (sumaMaples.compareTo(produccion.getCantidadMaples()) > 0) {
            throw new IllegalArgumentException("La suma de maples por tamaño supera la cantidad total de maples");
        }
    }

    private void validarYCalcularMaples(Produccion produccion) {
        BigDecimal maplesEsperados = new BigDecimal(produccion.getCantidadHuevos())
                .divide(new BigDecimal("30"), 2, RoundingMode.HALF_UP);

        if (produccion.getCantidadMaples() == null
                || produccion.getCantidadMaples().compareTo(BigDecimal.ZERO) == 0) {
            produccion.setCantidadMaples(maplesEsperados);
        } else if (produccion.getCantidadMaples().compareTo(maplesEsperados) != 0) {
            throw new IllegalArgumentException("La cantidad de maples (" + produccion.getCantidadMaples()
                    + ") no coincide con los huevos recolectados (" + produccion.getCantidadHuevos()
                    + " / 30 = " + maplesEsperados + ")");
        }
    }

    private void validarExistenciaLote(int idUsuario, int nroLote) throws SQLException {
        if (loteDAO.buscarPorNumero(idUsuario, nroLote).isEmpty()) {
            throw new IllegalArgumentException("El número de lote debe existir.");
        }
    }

    private Lote validarPrecondicionesPostura(int idUsuario, int nroLote, LocalDate fecha) throws SQLException {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula.");
        }

        Optional<Lote> loteOpcional = loteDAO.buscarPorNumero(idUsuario, nroLote);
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