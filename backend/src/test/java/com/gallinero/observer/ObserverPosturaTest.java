package com.gallinero.observer;

import com.gallinero.model.EvaluacionPostura;
import com.gallinero.model.Lote;
import com.gallinero.model.Produccion;
import com.gallinero.service.LoteDAOStub;
import com.gallinero.service.ProduccionDAOStub;
import com.gallinero.service.ProduccionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ObserverPosturaTest {

    private LoteDAOStub loteDAOStub;
    private ProduccionDAOStub produccionDAOStub;
    private MonitorPosturaSujeto monitorPosturaSujeto;
    private RegistroAlertasObservador registroAlertasObservador;
    private ProduccionService produccionService;

    @BeforeEach
    public void setUp() {
        loteDAOStub = new LoteDAOStub();
        produccionDAOStub = new ProduccionDAOStub();
        monitorPosturaSujeto = new MonitorPosturaSujeto();
        registroAlertasObservador = new RegistroAlertasObservador(monitorPosturaSujeto);
        monitorPosturaSujeto.addObservador(registroAlertasObservador);
        produccionService = new ProduccionService(loteDAOStub, produccionDAOStub, monitorPosturaSujeto);

        loteDAOStub.agregarLote(1, new Lote(1, LocalDate.of(2025, 7, 1), 100, 100, "LOHMANN_BROWN"));
    }

    @Test
    public void registrarProduccionEnAlertaNotificaYGuardaEvaluacion() throws SQLException {
        Produccion produccion = crearProduccion(LocalDate.of(2026, 1, 6), 1, 85, "2.83");

        produccionService.registrarProduccion(1, produccion);

        List<EvaluacionPostura> alertas = registroAlertasObservador.getAlertasRegistradas();
        assertEquals(1, alertas.size());
        EvaluacionPostura evaluacion = alertas.get(0);
        assertEquals(1, evaluacion.getNroLote());
        assertEquals(EvaluacionPostura.EstadoPostura.ALERTA, evaluacion.getEstado());
        assertEquals(85.0, evaluacion.getPosturaReal(), 0.0001);
        assertEquals(92.0, evaluacion.getPosturaIdeal(), 0.0001);
        assertEquals(-7.0, evaluacion.getDiferencia(), 0.0001);
        assertNotNull(produccionService.getMonitorPostura());
    }

    @Test
    public void registrarProduccionEnCriticoNotificaObservador() throws SQLException {
        Produccion produccion = crearProduccion(LocalDate.of(2026, 1, 6), 1, 79, "2.63");

        produccionService.registrarProduccion(1, produccion);

        List<EvaluacionPostura> alertas = registroAlertasObservador.getAlertasRegistradas();
        assertEquals(1, alertas.size());
        assertEquals(EvaluacionPostura.EstadoPostura.CRITICO, alertas.get(0).getEstado());
    }

    @Test
    public void registrarProduccionEnOptimoNoNotificaObservador() throws SQLException {
        Produccion produccion = crearProduccion(LocalDate.of(2026, 1, 6), 1, 95, "3.17");

        produccionService.registrarProduccion(1, produccion);

        assertTrue(registroAlertasObservador.getAlertasRegistradas().isEmpty());
    }

    @Test
    public void registrarProduccionLoteJovenConPosturaBajaNotificaObservador() throws SQLException {
        loteDAOStub.agregarLote(1, new Lote(2, LocalDate.of(2026, 1, 1), 100, 100, "LOHMANN_BROWN"));
        Produccion produccion = crearProduccion(LocalDate.of(2026, 4, 1), 2, 20, "0.67");

        produccionService.registrarProduccion(1, produccion);

        List<EvaluacionPostura> alertas = registroAlertasObservador.getAlertasRegistradas();
        assertEquals(1, alertas.size());
        assertEquals(EvaluacionPostura.EstadoPostura.CRITICO, alertas.get(0).getEstado());
        assertEquals(92.0, alertas.get(0).getPosturaIdeal(), 0.0001);
        assertEquals(-72.0, alertas.get(0).getDiferencia(), 0.0001);
    }

    @Test
    public void observadorDesuscriptoNoRecibeAlertasPosteriores() throws SQLException {
        monitorPosturaSujeto.removeObservador(registroAlertasObservador);

        Produccion produccion = crearProduccion(LocalDate.of(2026, 1, 6), 1, 80, "2.67");
        produccionService.registrarProduccion(1, produccion);

        assertTrue(registroAlertasObservador.getAlertasRegistradas().isEmpty());
    }

    @Test
    public void monitorPosturaSujetoLanzaExcepcionAnteArgumentosNulos() {
        IllegalArgumentException exAlerta = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                monitorPosturaSujeto.registrarAlertaPostura(null);
            }
        });
        NullPointerException exObservador = assertThrows(NullPointerException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                monitorPosturaSujeto.addObservador(null);
            }
        });

        assertEquals("La evaluacion de postura no debe ser nula", exAlerta.getMessage());
        assertEquals("El observador no puede ser nulo", exObservador.getMessage());
    }

    @Test
    public void registroAlertasObservadorLanzaExcepcionConSujetoNulo() {
        NullPointerException excepcion = assertThrows(NullPointerException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                new RegistroAlertasObservador(null);
            }
        });

        assertEquals("El sujeto observable no puede ser nulo", excepcion.getMessage());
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
