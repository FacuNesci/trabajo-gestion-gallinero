package com.gallinero.service;

import com.gallinero.dto.VacunacionUpdateDTO;
import com.gallinero.model.Lote;
import com.gallinero.model.Vacunacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VacunacionServiceTest {

    private LoteDAOStub loteDAOStub;
    private VacunacionDAOStub vacunacionDAOStub;
    private VacunacionService vacunacionService;

    @BeforeEach
    public void setUp() {
        loteDAOStub = new LoteDAOStub();
        vacunacionDAOStub = new VacunacionDAOStub();
        vacunacionService = new VacunacionService(loteDAOStub, vacunacionDAOStub);

        Lote lote = new Lote(1, LocalDate.of(2025, 1, 1), 100, 100, "RHODE_ISLAND_RED");
        loteDAOStub.agregarLote(1, lote);
    }

    @Test
    public void registrarVacunacionValidaGuardaRegistro() throws SQLException {
        Vacunacion vacunacion = new Vacunacion(
                1,
                LocalDate.of(2026, 1, 10),
                "Newcastle",
                "Agua de bebida",
                LocalDate.of(2026, 2, 10),
                "Sin observaciones",
                BigDecimal.ZERO
        );

        vacunacionService.registrarVacunacion(1, vacunacion);

        Optional<Vacunacion> guardada = vacunacionDAOStub.buscarPorId(1, vacunacion.getIdVacunacion());
        assertTrue(guardada.isPresent());
        assertEquals(1, guardada.get().getNroLote());
        assertEquals("Newcastle", guardada.get().getTipoVacuna());
        assertEquals(LocalDate.of(2026, 1, 10), guardada.get().getFechaVacunacion());
    }

    @Test
    public void registrarVacunacionNulaLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                vacunacionService.registrarVacunacion(1, null);
            }
        });
        assertEquals("La vacunación a registrar no puede ser null.", excepcion.getMessage());
    }

    @Test
    public void registrarVacunacionConFechaNulaLanzaExcepcion() {
        Vacunacion vacunacion = new Vacunacion(1, null, "Newcastle", "Oral", null, "", BigDecimal.ZERO);

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                vacunacionService.registrarVacunacion(1, vacunacion);
            }
        });
        assertEquals("La fecha de vacunación es obligatoria.", excepcion.getMessage());
    }

    @Test
    public void registrarVacunacionConTipoNuloLanzaExcepcion() {
        Vacunacion vacunacion = new Vacunacion(1, LocalDate.of(2026, 1, 10), null, "Oral", null, "", BigDecimal.ZERO);

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                vacunacionService.registrarVacunacion(1, vacunacion);
            }
        });
        assertEquals("El tipo de vacuna es obligatorio.", excepcion.getMessage());
    }

    @Test
    public void registrarVacunacionConTipoEnBlancoLanzaExcepcion() {
        Vacunacion vacunacion = new Vacunacion(1, LocalDate.of(2026, 1, 10), "   ", "Oral", null, "", BigDecimal.ZERO);

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                vacunacionService.registrarVacunacion(1, vacunacion);
            }
        });
        assertEquals("El tipo de vacuna es obligatorio.", excepcion.getMessage());
    }

    @Test
    public void registrarVacunacionConProximaFechaAnteriorLanzaExcepcion() {
        Vacunacion vacunacion = new Vacunacion(
                1,
                LocalDate.of(2026, 1, 10),
                "Newcastle",
                "Oral",
                LocalDate.of(2026, 1, 9),
                "",
                BigDecimal.ZERO
        );

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                vacunacionService.registrarVacunacion(1, vacunacion);
            }
        });
        assertEquals("La fecha del próximo refuerzo no puede ser anterior a la fecha de vacunación.", excepcion.getMessage());
    }

    @Test
    public void registrarVacunacionConLoteInexistenteLanzaExcepcion() {
        Vacunacion vacunacion = new Vacunacion(99, LocalDate.of(2026, 1, 10), "Newcastle", "Oral", null, "", BigDecimal.ZERO);

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                vacunacionService.registrarVacunacion(1, vacunacion);
            }
        });
        assertEquals("No existe un lote registrado con el número: 99", excepcion.getMessage());
    }

    @Test
    public void registrarVacunacionConProximaFechaNulaEsValida() throws SQLException {
        Vacunacion vacunacion = new Vacunacion(1, LocalDate.of(2026, 1, 10), "Bronquitis", "Ocular", null, "Aplicada", BigDecimal.ZERO);

        vacunacionService.registrarVacunacion(1, vacunacion);

        Optional<Vacunacion> guardada = vacunacionDAOStub.buscarPorId(1, vacunacion.getIdVacunacion());
        assertTrue(guardada.isPresent());
        assertEquals(null, guardada.get().getProximaFecha());
    }

    @Test
    public void buscarPorIdConIdInvalidoLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                vacunacionService.buscarPorId(1, 0);
            }
        });
        assertEquals("El id de la vacunacion debe ser mayor que 0", excepcion.getMessage());
    }

    @Test
    public void buscarPorIdExistenteDevuelveVacunacion() throws SQLException {
        Vacunacion vacunacion = new Vacunacion(10, 1, LocalDate.of(2026, 1, 10), "Newcastle", "Oral", null, "", BigDecimal.ZERO);
        vacunacionDAOStub.agregarVacunacion(1, vacunacion);

        Optional<Vacunacion> resultado = vacunacionService.buscarPorId(1, 10);

        assertTrue(resultado.isPresent());
        assertEquals(10, resultado.get().getIdVacunacion());
        assertEquals("Newcastle", resultado.get().getTipoVacuna());
    }

    @Test
    public void buscarPorIdInexistenteDevuelveVacio() throws SQLException {
        Optional<Vacunacion> resultado = vacunacionService.buscarPorId(1, 999);

        assertFalse(resultado.isPresent());
    }

    @Test
    public void obtenerHistorialPorLoteInexistenteLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                vacunacionService.obtenerHistorialPorLote(1, 99);
            }
        });
        assertEquals("No existe un lote registrado con el número: 99", excepcion.getMessage());
    }

    @Test
    public void obtenerHistorialPorLoteDevuelveRegistrosDelLote() throws SQLException {
        vacunacionDAOStub.agregarVacunacion(1, new Vacunacion(1, 1, LocalDate.of(2026, 1, 10), "Newcastle", "Oral", null, "", BigDecimal.ZERO));
        vacunacionDAOStub.agregarVacunacion(1, new Vacunacion(2, 1, LocalDate.of(2026, 2, 10), "Bronquitis", "Ocular", null, "", BigDecimal.ZERO));
        vacunacionDAOStub.agregarVacunacion(1, new Vacunacion(3, 2, LocalDate.of(2026, 1, 10), "Gumboro", "Agua", null, "", BigDecimal.ZERO));

        List<Vacunacion> historial = vacunacionService.obtenerHistorialPorLote(1, 1);

        assertEquals(2, historial.size());
        assertEquals(1, historial.get(0).getNroLote());
        assertEquals(1, historial.get(1).getNroLote());
    }

    @Test
    public void obtenerProximasVacunasConDiasNegativosLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                vacunacionService.obtenerProximasVacunas(1, -1);
            }
        });
        assertEquals("Los días de anticipación no pueden ser negativos.", excepcion.getMessage());
    }

    @Test
    public void obtenerProximasVacunasUsaFechaLimiteCalculada() throws SQLException {
        vacunacionDAOStub.agregarVacunacion(1, new Vacunacion(1, 1, LocalDate.of(2026, 1, 1), "Newcastle", "Oral", LocalDate.now().plusDays(2), "", BigDecimal.ZERO));
        vacunacionDAOStub.agregarVacunacion(1, new Vacunacion(2, 1, LocalDate.of(2026, 1, 1), "Bronquitis", "Ocular", LocalDate.now().plusDays(20), "", BigDecimal.ZERO));

        List<Vacunacion> proximas = vacunacionService.obtenerProximasVacunas(1, 7);

        assertEquals(LocalDate.now().plusDays(7), vacunacionDAOStub.getUltimaFechaLimiteConsultada());
        assertEquals(1, proximas.size());
        assertEquals(1, proximas.get(0).getIdVacunacion());
    }

    @Test
    public void obtenerProximasVacunasConCeroDiasUsaFechaActual() throws SQLException {
        vacunacionDAOStub.agregarVacunacion(1, new Vacunacion(1, 1, LocalDate.of(2026, 1, 1), "Newcastle", "Oral", LocalDate.now(), "", BigDecimal.ZERO));
        vacunacionDAOStub.agregarVacunacion(1, new Vacunacion(2, 1, LocalDate.of(2026, 1, 1), "Bronquitis", "Ocular", LocalDate.now().plusDays(1), "", BigDecimal.ZERO));

        List<Vacunacion> proximas = vacunacionService.obtenerProximasVacunas(1, 0);

        assertEquals(LocalDate.now(), vacunacionDAOStub.getUltimaFechaLimiteConsultada());
        assertEquals(1, proximas.size());
        assertEquals(1, proximas.get(0).getIdVacunacion());
    }

    @Test
    public void registrarVacunacionConMontoNuloUsaCeroPorDefecto() throws SQLException {
        Vacunacion vacunacion = new Vacunacion(1, LocalDate.of(2026, 1, 10), "Newcastle", "Oral", null, "", null);

        vacunacionService.registrarVacunacion(1, vacunacion);

        Optional<Vacunacion> guardada = vacunacionDAOStub.buscarPorId(1, vacunacion.getIdVacunacion());
        assertTrue(guardada.isPresent());
        assertEquals(0, BigDecimal.ZERO.compareTo(guardada.get().getMonto()));
    }

    @Test
    public void registrarVacunacionConMontoValidoLoGuarda() throws SQLException {
        BigDecimal monto = new BigDecimal("1500.50");
        Vacunacion vacunacion = new Vacunacion(1, LocalDate.of(2026, 1, 10), "Newcastle", "Oral", null, "", monto);

        vacunacionService.registrarVacunacion(1, vacunacion);

        Optional<Vacunacion> guardada = vacunacionDAOStub.buscarPorId(1, vacunacion.getIdVacunacion());
        assertTrue(guardada.isPresent());
        assertEquals(0, monto.compareTo(guardada.get().getMonto()));
    }

    @Test
    public void registrarVacunacionConMontoNegativoLanzaExcepcion() {
        Vacunacion vacunacion = new Vacunacion(1, LocalDate.of(2026, 1, 10), "Newcastle", "Oral", null, "", new BigDecimal("-0.01"));

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                vacunacionService.registrarVacunacion(1, vacunacion);
            }
        });
        assertEquals("El monto de la vacunación no puede ser negativo.", excepcion.getMessage());
    }

    @Test
    public void actualizarVacunacionActualizaMonto() throws SQLException {
        vacunacionDAOStub.agregarVacunacion(1, new Vacunacion(10, 1, LocalDate.of(2026, 1, 10), "Newcastle", "Oral", null, "", BigDecimal.ZERO));
        VacunacionUpdateDTO dto = new VacunacionUpdateDTO();
        dto.setMonto(new BigDecimal("250.00"));

        Vacunacion actualizada = vacunacionService.actualizarVacunacion(1, 10, dto);

        assertEquals(0, new BigDecimal("250.00").compareTo(actualizada.getMonto()));
        Optional<Vacunacion> guardada = vacunacionDAOStub.buscarPorId(1, 10);
        assertTrue(guardada.isPresent());
        assertEquals(0, new BigDecimal("250.00").compareTo(guardada.get().getMonto()));
    }

    @Test
    public void actualizarVacunacionConMontoNegativoLanzaExcepcion() throws SQLException {
        vacunacionDAOStub.agregarVacunacion(1, new Vacunacion(10, 1, LocalDate.of(2026, 1, 10), "Newcastle", "Oral", null, "", new BigDecimal("100.00")));
        VacunacionUpdateDTO dto = new VacunacionUpdateDTO();
        dto.setMonto(new BigDecimal("-50.00"));

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                vacunacionService.actualizarVacunacion(1, 10, dto);
            }
        });
        assertEquals("El monto de la vacunación no puede ser negativo.", excepcion.getMessage());
    }
}
