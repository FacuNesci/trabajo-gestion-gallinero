package com.gallinero.service;

import com.gallinero.model.BajaGallina;
import com.gallinero.model.Lote;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BajaGallinaServiceTest {

    private LoteDAOStub loteDAOStub;
    private BajaGallinaDAOStub bajaGallinaDAOStub;
    private BajaGallinaService bajaGallinaService;

    @BeforeEach
    public void setUp() {
        loteDAOStub = new LoteDAOStub();
        bajaGallinaDAOStub = new BajaGallinaDAOStub();
        bajaGallinaService = new BajaGallinaService(loteDAOStub, bajaGallinaDAOStub);

        loteDAOStub.agregarLote(1, new Lote(1, LocalDate.of(2025, 1, 1), 100, 100, "LOHMANN_BROWN"));
    }

    @Test
    public void registrarBajaValidaGuardaRegistro() throws SQLException {
        BajaGallina baja = new BajaGallina(1, LocalDate.of(2026, 1, 10), 3, "Enfermedad");

        bajaGallinaService.registrarBaja(1, baja);

        Optional<BajaGallina> guardada = bajaGallinaDAOStub.buscarPorId(1, baja.getIdBaja());
        assertTrue(guardada.isPresent());
        assertEquals(1, guardada.get().getNroLote());
        assertEquals(3, guardada.get().getCantidadBajas());
        assertEquals("Enfermedad", guardada.get().getMotivo());
    }

    @Test
    public void registrarBajaNulaLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                bajaGallinaService.registrarBaja(1, null);
            }
        });
        assertEquals("El registro de baja no puede ser nulo", excepcion.getMessage());
    }

    @Test
    public void registrarBajaConFechaNulaLanzaExcepcion() {
        BajaGallina baja = new BajaGallina(1, null, 2, "Motivo");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                bajaGallinaService.registrarBaja(1, baja);
            }
        });
        assertEquals("La fecha de baja es obligatoria", excepcion.getMessage());
    }

    @Test
    public void registrarBajaConCantidadCeroLanzaExcepcion() {
        BajaGallina baja = new BajaGallina(1, LocalDate.of(2026, 1, 10), 0, "Motivo");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                bajaGallinaService.registrarBaja(1, baja);
            }
        });
        assertEquals("La cantidad de bajas debe ser mayor a cero", excepcion.getMessage());
    }

    @Test
    public void registrarBajaConLoteInexistenteLanzaExcepcion() {
        BajaGallina baja = new BajaGallina(99, LocalDate.of(2026, 1, 10), 1, "Motivo");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                bajaGallinaService.registrarBaja(1, baja);
            }
        });
        assertEquals("No existe un lote registrado con el número:99", excepcion.getMessage());
    }

    @Test
    public void registrarBajaConFechaAnteriorAlNacimientoLanzaExcepcion() {
        BajaGallina baja = new BajaGallina(1, LocalDate.of(2024, 12, 31), 1, "Motivo");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                bajaGallinaService.registrarBaja(1, baja);
            }
        });
        assertEquals("La fecha de baja no puede ser anterior a la fecha de nacimiento del lote", excepcion.getMessage());
    }

    @Test
    public void registrarBajaMayorAPoblacionActivaLanzaExcepcion() {
        BajaGallina baja = new BajaGallina(1, LocalDate.of(2026, 1, 10), 101, "Motivo");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                bajaGallinaService.registrarBaja(1, baja);
            }
        });
        assertEquals("La cantidad de bajas (101) no puede superar la población activa actual del lote (100)", excepcion.getMessage());
    }

    @Test
    public void buscarPorIdConIdInvalidoLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                bajaGallinaService.buscarPorId(1, 0);
            }
        });
        assertEquals("El idBaja debe ser mayor a cero", excepcion.getMessage());
    }

    @Test
    public void buscarPorIdExistenteDevuelveBaja() throws SQLException {
        bajaGallinaDAOStub.agregarBaja(1, new BajaGallina(10, 1, LocalDate.of(2026, 1, 10), 2, "Natural"));

        Optional<BajaGallina> resultado = bajaGallinaService.buscarPorId(1, 10);

        assertTrue(resultado.isPresent());
        assertEquals(10, resultado.get().getIdBaja());
        assertEquals(2, resultado.get().getCantidadBajas());
    }

    @Test
    public void buscarPorIdInexistenteDevuelveVacio() throws SQLException {
        Optional<BajaGallina> resultado = bajaGallinaService.buscarPorId(1, 999);

        assertFalse(resultado.isPresent());
    }

    @Test
    public void obtenerHistorialPorLoteInexistenteLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                bajaGallinaService.obtenerHistorialPorLote(1, 99);
            }
        });
        assertEquals("No existe el lote con numero: 99", excepcion.getMessage());
    }

    @Test
    public void obtenerHistorialPorLoteDevuelveSoloBajasDelLote() throws SQLException {
        loteDAOStub.agregarLote(1, new Lote(2, LocalDate.of(2025, 1, 1), 50, 50, "RHODE_ISLAND_RED"));
        bajaGallinaDAOStub.agregarBaja(1, new BajaGallina(1, 1, LocalDate.of(2026, 1, 10), 2, "A"));
        bajaGallinaDAOStub.agregarBaja(1, new BajaGallina(2, 1, LocalDate.of(2026, 1, 11), 1, "B"));
        bajaGallinaDAOStub.agregarBaja(1, new BajaGallina(3, 2, LocalDate.of(2026, 1, 10), 1, "C"));

        List<BajaGallina> historial = bajaGallinaService.obtenerHistorialPorLote(1, 1);

        assertEquals(2, historial.size());
        assertEquals(1, historial.get(0).getNroLote());
        assertEquals(1, historial.get(1).getNroLote());
    }

    @Test
    public void obtenerBajasPorRangoFechasNulasLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                bajaGallinaService.obtenerBajasPorRangoFechas(1, null, LocalDate.of(2026, 1, 10));
            }
        });
        assertEquals("Las fechas desde y hasta no deben ser nulas", excepcion.getMessage());
    }

    @Test
    public void obtenerBajasPorRangoFechasInvertidoLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                bajaGallinaService.obtenerBajasPorRangoFechas(1, LocalDate.of(2026, 1, 10), LocalDate.of(2026, 1, 1));
            }
        });
        assertEquals("La fecha desde no puede ser posterior a la fecha hasta", excepcion.getMessage());
    }

    @Test
    public void obtenerBajasPorRangoFechasDevuelveSoloRegistrosDentroDelRango() throws SQLException {
        bajaGallinaDAOStub.agregarBaja(1, new BajaGallina(1, 1, LocalDate.of(2026, 1, 1), 1, "A"));
        bajaGallinaDAOStub.agregarBaja(1, new BajaGallina(2, 1, LocalDate.of(2026, 1, 5), 2, "B"));
        bajaGallinaDAOStub.agregarBaja(1, new BajaGallina(3, 1, LocalDate.of(2026, 1, 10), 3, "C"));
        bajaGallinaDAOStub.agregarBaja(1, new BajaGallina(4, 1, LocalDate.of(2026, 1, 11), 4, "D"));

        List<BajaGallina> resultado = bajaGallinaService.obtenerBajasPorRangoFechas(1, LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10));

        assertEquals(2, resultado.size());
        assertEquals(2, resultado.get(0).getIdBaja());
        assertEquals(3, resultado.get(1).getIdBaja());
    }
}
