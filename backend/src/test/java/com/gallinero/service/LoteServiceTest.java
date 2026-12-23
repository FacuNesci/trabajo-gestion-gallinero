package com.gallinero.service;

import com.gallinero.model.Lote;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoteServiceTest {

    private LoteDAOStub loteDAOStub;
    private LoteService loteService;

    @BeforeEach
    public void setUp() {
        loteDAOStub = new LoteDAOStub();
        loteService = new LoteService(loteDAOStub);
    }

    @Test
    public void registrarLoteValidoGuardaLote() throws SQLException {
        Lote lote = new Lote(1, LocalDate.of(2025, 1, 1), 100, 100, "LOHMANN_BROWN");

        loteService.registrarLote(1, lote);

        Optional<Lote> guardado = loteDAOStub.buscarPorNumero(1, 1);
        assertTrue(guardado.isPresent());
        assertEquals("LOHMANN_BROWN", guardado.get().getRaza());
    }

    @Test
    public void registrarLoteConRazaNulaLanzaExcepcion() {
        Lote lote = new Lote(1, LocalDate.of(2025, 1, 1), 100, 100, null);

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                loteService.registrarLote(1, lote);
            }
        });
        assertEquals("La raza del lote es obligatoria", excepcion.getMessage());
    }

    @Test
    public void registrarLoteConRazaVaciaLanzaExcepcion() {
        Lote lote = new Lote(1, LocalDate.of(2025, 1, 1), 100, 100, "   ");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                loteService.registrarLote(1, lote);
            }
        });
        assertEquals("La raza del lote es obligatoria", excepcion.getMessage());
    }

    @Test
    public void registrarLoteConRazaInvalidaLanzaExcepcion() {
        Lote lote = new Lote(1, LocalDate.of(2025, 1, 1), 100, 100, "LEGHORN");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                loteService.registrarLote(1, lote);
            }
        });
        assertEquals("La raza del lote no es válida. Valores permitidos: RHODE_ISLAND_RED, LOHMANN_BROWN", excepcion.getMessage());
    }

    @Test
    public void registrarLoteDuplicadoLanzaExcepcion() throws SQLException {
        Lote lote = new Lote(1, LocalDate.of(2025, 1, 1), 100, 100, "RHODE_ISLAND_RED");
        loteService.registrarLote(1, lote);

        Lote duplicado = new Lote(1, LocalDate.of(2025, 2, 1), 50, 50, "RHODE_ISLAND_RED");

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                loteService.registrarLote(1, duplicado);
            }
        });
        assertEquals("Ya existe un lote registrado con el número 1.", excepcion.getMessage());
    }
}
