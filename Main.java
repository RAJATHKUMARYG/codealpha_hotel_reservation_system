import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    private static final int START_PORT = 9000;

    public static void main(String[] args) throws IOException {
        HotelSystem hotel = new HotelSystem();
        HttpServer server = null;
        int port = START_PORT;

        for (int i = 0; i < 6; i++) {
            try {
                server = HttpServer.create(new InetSocketAddress(port), 0);
                break;
            } catch (IOException ignored) {
                port++;
            }
        }

        if (server == null) {
            System.err.println("Unable to bind the server to any port starting at " + START_PORT);
            return;
        }

        int finalPort = port;
        server.createContext("/", exchange -> {
            try {
                route(exchange, hotel);
            } finally {
                exchange.close();
            }
        });
        server.setExecutor(null);
        server.start();

        System.out.println("Hotel reservation website started at http://localhost:" + finalPort + "/");
    }

    private static void route(HttpExchange exchange, HotelSystem hotel) throws IOException {
        String path = exchange.getRequestURI().getPath();

        switch (path) {
            case "/":
                handleHome(exchange, hotel);
                break;
            case "/search":
                handleSearch(exchange, hotel);
                break;
            case "/book":
                handleBook(exchange, hotel);
                break;
            case "/cancel":
                handleCancel(exchange, hotel);
                break;
            case "/bookings":
                handleBookings(exchange, hotel);
                break;
            default:
                sendHtml(exchange, 404, page("Not Found", "<p>Page not found.</p><p><a href=\"/\">Back to home</a></p>"));
                break;
        }
    }

    private static void handleHome(HttpExchange exchange, HotelSystem hotel) throws IOException {
        String content = "<div class=\"hero\"><h1>Hotel Reservation System</h1><p>Search rooms, book stays, and manage reservations online.</p>" +
                "<div class=\"actions\"><a href=\"/search\">Search Rooms</a><a href=\"/bookings\">My Bookings</a></div></div>" +
                searchSummary(hotel);
        sendHtml(exchange, 200, page("Home", content));
    }

    private static void handleSearch(HttpExchange exchange, HotelSystem hotel) throws IOException {
        if (exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            Map<String, String> form = parseForm(exchange);
            String category = form.getOrDefault("category", "Any");
            String available = hotel.searchRooms(category);
            sendHtml(exchange, 200, page("Search Results", available));
            return;
        }

        String content = "<div class=\"card\"><h2>Find the perfect room</h2>" +
                "<form method=\"post\" action=\"/search\">" +
                "<label>Room Category</label><select name=\"category\">" +
                "<option>Any</option><option>Standard</option><option>Deluxe</option><option>Suite</option></select>" +
                "<button type=\"submit\">Search Rooms</button></form></div>";
        sendHtml(exchange, 200, page("Search", content));
    }

    private static void handleBook(HttpExchange exchange, HotelSystem hotel) throws IOException {
        if (exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            Map<String, String> form = parseForm(exchange);
            String roomId = form.getOrDefault("roomId", "");
            String guestName = form.getOrDefault("guestName", "");
            String status = hotel.bookRoom(roomId, guestName);
            sendHtml(exchange, 200, page("Booking Result", "<p>" + escapeHtml(status) + "</p><p><a href=\"/bookings\">View Bookings</a></p>"));
            return;
        }

        String content = "<div class=\"card\"><h2>Book a Room</h2>" +
                bookingForm(hotel) + "</div>";
        sendHtml(exchange, 200, page("Book Room", content));
    }

    private static void handleCancel(HttpExchange exchange, HotelSystem hotel) throws IOException {
        if (exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            Map<String, String> form = parseForm(exchange);
            String bookingId = form.getOrDefault("bookingId", "");
            String result = hotel.cancelBooking(bookingId);
            sendHtml(exchange, 200, page("Cancel Booking", "<p>" + escapeHtml(result) + "</p><p><a href=\"/bookings\">My Bookings</a></p>"));
            return;
        }

        String content = "<div class=\"card\"><h2>Cancel Reservation</h2>" +
                cancelForm(hotel) + "</div>";
        sendHtml(exchange, 200, page("Cancel Booking", content));
    }

    private static void handleBookings(HttpExchange exchange, HotelSystem hotel) throws IOException {
        String content = "<div class=\"card\"><h2>My Reservations</h2>" + bookingsTable(hotel) + "</div>";
        sendHtml(exchange, 200, page("Bookings", content));
    }

    private static String page(String title, String body) {
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>" + escapeHtml(title) + "</title>" +
                "<style>body{margin:0;font-family:'Times New Roman',serif;background:#f4f8ff;color:#112240;}header{background:#1d4d8b;color:#fff;padding:24px 32px;text-align:center;}" +
                "nav{display:flex;justify-content:center;gap:16px;padding:16px 0;background:#ffffff;}nav a{color:#1d4d8b;text-decoration:none;font-weight:700;}main{max-width:1080px;margin:24px auto;padding:0 24px;}" +
                ".hero{background:linear-gradient(135deg,#1f54a0,#66a0ff);color:#fff;border-radius:24px;padding:36px;text-align:center;box-shadow:0 20px 80px rgba(24,68,135,0.18);} .actions{display:flex;justify-content:center;gap:12px;margin-top:24px;flex-wrap:wrap;} .actions a{background:#fff;color:#1d4d8b;padding:14px 26px;border-radius:999px;text-decoration:none;font-weight:700;}" +
                ".card{background:#ffffff;border-radius:24px;box-shadow:0 18px 50px rgba(27,61,128,0.08);padding:28px;margin-bottom:24px;} label{display:block;margin-top:18px;font-weight:700;} input,select{width:100%;padding:14px 16px;margin-top:8px;border-radius:14px;border:1px solid #d6e2f2;} button{background:#1d4d8b;color:#fff;border:none;border-radius:14px;padding:14px 22px;margin-top:18px;cursor:pointer;font-weight:700;} table{width:100%;border-collapse:collapse;margin-top:18px;} th,td{padding:16px;border-bottom:1px solid #e3eaf4;text-align:left;} th{background:#f3f7ff;} .footer{text-align:center;padding:18px 0;color:#5b6d8a;font-size:.95rem;}</style></head><body>" +
                "<header><h1>Hotel Reservation System</h1></header><nav><a href=\"/\">Home</a><a href=\"/search\">Search Rooms</a><a href=\"/book\">Book Room</a><a href=\"/bookings\">My Bookings</a><a href=\"/cancel\">Cancel Booking</a></nav><main>" + body + "</main><div class=\"footer\">Simulated reservation system with room categories and booking management.</div></body></html>";
    }

    private static String searchSummary(HotelSystem hotel) {
        return "<div class=\"card\"><h2>Available Rooms</h2>" + hotel.getRoomSummary() + "</div>";
    }

    private static String bookingForm(HotelSystem hotel) {
        StringBuilder builder = new StringBuilder();
        builder.append("<form method=\"post\" action=\"/book\">" +
                "<label>Choose Room</label><select name=\"roomId\">");
        for (Room room : hotel.getRooms()) {
            if (!room.isBooked()) {
                builder.append("<option value=\"").append(room.getId()).append("\">")
                        .append(room.getId()).append(" - ").append(escapeHtml(room.getCategory()))
                        .append(" ($").append(String.format("%.2f", room.getRate())).append(")</option>");
            }
        }
        builder.append("</select><label>Guest Name</label><input name=\"guestName\" required>" +
                "<button type=\"submit\">Reserve Room</button></form>");
        return builder.toString();
    }

    private static String cancelForm(HotelSystem hotel) {
        StringBuilder builder = new StringBuilder();
        builder.append("<form method=\"post\" action=\"/cancel\">" +
                "<label>Select Booking</label><select name=\"bookingId\">");
        for (Booking booking : hotel.getBookings()) {
            builder.append("<option value=\"").append(booking.getId()).append("\">")
                    .append(booking.getId()).append(" - ").append(escapeHtml(booking.getGuestName()))
                    .append(" (Room ").append(booking.getRoomId()).append(")</option>");
        }
        builder.append("</select><button type=\"submit\">Cancel Reservation</button></form>");
        return builder.toString();
    }

    private static String bookingsTable(HotelSystem hotel) {
        StringBuilder builder = new StringBuilder();
        builder.append("<table><thead><tr><th>Booking ID</th><th>Guest</th><th>Room</th><th>Category</th><th>Nights</th><th>Total</th></tr></thead><tbody>");
        for (Booking booking : hotel.getBookings()) {
            builder.append("<tr><td>").append(booking.getId()).append("</td>")
                    .append("<td>").append(escapeHtml(booking.getGuestName())).append("</td>")
                    .append("<td>").append(booking.getRoomId()).append("</td>")
                    .append("<td>").append(escapeHtml(booking.getCategory())).append("</td>")
                    .append("<td>").append(booking.getNights()).append("</td>")
                    .append("<td>$").append(String.format("%.2f", booking.getTotalCost())).append("</td></tr>");
        }
        builder.append("</tbody></table>");
        return builder.toString();
    }

    private static Map<String, String> parseForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parseQuery(body);
    }

    private static Map<String, String> parseQuery(String query) throws IOException {
        Map<String, String> result = new HashMap<>();
        if (query == null || query.isEmpty()) return result;
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                result.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8), URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
            }
        }
        return result;
    }

    private static void sendHtml(HttpExchange exchange, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
}
