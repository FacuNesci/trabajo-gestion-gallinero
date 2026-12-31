package com.gallinero;

import com.gallinero.controller.AuthController;
import com.gallinero.controller.BajaGallinaController;
import com.gallinero.repository.BajaGallinaDAO;
import com.gallinero.repository.BajaGallinaDAOjdbc;
import com.gallinero.service.BajaGallinaService;
import com.gallinero.controller.CompraAlimentoController;
import com.gallinero.controller.FinanzasController;
import com.gallinero.controller.GastoGeneralController;
import com.gallinero.controller.LoteController;
import com.gallinero.controller.PedidoController;
import com.gallinero.controller.ProduccionController;
import com.gallinero.controller.ReporteController;
import com.gallinero.controller.VacunacionController;
import com.gallinero.repository.CompraAlimentoDAO;
import com.gallinero.repository.CompraAlimentoDAOjdbc;
import com.gallinero.repository.GastoGeneralDAO;
import com.gallinero.repository.GastoGeneralDAOjdbc;
import com.gallinero.repository.LoteDAO;
import com.gallinero.repository.LoteDAOjdbc;
import com.gallinero.repository.PedidoDAO;
import com.gallinero.repository.PedidoDAOjdbc;
import com.gallinero.repository.ProduccionDAO;
import com.gallinero.repository.ProduccionDAOjdbc;
import com.gallinero.repository.ReporteDAO;
import com.gallinero.repository.ReporteDAOjdbc;
import com.gallinero.repository.UsuarioDAO;
import com.gallinero.repository.UsuarioDAOjdbc;
import com.gallinero.repository.VacunacionDAO;
import com.gallinero.repository.VacunacionDAOjdbc;
import com.gallinero.service.AuthService;
import com.gallinero.service.FinanzasService;
import com.gallinero.service.LoteService;
import com.gallinero.service.ProduccionService;
import com.gallinero.service.ReporteService;
import com.gallinero.service.VacunacionService;
import com.gallinero.util.GsonFactory;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class App {

    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws IOException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("No se encontró el driver de PostgreSQL en el classpath", e);
        }
        int port = resolvePort();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        Gson gson = GsonFactory.crearGson(); // JSON configurado con LocalDAte

        LoteDAO loteDAO = new LoteDAOjdbc();
        LoteService loteService = new LoteService(loteDAO); // "cableado de dos capas (DAO -> service)"

        ProduccionDAO produccionDAO = new ProduccionDAOjdbc();
        ProduccionService produccionService = new ProduccionService(loteDAO, produccionDAO);
        ProduccionController produccionController = new ProduccionController(produccionService, gson);

        BajaGallinaDAO bajaGallinaDAO = new BajaGallinaDAOjdbc();
        BajaGallinaService bajaGallinaService = new BajaGallinaService(loteDAO, bajaGallinaDAO);
        BajaGallinaController bajaGallinaController = new BajaGallinaController(bajaGallinaService, gson);

        VacunacionDAO vacunacionDAO = new VacunacionDAOjdbc();
        VacunacionService vacunacionService = new VacunacionService(loteDAO, vacunacionDAO);
        VacunacionController vacunacionController = new VacunacionController(vacunacionService, gson);

        CompraAlimentoDAO compraAlimentoDAO = new CompraAlimentoDAOjdbc();
        GastoGeneralDAO gastoGeneralDAO = new GastoGeneralDAOjdbc();
        PedidoDAO pedidoDAO = new PedidoDAOjdbc();
        FinanzasService finanzasService = new FinanzasService(compraAlimentoDAO, gastoGeneralDAO, vacunacionDAO, pedidoDAO);
        CompraAlimentoController compraAlimentoController = new CompraAlimentoController(finanzasService, gson);
        GastoGeneralController gastoGeneralController = new GastoGeneralController(finanzasService, gson);
        PedidoController pedidoController = new PedidoController(finanzasService, gson);
        FinanzasController finanzasController = new FinanzasController(finanzasService, gson);

        ReporteDAO reporteDAO = new ReporteDAOjdbc();
        ReporteService reporteService = new ReporteService(reporteDAO);
        ReporteController reporteController = new ReporteController(reporteService, gson);

        UsuarioDAO usuarioDAO = new UsuarioDAOjdbc();
        AuthService authService = new AuthService(usuarioDAO);
        AuthController authController = new AuthController(authService, gson);

        server.createContext("/health", App::handleHealth);
        server.createContext("/api/lotes", new LoteController(loteService, gson)); // registro de rutas
        server.createContext("/api/produccion", produccionController);
        server.createContext("/api/bajas", bajaGallinaController);
        server.createContext("/api/vacunacion", vacunacionController);
        server.createContext("/api/compras-alimento", compraAlimentoController);
        server.createContext("/api/gastos", gastoGeneralController);
        server.createContext("/api/pedidos", pedidoController);
        server.createContext("/api/finanzas", finanzasController);
        server.createContext("/api/reportes", reporteController);
        server.createContext("/api/auth", authController);

        server.start();
        System.out.println("API Gallinero escuchando en http://localhost:" + port);
    }

    private static void handleHealth(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }

        byte[] body = "{\"status\":\"ok\",\"service\":\"gallinero-backend\"}"
                .getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    private static int resolvePort() {
        String value = System.getenv("PORT");
        if (value == null || value.isBlank()) {
            return DEFAULT_PORT;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return DEFAULT_PORT;
        }
    }
}
