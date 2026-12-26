package tucancha;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.h2.tools.Server;

/** Servidor web: publica el front end y la API de reservas. */
public class Aplicacion {

    private static final int PUERTO = 8081;
    private static final int PUERTO_BASE = 8082;

    private static ReservaServicio servicio;

    public static void main(String[] args) throws Exception {
        ReservaRepositorio repositorio = new ReservaRepositorio("tucancha");
        repositorio.iniciar();
        servicio = new ReservaServicio(repositorio, Clock.systemDefaultZone());

        HttpServer web = HttpServer.create(
                new InetSocketAddress(InetAddress.getLoopbackAddress(), PUERTO), 0);
        web.createContext("/api/reservas", Aplicacion::api);
        web.createContext("/", Aplicacion::archivo);
        web.start();
        Server.createWebServer("-webPort", String.valueOf(PUERTO_BASE)).start();

        System.out.println("TuCancha:       http://localhost:" + PUERTO);
        System.out.println("Base de datos:  http://localhost:" + PUERTO_BASE);
        System.out.println("Para detener: Ctrl + C");
    }

    private static void api(HttpExchange e) throws IOException {
        try {
            String metodo = e.getRequestMethod();
            String ruta = e.getRequestURI().getPath();
            if (metodo.equals("GET") && ruta.equals("/api/reservas")) {
                responder(e, 200, servicio.listar().stream().map(Aplicacion::json)
                        .collect(Collectors.joining(",", "[", "]")));
            } else if (metodo.equals("POST") && ruta.equals("/api/reservas")) {
                Map<String, String> datos = formulario(e);
                Reserva nueva = servicio.crear(
                        Integer.parseInt(datos.get("cancha")),
                        LocalDate.parse(datos.getOrDefault("fecha", "")),
                        Integer.parseInt(datos.get("horaInicio")),
                        Integer.parseInt(datos.get("duracion")));
                responder(e, 201, json(nueva));
            } else if (metodo.equals("POST") && ruta.matches("/api/reservas/\\d{1,9}/cancelar")) {
                double devolucion = servicio.cancelar(Integer.parseInt(ruta.split("/")[3]));
                responder(e, 200, "{\"devolucion\":" + devolucion + "}");
            } else {
                error(e, 404, "Ruta no encontrada");
            }
        } catch (ReglaException ex) {
            error(e, 400, ex.getMessage());
        } catch (NumberFormatException | DateTimeException ex) {
            error(e, 400, "Datos incompletos o con formato incorrecto");
        } catch (Exception ex) {
            ex.printStackTrace();
            error(e, 500, "Error interno");
        }
    }

    private static void archivo(HttpExchange e) throws IOException {
        String ruta = e.getRequestURI().getPath();
        String nombre = ruta.equals("/") ? "index.html" : ruta.substring(1);
        String tipo = switch (nombre) {
            case "index.html" -> "text/html";
            case "app.js" -> "text/javascript";
            case "estilos.css" -> "text/css";
            default -> null;
        };
        if (tipo == null) {
            error(e, 404, "Página no encontrada");
            return;
        }
        try (InputStream in = Aplicacion.class.getResourceAsStream("/frontend/" + nombre)) {
            enviar(e, 200, tipo, in.readAllBytes());
        }
    }

    private static Map<String, String> formulario(HttpExchange e) throws IOException {
        String cuerpo = new String(e.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> datos = new HashMap<>();
        for (String par : cuerpo.split("&")) {
            String[] kv = par.split("=", 2);
            if (kv.length == 2) {
                datos.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return datos;
    }

    private static String json(Reserva r) {
        return "{\"id\":" + r.id() + ",\"cancha\":" + r.cancha() + ",\"fecha\":\"" + r.fecha()
                + "\",\"horaInicio\":" + r.horaInicio() + ",\"duracion\":" + r.duracion()
                + ",\"total\":" + r.total() + ",\"estado\":\"" + r.estado() + "\"}";
    }

    private static void error(HttpExchange e, int codigo, String mensaje) throws IOException {
        responder(e, codigo, "{\"error\":\"" + mensaje + "\"}");
    }

    private static void responder(HttpExchange e, int codigo, String json) throws IOException {
        enviar(e, codigo, "application/json", json.getBytes(StandardCharsets.UTF_8));
    }

    private static void enviar(HttpExchange e, int codigo, String tipo, byte[] cuerpo) throws IOException {
        e.getResponseHeaders().set("Content-Type", tipo + "; charset=utf-8");
        e.getResponseHeaders().set("Cache-Control", "no-store");
        e.sendResponseHeaders(codigo, cuerpo.length);
        e.getResponseBody().write(cuerpo);
        e.close();
    }
}
