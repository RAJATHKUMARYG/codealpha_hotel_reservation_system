public class Booking {
    private static int nextId = 1;

    private final String id;
    private final String roomId;
    private final String guestName;
    private final String category;
    private final double rate;
    private final int nights;

    public Booking(String roomId, String guestName, String category, double rate, int nights) {
        this.id = String.format("B%03d", nextId++);
        this.roomId = roomId;
        this.guestName = guestName;
        this.category = category;
        this.rate = rate;
        this.nights = nights;
    }

    public String getId() {
        return id;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getCategory() {
        return category;
    }

    public int getNights() {
        return nights;
    }

    public double getTotalCost() {
        return rate * nights;
    }
}
