public class Booking {
    private String bookingId;
    private Passenger passenger;
    private Flight flight;
    private Seat seat;
    private double pricePaid;
    private BookingStatus status;

    public Booking(String bookingId, Passenger passenger, Flight flight, Seat seat, double pricePaid) {
        this.bookingId = bookingId;
        this.passenger = passenger;
        this.flight = flight;
        this.seat = seat;
        this.pricePaid = pricePaid;
        this.status = BookingStatus.CONFIRMED;
    }

    public String getBookingId() { return bookingId; }
    public Passenger getPassenger() { return passenger; }
    public Flight getFlight() { return flight; }
    public Seat getSeat() { return seat; }
    public double getPricePaid() { return pricePaid; }
    public BookingStatus getStatus() { return status; }

    public void setFlight(Flight flight) { this.flight = flight; }
    public void setSeat(Seat seat) { this.seat = seat; }
    public void setPricePaid(double pricePaid) { this.pricePaid = pricePaid; }
    public void setStatus(BookingStatus status) { this.status = status; }
}
