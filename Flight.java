import java.util.List;

public class Flight {
    private String flightNumber;
    private String airlineName;
    private String origin;
    private String destination;
    private String departureTime;
    private double basePrice;
    private Aircraft aircraft;
    private List<Seat> seats;
    private FlightStatus status;
    private String statusNote;

    public Flight(String flightNumber, String airlineName, String origin, String destination,
                  String departureTime, double basePrice, Aircraft aircraft) {
        this.flightNumber = flightNumber;
        this.airlineName = airlineName;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.basePrice = basePrice;
        this.aircraft = aircraft;
        this.seats = aircraft.generateSeats();
        this.status = FlightStatus.SCHEDULED;
        this.statusNote = "On Time";
    }

    public double calculateDynamicPrice(SeatClass seatClass) {
        long bookedCount = seats.stream().filter(Seat::isBooked).count();
        double occupancyRate = (double) bookedCount / seats.size();

        double demandMultiplier = 1.0;
        if (occupancyRate >= 0.80) {
            demandMultiplier = 1.45;
        } else if (occupancyRate >= 0.50) {
            demandMultiplier = 1.25;
        } else if (occupancyRate >= 0.25) {
            demandMultiplier = 1.10;
        }

        double price = basePrice * seatClass.getPriceMultiplier() * demandMultiplier;
        return Math.round(price * 100.0) / 100.0;
    }

    public Seat findSeat(String seatNumber) {
        for (Seat s : seats) {
            if (s.getSeatNumber().equalsIgnoreCase(seatNumber)) {
                return s;
            }
        }
        return null;
    }

    public Seat allocateNextAvailableSeat(SeatClass preferredClass) {
        for (Seat s : seats) {
            if (!s.isBooked() && s.getSeatClass() == preferredClass) {
                return s;
            }
        }
        return null;
    }

    public int getAvailableSeatsCount() {
        int count = 0;
        for (Seat s : seats) {
            if (!s.isBooked()) count++;
        }
        return count;
    }

    public String getFlightNumber() { return flightNumber; }
    public String getAirlineName() { return airlineName; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
    public double getBasePrice() { return basePrice; }
    public Aircraft getAircraft() { return aircraft; }
    public List<Seat> getSeats() { return seats; }
    public FlightStatus getStatus() { return status; }
    public String getStatusNote() { return statusNote; }

    public void updateStatus(FlightStatus status, String note) {
        this.status = status;
        this.statusNote = note;
    }

    @Override
    public String toString() {
        return flightNumber + " | " + airlineName + " (" + origin + " -> " + destination + ") @ " + departureTime;
    }
}
