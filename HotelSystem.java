import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class HotelSystem {
    private final List<Room> rooms = new ArrayList<>();
    private final Map<String, Booking> bookings = new HashMap<>();

    public HotelSystem() {
        rooms.add(new Room("R101", "Standard", 120.00, 3));
        rooms.add(new Room("R102", "Standard", 120.00, 3));
        rooms.add(new Room("R201", "Deluxe", 180.00, 2));
        rooms.add(new Room("R202", "Deluxe", 180.00, 2));
        rooms.add(new Room("R301", "Suite", 320.00, 1));
        rooms.add(new Room("R302", "Suite", 320.00, 1));
    }

    public List<Room> getRooms() {
        return new ArrayList<>(rooms);
    }

    public List<Booking> getBookings() {
        return new ArrayList<>(bookings.values());
    }

    public String getRoomSummary() {
        StringBuilder builder = new StringBuilder();
        builder.append("<ul>");
        for (Room room : rooms) {
            builder.append("<li>").append(room.getId()).append(" — ").append(room.getCategory())
                    .append(" ($").append(String.format("%.2f", room.getRate())).append(") ")
                    .append(room.isBooked() ? "<strong>Booked</strong>" : "<strong>Available</strong>")
                    .append("</li>");
        }
        builder.append("</ul>");
        return builder.toString();
    }

    public String searchRooms(String category) {
        List<Room> result = rooms.stream()
                .filter(room -> !room.isBooked())
                .filter(room -> category.equals("Any") || room.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());

        if (result.isEmpty()) {
            return "<div class=\"card\"><p>No available rooms match your selection.</p></div>";
        }

        StringBuilder builder = new StringBuilder();
        builder.append("<div class=\"card\"><h2>Available Rooms</h2><table><thead><tr><th>Room</th><th>Category</th><th>Rate</th><th>Occupancy</th></tr></thead><tbody>");
        for (Room room : result) {
            builder.append("<tr><td>").append(room.getId()).append("</td><td>")
                    .append(room.getCategory()).append("</td><td>$").append(String.format("%.2f", room.getRate()))
                    .append("</td><td>").append(room.getOccupancy()).append(" guests</td></tr>");
        }
        builder.append("</tbody></table></div>");
        return builder.toString();
    }

    public String bookRoom(String roomId, String guestName) {
        Room room = rooms.stream().filter(r -> r.getId().equals(roomId)).findFirst().orElse(null);
        if (room == null) {
            return "Room not found.";
        }
        if (room.isBooked()) {
            return "Room is already booked.";
        }
        if (guestName == null || guestName.isBlank()) {
            return "Guest name is required.";
        }

        Booking booking = new Booking(roomId, guestName, room.getCategory(), room.getRate(), room.getOccupancy());
        bookings.put(booking.getId(), booking);
        room.setBooked(true);
        return "Booking confirmed: " + booking.getId() + " for " + escapeHtml(guestName) + ".";
    }

    public String cancelBooking(String bookingId) {
        Booking booking = bookings.remove(bookingId);
        if (booking == null) {
            return "Booking ID not found.";
        }
        rooms.stream().filter(room -> room.getId().equals(booking.getRoomId())).findFirst().ifPresent(room -> room.setBooked(false));
        return "Booking " + bookingId + " has been canceled.";
    }

    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
}
