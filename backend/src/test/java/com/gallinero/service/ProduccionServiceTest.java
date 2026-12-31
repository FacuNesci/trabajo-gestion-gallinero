package com.gallinero.service;

import com.gallinero.dto.ProduccionUpdateDTO;
import com.gallinero.dto.PuntoCurvaPosturaDTO;
import com.gallinero.model.EvaluacionPostura;
import com.gallinero.model.Lote;
import com.gallinero.model.Produccion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProduccionServiceTest {

    private LoteDAOStub loteDAOStub;
    private ProduccionDAOStub produccionDAOStub;
    private ProduccionService produccionService;

    @BeforeEach
    public void setUp() {
        loteDAOStub = new LoteDAOStub();
        produccionDAOStub = new ProduccionDAOStub();
        produccionService = new ProduccionService(loteDAOStub, produccionDAOStub);

        Lote lote = new Lote(1, LocalDate.of(2025, 1, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, lote);
    }

    @Test
    public void registrarProduccionValidaGuardaRegistro() throws SQLException {
        Produccion produccion = crearProduccion(LocalDate.of(2026, 1, 10), 1, 90, "3.00");

        produccionService.registrarProduccion(1, produccion);

        Optional<Produccion> guardada = produccionDAOStub.buscarPorFechaYLote(1, LocalDate.of(2026, 1, 10), 1);
        assertTrue(guardada.isPresent());
        assertEquals(90, guardada.get().getCantidadHuevos());
        assertEquals(1, guardada.get().getNroLote());
    }

    @Test
    public void registrarProduccionNulaLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.registrarProduccion(1, null);
            }
        });
        assertEquals("La produccion no puede ser nula", excepcion.getMessage());
    }

    @Test
    public void registrarProduccionConNroLoteInvalidoLanzaExcepcion() {
        Produccion produccion = crearProduccion(LocalDate.of(2026, 1, 10), 0, 90, "3.00");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.registrarProduccion(1, produccion);
            }
        });
        assertEquals("El numero de lote debe ser mayor a 0", excepcion.getMessage());
    }

    @Test
    public void registrarProduccionConLoteInexistenteLanzaExcepcion() {
        Produccion produccion = crearProduccion(LocalDate.of(2026, 1, 10), 99, 90, "3.00");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.registrarProduccion(1, produccion);
            }
        });
        assertEquals("El numero de lote debe existir", excepcion.getMessage());
    }

    @Test
    public void registrarProduccionConFechaNulaLanzaExcepcion() {
        Produccion produccion = crearProduccion(null, 1, 90, "3.00");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.registrarProduccion(1, produccion);
            }
        });
        assertEquals("La fecha de produccion es obligatoria", excepcion.getMessage());
    }

    @Test
    public void registrarProduccionConFechaAnteriorAlNacimientoLanzaExcepcion() {
        Produccion produccion = crearProduccion(LocalDate.of(2024, 12, 31), 1, 90, "3.00");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.registrarProduccion(1, produccion);
            }
        });
        assertEquals("La fecha no puede ser anterior al nacimiento del lote", excepcion.getMessage());
    }

    @Test
    public void registrarProduccionConFechaFuturaLanzaExcepcion() {
        Produccion produccion = crearProduccion(LocalDate.now().plusDays(1), 1, 90, "3.00");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.registrarProduccion(1, produccion);
            }
        });
        assertEquals("La fecha no puede ser futura", excepcion.getMessage());
    }

    @Test
    public void registrarProduccionConHuevosPorTamanoNegativosLanzaExcepcion() {
        Produccion produccion = crearProduccion(LocalDate.of(2026, 1, 10), 1, -1, "0.00");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.registrarProduccion(1, produccion);
            }
        });
        assertEquals("Las cantidades de huevos por tamaño no pueden ser negativas", excepcion.getMessage());
    }

    @Test
    public void registrarProduccionCalculaTotalesDesdeHuevosPorTamano() throws SQLException {
        Produccion produccion = new Produccion(
                LocalDate.of(2026, 1, 10),
                1,
                new BigDecimal("999.00"),
                999,
                60,
                150,
                180,
                120,
                60,
                30
        );

        produccionService.registrarProduccion(1, produccion);

        Optional<Produccion> guardada = produccionDAOStub.buscarPorFechaYLote(1, LocalDate.of(2026, 1, 10), 1);
        assertTrue(guardada.isPresent());
        assertEquals(600, guardada.get().getCantidadHuevos());
        assertEquals(0, new BigDecimal("20.00").compareTo(guardada.get().getCantidadMaples()));
        assertEquals(60, guardada.get().getHuevosJumbo());
        assertEquals(150, guardada.get().getHuevosExtra());
        assertEquals(180, guardada.get().getHuevosGrande());
        assertEquals(120, guardada.get().getHuevosMediano());
        assertEquals(60, guardada.get().getHuevosMedianito());
        assertEquals(30, guardada.get().getHuevosPrepostura());
    }

    @Test
    public void registrarProduccionConHuevosPorTamanoNegativosEnUnCampoEspecificoLanzaExcepcion() {
        Produccion produccion = new Produccion(
                LocalDate.of(2026, 1, 10),
                1,
                new BigDecimal("3.00"),
                90,
                0,
                -1,
                90,
                0,
                0,
                0
        );

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.registrarProduccion(1, produccion);
            }
        });
        assertEquals("Las cantidades de huevos por tamaño no pueden ser negativas", excepcion.getMessage());
    }

    @Test
    public void registrarProduccionConTodosLosTamanoVaciosCalculaCero() throws SQLException {
        Produccion produccion = new Produccion(
                LocalDate.of(2026, 1, 10),
                1,
                new BigDecimal("999.00"),
                999,
                0,
                0,
                0,
                0,
                0,
                0
        );

        produccionService.registrarProduccion(1, produccion);

        Optional<Produccion> guardada = produccionDAOStub.buscarPorFechaYLote(1, LocalDate.of(2026, 1, 10), 1);
        assertTrue(guardada.isPresent());
        assertEquals(0, guardada.get().getCantidadHuevos());
        assertEquals(0, BigDecimal.ZERO.compareTo(guardada.get().getCantidadMaples()));
    }

    @Test
    public void registrarProduccionCalculaMaplesConRedondeoHaciaArriba() throws SQLException {
        Produccion produccion = new Produccion(
                LocalDate.of(2026, 1, 10),
                1,
                BigDecimal.ZERO,
                0,
                100,
                0,
                0,
                0,
                0,
                0
        );

        produccionService.registrarProduccion(1, produccion);

        Optional<Produccion> guardada = produccionDAOStub.buscarPorFechaYLote(1, LocalDate.of(2026, 1, 10), 1);
        assertTrue(guardada.isPresent());
        assertEquals(100, guardada.get().getCantidadHuevos());
        assertEquals(0, new BigDecimal("3.33").compareTo(guardada.get().getCantidadMaples()));
    }

    @Test
    public void actualizarProduccionRecalculaTotalesDesdeHuevosPorTamano() throws SQLException {
        LocalDate fecha = LocalDate.of(2026, 1, 10);
        produccionDAOStub.agregarProduccion(1, crearProduccion(fecha, 1, 90, "3.00"));
        ProduccionUpdateDTO dto = new ProduccionUpdateDTO();
        dto.setHuevosJumbo(30);

        Produccion actualizada = produccionService.actualizarProduccion(1, fecha, 1, dto);

        assertEquals(30, actualizada.getHuevosJumbo());
        assertEquals(90, actualizada.getHuevosGrande());
        assertEquals(120, actualizada.getCantidadHuevos());
        assertEquals(0, new BigDecimal("4.00").compareTo(actualizada.getCantidadMaples()));
    }

    @Test
    public void actualizarProduccionConHuevosPorTamanoNegativosLanzaExcepcion() throws SQLException {
        LocalDate fecha = LocalDate.of(2026, 1, 10);
        produccionDAOStub.agregarProduccion(1, crearProduccion(fecha, 1, 90, "3.00"));
        ProduccionUpdateDTO dto = new ProduccionUpdateDTO();
        dto.setHuevosExtra(-5);

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.actualizarProduccion(1, fecha, 1, dto);
            }
        });
        assertEquals("Las cantidades de huevos por tamaño no pueden ser negativas", excepcion.getMessage());
    }

    @Test
    public void registrarProduccionDuplicadaParaMismaFechaYLoteLanzaExcepcion() throws SQLException {
        Produccion produccion = crearProduccion(LocalDate.of(2026, 1, 10), 1, 90, "3.00");
        produccionService.registrarProduccion(1, produccion);

        Produccion duplicada = crearProduccion(LocalDate.of(2026, 1, 10), 1, 90, "3.00");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.registrarProduccion(1, duplicada);
            }
        });
        assertEquals("Ya existe una producción registrada para ese lote en la fecha indicada", excepcion.getMessage());
    }

    @Test
    public void calcularPorcentajePosturaDiariaCalculaConDecimales() throws SQLException {
        Lote lote = new Lote(2, LocalDate.of(2025, 1, 1), 100, 80, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, lote);
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 10), 2, 75, "2.50"));

        double porcentaje = produccionService.calcularPorcentajePosturaDiaria(1, 2, LocalDate.of(2026, 1, 10));

        assertEquals(93.75, porcentaje, 0.0001);
    }

    @Test
    public void calcularPorcentajePosturaDiariaSinCargaDevuelveCero() throws SQLException {
        double porcentaje = produccionService.calcularPorcentajePosturaDiaria(1, 1, LocalDate.of(2026, 1, 10));

        assertEquals(0.0, porcentaje, 0.0001);
    }

    @Test
    public void calcularPorcentajePosturaDiariaLoteInexistenteLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.calcularPorcentajePosturaDiaria(1, 99, LocalDate.of(2026, 1, 10));
            }
        });
        assertEquals("El número de lote debe existir.", excepcion.getMessage());
    }

    @Test
    public void calcularPorcentajePosturaDiariaLoteSinGallinasLanzaExcepcion() {
        Lote loteSinGallinas = new Lote(3, LocalDate.of(2025, 1, 1), 100, 0, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, loteSinGallinas);

        IllegalStateException excepcion = assertThrows(IllegalStateException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.calcularPorcentajePosturaDiaria(1, 3, LocalDate.of(2026, 1, 10));
            }
        });
        assertEquals("El lote no tiene gallinas activas.", excepcion.getMessage());
    }

    @Test
    public void calcularPorcentajePosturaSemanalCalculaVentanaDeSieteDias() throws SQLException {
        Lote lote = new Lote(4, LocalDate.of(2025, 1, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, lote);

        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 10), 4, 80, "2.67"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 9), 4, 90, "3.00"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 8), 4, 100, "3.33"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 4), 4, 10, "0.33"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 3), 4, 999, "33.30"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 11), 4, 999, "33.30"));

        double porcentaje = produccionService.calcularPorcentajePosturaSemanal(1, 4, LocalDate.of(2026, 1, 10));

        assertEquals(70.0, porcentaje, 0.0001);
    }

    @Test
    public void calcularPorcentajePosturaSemanalSinRegistrosDevuelveCero() throws SQLException {
        double porcentaje = produccionService.calcularPorcentajePosturaSemanal(1, 1, LocalDate.of(2026, 1, 10));

        assertEquals(0.0, porcentaje, 0.0001);
    }

    @Test
    public void calcularPorcentajePosturaSemanalLoteInexistenteLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.calcularPorcentajePosturaSemanal(1, 99, LocalDate.of(2026, 1, 10));
            }
        });
        assertEquals("El número de lote debe existir.", excepcion.getMessage());
    }

    @Test
    public void calcularPorcentajePosturaSemanalLoteSinGallinasLanzaExcepcion() {
        Lote loteSinGallinas = new Lote(5, LocalDate.of(2025, 1, 1), 100, 0, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, loteSinGallinas);

        IllegalStateException excepcion = assertThrows(IllegalStateException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.calcularPorcentajePosturaSemanal(1, 5, LocalDate.of(2026, 1, 10));
            }
        });
        assertEquals("El lote no tiene gallinas activas.", excepcion.getMessage());
    }

    @Test
    public void obtenerMayorYMenorProduccionNoMezclaLotes() throws SQLException {
        Lote lote2 = new Lote(2, LocalDate.of(2025, 1, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, lote2);

        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 1), 1, 50, "1.67"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 2), 1, 90, "3.00"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 3), 1, 70, "2.33"));

        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 1), 2, 10, "0.33"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 2), 2, 200, "6.67"));

        Optional<Produccion> mayorLote1 = produccionService.obtenerMayorProduccion(1, 1);
        Optional<Produccion> menorLote1 = produccionService.obtenerMenorProduccion(1, 1);

        assertTrue(mayorLote1.isPresent());
        assertTrue(menorLote1.isPresent());
        assertEquals(90, mayorLote1.get().getCantidadHuevos());
        assertEquals(LocalDate.of(2026, 1, 2), mayorLote1.get().getFechaProduccion());
        assertEquals(50, menorLote1.get().getCantidadHuevos());
        assertEquals(LocalDate.of(2026, 1, 1), menorLote1.get().getFechaProduccion());
    }

    @Test
    public void calcularTotalHuevosPeriodoNoMezclaLotesYRespetaRango() throws SQLException {
        Lote lote2 = new Lote(2, LocalDate.of(2025, 1, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, lote2);

        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 1), 1, 10, "0.33"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 2), 1, 20, "0.67"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 3), 1, 30, "1.00"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 4), 1, 40, "1.33"));

        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 2), 2, 999, "33.30"));

        int total = produccionService.calcularTotalHuevosPeriodo(1, 1, LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 4));

        assertEquals(90, total);
    }

    @Test
    public void evaluarPosturaDiariaLoteMenorA18SemanasUsaIdealFijoYDevuelveCritico() throws SQLException {
        Lote loteJoven = new Lote(10, LocalDate.of(2026, 1, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, loteJoven);
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 4, 1), 10, 20, "0.67"));

        EvaluacionPostura evaluacion = produccionService.evaluarPosturaDiaria(1, 10, LocalDate.of(2026, 4, 1));

        assertEquals(12, evaluacion.getSemanasDeVida());
        assertEquals(20.0, evaluacion.getPosturaReal(), 0.0001);
        assertEquals(92.0, evaluacion.getPosturaIdeal(), 0.0001);
        assertEquals(-72.0, evaluacion.getDiferencia(), 0.0001);
        assertEquals(EvaluacionPostura.EstadoPostura.CRITICO, evaluacion.getEstado());
    }

    @Test
    public void evaluarPosturaDiariaEnCurvaDevuelveOptimo() throws SQLException {
        Lote lote = new Lote(11, LocalDate.of(2025, 7, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, lote);
        LocalDate fecha = LocalDate.of(2026, 1, 6);
        produccionDAOStub.agregarProduccion(1, crearProduccion(fecha, 11, 95, "3.17"));

        EvaluacionPostura evaluacion = produccionService.evaluarPosturaDiaria(1, 11, fecha);

        assertEquals(27, evaluacion.getSemanasDeVida());
        assertEquals(95.0, evaluacion.getPosturaReal(), 0.0001);
        assertEquals(92.0, evaluacion.getPosturaIdeal(), 0.0001);
        assertEquals(3.0, evaluacion.getDiferencia(), 0.0001);
        assertEquals(EvaluacionPostura.EstadoPostura.OPTIMO, evaluacion.getEstado());
    }

    @Test
    public void evaluarPosturaDiariaDentroDeCincoPorcientoDevuelveOptimo() throws SQLException {
        Lote lote = new Lote(12, LocalDate.of(2025, 7, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, lote);
        LocalDate fecha = LocalDate.of(2026, 1, 6);
        produccionDAOStub.agregarProduccion(1, crearProduccion(fecha, 12, 90, "3.00"));

        EvaluacionPostura evaluacion = produccionService.evaluarPosturaDiaria(1, 12, fecha);

        assertEquals(92.0, evaluacion.getPosturaIdeal(), 0.0001);
        assertEquals(-2.0, evaluacion.getDiferencia(), 0.0001);
        assertEquals(EvaluacionPostura.EstadoPostura.OPTIMO, evaluacion.getEstado());
    }

    @Test
    public void evaluarPosturaDiariaEntreCincoYDoceDevuelveAlerta() throws SQLException {
        Lote lote = new Lote(13, LocalDate.of(2025, 7, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, lote);
        LocalDate fecha = LocalDate.of(2026, 1, 6);
        produccionDAOStub.agregarProduccion(1, crearProduccion(fecha, 13, 85, "2.83"));

        EvaluacionPostura evaluacion = produccionService.evaluarPosturaDiaria(1, 13, fecha);

        assertEquals(92.0, evaluacion.getPosturaIdeal(), 0.0001);
        assertEquals(-7.0, evaluacion.getDiferencia(), 0.0001);
        assertEquals(EvaluacionPostura.EstadoPostura.ALERTA, evaluacion.getEstado());
    }

    @Test
    public void evaluarPosturaDiariaConCaidaMayorADoceDevuelveCritico() throws SQLException {
        Lote lote = new Lote(14, LocalDate.of(2025, 7, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, lote);
        LocalDate fecha = LocalDate.of(2026, 1, 6);
        produccionDAOStub.agregarProduccion(1, crearProduccion(fecha, 14, 79, "2.63"));

        EvaluacionPostura evaluacion = produccionService.evaluarPosturaDiaria(1, 14, fecha);

        assertEquals(92.0, evaluacion.getPosturaIdeal(), 0.0001);
        assertEquals(-13.0, evaluacion.getDiferencia(), 0.0001);
        assertEquals(EvaluacionPostura.EstadoPostura.CRITICO, evaluacion.getEstado());
    }

    @Test
    public void evaluarPosturaSemanalCalculaContraIdealFijo() throws SQLException {
        Lote lote = new Lote(15, LocalDate.of(2025, 7, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, lote);
        LocalDate fechaFin = LocalDate.of(2026, 1, 6);

        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 6), 15, 90, "3.00"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 5), 15, 90, "3.00"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 4), 15, 90, "3.00"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 1, 3), 15, 90, "3.00"));

        EvaluacionPostura evaluacion = produccionService.evaluarPosturaSemanal(1, 15, fechaFin);

        assertEquals(27, evaluacion.getSemanasDeVida());
        assertEquals(90.0, evaluacion.getPosturaReal(), 0.0001);
        assertEquals(92.0, evaluacion.getPosturaIdeal(), 0.0001);
        assertEquals(-2.0, evaluacion.getDiferencia(), 0.0001);
        assertEquals(EvaluacionPostura.EstadoPostura.OPTIMO, evaluacion.getEstado());
    }

    @Test
    public void evaluarPosturaSemanalLoteMenorA18SemanasUsaIdealFijoYDevuelveCritico() throws SQLException {
        Lote loteJoven = new Lote(16, LocalDate.of(2026, 1, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, loteJoven);
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 4, 1), 16, 20, "0.67"));

        EvaluacionPostura evaluacion = produccionService.evaluarPosturaSemanal(1, 16, LocalDate.of(2026, 4, 1));

        assertEquals(EvaluacionPostura.EstadoPostura.CRITICO, evaluacion.getEstado());
        assertEquals(92.0, evaluacion.getPosturaIdeal(), 0.0001);
        assertEquals(-72.0, evaluacion.getDiferencia(), 0.0001);
    }

    @Test
    public void evaluarPosturaDiariaLoteInexistenteLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.evaluarPosturaDiaria(1, 999, LocalDate.of(2026, 1, 10));
            }
        });
        assertEquals("El número de lote debe existir.", excepcion.getMessage());
    }

    @Test
    public void evaluarPosturaSemanalConFechaAnteriorAlNacimientoLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.evaluarPosturaSemanal(1, 1, LocalDate.of(2024, 12, 31));
            }
        });
        assertEquals("La fecha no puede ser anterior al nacimiento del lote.", excepcion.getMessage());
    }

    @Test
    public void evaluarPosturaDiariaRhodeIslandRedUsaIdealFijo() throws SQLException {
        Lote lote = new Lote(20, LocalDate.of(2025, 7, 1), 100, 100, "RHODE_ISLAND_RED");
        loteDAOStub.agregarLote(1, lote);
        LocalDate fecha = LocalDate.of(2026, 1, 6);
        produccionDAOStub.agregarProduccion(1, crearProduccion(fecha, 20, 80, "2.67"));

        EvaluacionPostura evaluacion = produccionService.evaluarPosturaDiaria(1, 20, fecha);

        assertEquals(27, evaluacion.getSemanasDeVida());
        assertEquals(80.0, evaluacion.getPosturaReal(), 0.0001);
        assertEquals(92.0, evaluacion.getPosturaIdeal(), 0.0001);
        assertEquals(-12.0, evaluacion.getDiferencia(), 0.0001);
        assertEquals(EvaluacionPostura.EstadoPostura.ALERTA, evaluacion.getEstado());
    }

    @Test
    public void evaluarPosturaDiariaLohmannBrownUsaIdealFijo() throws SQLException {
        Lote lote = new Lote(21, LocalDate.of(2025, 7, 1), 100, 100, "LOHMANN_BROWN");
        loteDAOStub.agregarLote(1, lote);
        LocalDate fecha = LocalDate.of(2026, 1, 6);
        produccionDAOStub.agregarProduccion(1, crearProduccion(fecha, 21, 80, "2.67"));

        EvaluacionPostura evaluacion = produccionService.evaluarPosturaDiaria(1, 21, fecha);

        assertEquals(27, evaluacion.getSemanasDeVida());
        assertEquals(80.0, evaluacion.getPosturaReal(), 0.0001);
        assertEquals(92.0, evaluacion.getPosturaIdeal(), 0.0001);
        assertEquals(-12.0, evaluacion.getDiferencia(), 0.0001);
        assertEquals(EvaluacionPostura.EstadoPostura.ALERTA, evaluacion.getEstado());
    }

    @Test
    public void obtenerPosturaIdealPorSemanaDevuelveIdealFijoSinImportarRaza() {
        BigDecimal idealRhode = produccionService.obtenerPosturaIdealPorSemana(27, "RHODE_ISLAND_RED");
        BigDecimal idealLohmann = produccionService.obtenerPosturaIdealPorSemana(27, "LOHMANN_BROWN");

        assertEquals(new BigDecimal("92.00"), idealRhode);
        assertEquals(new BigDecimal("92.00"), idealLohmann);
    }

    @Test
    public void evaluarPosturaDiariaRhodeIslandSemanas18y19UsanIdealFijo() throws SQLException {
        Lote lote = new Lote(30, LocalDate.of(2026, 1, 1), 100, 100, "RHODE_ISLAND_RED");
        loteDAOStub.agregarLote(1, lote);
        LocalDate fechaSemana18 = LocalDate.of(2026, 5, 7);
        LocalDate fechaSemana19 = LocalDate.of(2026, 5, 14);
        produccionDAOStub.agregarProduccion(1, crearProduccion(fechaSemana18, 30, 10, "0.33"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(fechaSemana19, 30, 10, "0.33"));

        EvaluacionPostura evaluacion18 = produccionService.evaluarPosturaDiaria(1, 30, fechaSemana18);
        EvaluacionPostura evaluacion19 = produccionService.evaluarPosturaDiaria(1, 30, fechaSemana19);

        assertEquals(18, evaluacion18.getSemanasDeVida());
        assertEquals(92.0, evaluacion18.getPosturaIdeal(), 0.0001);
        assertEquals(EvaluacionPostura.EstadoPostura.CRITICO, evaluacion18.getEstado());
        assertEquals(19, evaluacion19.getSemanasDeVida());
        assertEquals(92.0, evaluacion19.getPosturaIdeal(), 0.0001);
        assertEquals(EvaluacionPostura.EstadoPostura.CRITICO, evaluacion19.getEstado());
    }

    @Test
    public void obtenerCurvaPosturaSinRegistrosDevuelveSoloCurvaIdeal() throws SQLException {
        List<PuntoCurvaPosturaDTO> curva = produccionService.obtenerCurvaPostura(1, 1);

        assertTrue(curva.size() > 1);
        PuntoCurvaPosturaDTO primero = curva.get(0);
        assertEquals(0, primero.getSemanaVida().intValue());
        assertNull(primero.getFechaProduccion());
        assertNull(primero.getPosturaReal());
        assertNull(primero.getDiferencia());
        assertEquals(92.0, primero.getPosturaIdeal(), 0.0001);
        assertEquals("SIN_DATOS_REALES", primero.getEstado());
        assertTrue(curva.get(curva.size() - 1).getSemanaVida() <= 100);

        boolean encontroSemana27 = false;
        for (int i = 0; i < curva.size(); i++) {
            PuntoCurvaPosturaDTO punto = curva.get(i);
            assertNull(punto.getPosturaReal());
            assertEquals(92.0, punto.getPosturaIdeal(), 0.0001);
            assertEquals("SIN_DATOS_REALES", punto.getEstado());
            if (punto.getSemanaVida() == 27) {
                encontroSemana27 = true;
            }
        }
        assertTrue(encontroSemana27);
    }

    @Test
    public void obtenerCurvaPosturaConRegistrosCalculaRealIdealYDiferenciaOrdenadosPorFecha() throws SQLException {
        Lote lote = new Lote(2, LocalDate.of(2026, 1, 1), 100, 100, "RHODE_ISLAND_RED");
        loteDAOStub.agregarLote(1, lote);
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 8, 15), 2, 60, "2.00"));
        produccionDAOStub.agregarProduccion(1, crearProduccion(LocalDate.of(2026, 8, 1), 2, 80, "2.67"));

        List<PuntoCurvaPosturaDTO> curva = produccionService.obtenerCurvaPostura(1, 2);

        assertEquals(2, curva.size());
        PuntoCurvaPosturaDTO primero = curva.get(0);
        assertEquals(LocalDate.of(2026, 8, 1), primero.getFechaProduccion());
        assertEquals(30, primero.getSemanaVida().intValue());
        assertEquals(80.0, primero.getPosturaReal(), 0.0001);
        assertEquals(92.0, primero.getPosturaIdeal(), 0.0001);
        assertEquals(-12.0, primero.getDiferencia(), 0.0001);
        assertEquals("ALERTA", primero.getEstado());

        PuntoCurvaPosturaDTO segundo = curva.get(1);
        assertEquals(LocalDate.of(2026, 8, 15), segundo.getFechaProduccion());
        assertEquals(32, segundo.getSemanaVida().intValue());
        assertEquals(60.0, segundo.getPosturaReal(), 0.0001);
        assertEquals(92.0, segundo.getPosturaIdeal(), 0.0001);
        assertEquals(-32.0, segundo.getDiferencia(), 0.0001);
        assertEquals("CRITICO", segundo.getEstado());
    }

    @Test
    public void obtenerCurvaPosturaConCantGallinasCeroMarcaSinGallinasActivas() throws SQLException {
        Lote lote = new Lote(3, LocalDate.of(2026, 1, 1), 100, 0, "RHODE_ISLAND_RED");
        loteDAOStub.agregarLote(1, lote);
        LocalDate fecha = LocalDate.of(2026, 8, 1);
        produccionDAOStub.agregarProduccion(1, crearProduccion(fecha, 3, 0, "0.00"));

        List<PuntoCurvaPosturaDTO> curva = produccionService.obtenerCurvaPostura(1, 3);

        assertEquals(1, curva.size());
        PuntoCurvaPosturaDTO punto = curva.get(0);
        assertEquals(fecha, punto.getFechaProduccion());
        assertEquals(30, punto.getSemanaVida().intValue());
        assertNull(punto.getPosturaReal());
        assertNull(punto.getDiferencia());
        assertEquals(92.0, punto.getPosturaIdeal(), 0.0001);
        assertEquals("SIN_GALLINAS_ACTIVAS", punto.getEstado());
    }

    @Test
    public void obtenerCurvaPosturaConLoteInexistenteLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.obtenerCurvaPostura(1, 99);
            }
        });
        assertEquals("El número de lote debe existir.", excepcion.getMessage());
    }

    @Test
    public void obtenerCurvaPosturaAisladaPorUsuario() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                produccionService.obtenerCurvaPostura(2, 1);
            }
        });
        assertEquals("El número de lote debe existir.", excepcion.getMessage());
    }

    private Produccion crearProduccion(LocalDate fecha, int nroLote, int cantidadHuevos, String cantidadMaples) {
        return new Produccion(
                fecha,
                nroLote,
                new BigDecimal(cantidadMaples),
                cantidadHuevos,
                0,
                0,
                cantidadHuevos,
                0,
                0,
                0
        );
    }
}
