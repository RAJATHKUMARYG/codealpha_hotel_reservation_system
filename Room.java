public class Room {
    private final String id;
    private final String category;
    private final double rate;
    private final int occupancy;
    private boolean booked;

    public Room(String id, String category, double rate, int occupancy) {
        this.id = id;
        this.category = category;
        this.rate = rate;
        this.occupancy = occupancy;
        this.booked = false;
    }

    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public double getRate() {
        return rate;
    }

    public int getOccupancy() {
        return occupancy;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }
}
