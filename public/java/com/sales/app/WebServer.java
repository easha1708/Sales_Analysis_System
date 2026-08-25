package com.sales.app;

import com.sales.dao.AdminDAO;
import com.sales.dao.SalesDAO;
import com.sales.model.Admin;
import com.sales.model.Sales;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal Core Java web server. It serves the existing static HTML/CSS/JS
 * files and exposes the JDBC DAO operations at /api. No web framework is used.
 */
public final class WebServer {
    private static final int DEFAULT_PORT = 8080;
    private static final Path PUBLIC_ROOT = Path.of("public").toAbsolutePath().normalize();
    private static final SalesDAO SALES = new SalesDAO();
    private static final AdminDAO ADMINS = new AdminDAO();

    private WebServer() { }

    public static void main(String[] args) throws IOException {
        int port = args.length == 1 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api", WebServer::api);
        server.createContext("/", WebServer::staticFile);
        server.setExecutor(null);
        server.start();
        System.out.println("Sales Analysis System running at http://localhost:" + port + "/login.html");
    }

    private static void api(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath().substring(4);
        String method = exchange.getRequestMethod();
        try {
            if ("/health".equals(path) && "GET".equals(method)) {
                json(exchange, 200, "{\"ok\":true}");
                return;
            }
            if ("/login".equals(path) && "POST".equals(method)) {
                Map<String, String> form = form(exchange);
                Admin admin = ADMINS.validate(form.get("username"), form.get("password"));
                if (admin == null) {
                    json(exchange, 401, "{\"ok\":false,\"message\":\"Invalid username or password.\"}");
                } else {
                    json(exchange, 200, "{\"ok\":true,\"username\":\"" + esc(admin.getUsername()) + "\"}");
                }
                return;
            }
            if ("/sales".equals(path) && "GET".equals(method)) {
                json(exchange, 200, salesJson(SALES.getAllSales()));
                return;
            }
            if ("/sales".equals(path) && "POST".equals(method)) {
                boolean saved = SALES.addSale(sale(form(exchange)));
                json(exchange, saved ? 201 : 400, "{\"ok\":" + saved + "}");
                return;
            }
            if (path.startsWith("/sales/")) {
                int id = Integer.parseInt(path.substring("/sales/".length()));
                if ("PUT".equals(method)) {
                    Sales sale = sale(form(exchange));
                    sale.setId(id);
                    boolean updated = SALES.updateSale(sale);
                    json(exchange, updated ? 200 : 404, "{\"ok\":" + updated + "}");
                    return;
                }
                if ("DELETE".equals(method)) {
                    boolean deleted = SALES.deleteSale(id);
                    json(exchange, deleted ? 200 : 404, "{\"ok\":" + deleted + "}");
                    return;
                }
            }
            json(exchange, 404, "{\"ok\":false,\"message\":\"Endpoint not found.\"}");
        } catch (Exception e) {
            System.out.println("API error: " + e.getMessage());
            json(exchange, 400, "{\"ok\":false,\"message\":\"Request could not be processed.\"}");
        }
    }

    private static Sales sale(Map<String, String> form) {
        return new Sales(0, Date.valueOf(required(form, "sale_date")),
            required(form, "product"), Integer.parseInt(required(form, "quantity")),
            Double.parseDouble(required(form, "amount")), required(form, "person_category"));
    }

    private static String required(Map<String, String> form, String key) {
        String value = form.get(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(key + " is required");
        }
        return value.trim();
    }

    private static Map<String, String> form(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> values = new HashMap<>();
        for (String part : body.split("&")) {
            if (part.isEmpty()) { continue; }
            String[] pair = part.split("=", 2);
            String key = URLDecoder.decode(pair[0], StandardCharsets.UTF_8);
            String value = pair.length == 2 ? URLDecoder.decode(pair[1], StandardCharsets.UTF_8) : "";
            values.put(key, value);
        }
        return values;
    }

    private static String salesJson(List<Sales> rows) {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < rows.size(); i++) {
            Sales s = rows.get(i);
            if (i > 0) { out.append(','); }
            out.append("{\"id\":").append(s.getId())
                .append(",\"sale_date\":\"").append(s.getSaleDate()).append("\"")
                .append(",\"product\":\"").append(esc(s.getProduct())).append("\"")
                .append(",\"quantity\":").append(s.getQuantity())
                .append(",\"amount\":").append(s.getAmount())
                .append(",\"person_category\":\"").append(esc(s.getPersonCategory())).append("\"}");
        }
        return out.append(']').toString();
    }

    private static void staticFile(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }
        String requested = exchange.getRequestURI().getPath();
        if ("/".equals(requested)) { requested = "/login.html"; }
        Path file = PUBLIC_ROOT.resolve(requested.substring(1)).normalize();
        if (!file.startsWith(PUBLIC_ROOT) || !Files.isRegularFile(file)) {
            exchange.sendResponseHeaders(404, -1);
            return;
        }
        String type = file.toString().endsWith(".html") ? "text/html; charset=utf-8"
            : file.toString().endsWith(".css") ? "text/css; charset=utf-8"
            : file.toString().endsWith(".js") ? "application/javascript; charset=utf-8"
            : "application/octet-stream";
        byte[] body = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }

    private static void json(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static String esc(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
