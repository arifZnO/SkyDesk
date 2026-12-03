import java.util.ArrayList;
import java.util.List;

public class AirlineSystem {
    private List<Aircraft> aircraftFleet;
    private List<Flight> flights;
    private List<Passenger> passengers;
    private List<Booking> bookings;
    private Admin admin;
    private int bookingCounter = 1001;

    public AirlineSystem() {
        aircraftFleet = new ArrayList<>();
        flights = new ArrayList<>();
        passengers = new ArrayList<>();
        bookings = new ArrayList<>();
        seedInitialData();
    }

    private void seedInitialData() {
        admin = new Admin("ADM-01", "System Admin", "admin@skyline.com", "555-0100", "EMP99");

        Aircraft a1 = new Aircraft("AC-737", "Boeing 737-800", 10, 6);
        Aircraft a2 = new Aircraft("AC-350", "Airbus A350-900", 12, 6);
        aircraftFleet.add(a1);
        aircraftFleet.add(a2);

        Flight f1 = new Flight("BG-101", "Biman Bangladesh", "Dhaka (DAC)", "London (LHR)", "2026-12-05 09:30", 520.0, a2);
        Flight f2 = new Flight("EK-585", "Emirates", "Dhaka (DAC)", "Dubai (DXB)", "2026-12-05 14:15", 340.0, a1);
        Flight f3 = new Flight("QR-639", "Qatar Airways", "Dhaka (DAC)", "Doha (DOH)", "2026-12-06 03:45", 310.0, a1);
        flights.add(f1);
        flights.add(f2);
        flights.add(f3);

        Passenger p1 = new Passenger("PAX-1", "Ariful Islam", "ariful@example.com", "01700-000001", "P9876543");
        Passenger p2 = new Passenger("PAX-2", "Nadia Rahman", "nadia@example.com", "01700-000002", "P1234567");
        passengers.add(p1);
        passengers.add(p2);

        try {
            bookSeat(p1, f1, "3A");
            bookSeat(p2, f2, "6C");
        } catch (Exception ignored) {}
    }

    public Booking bookSeat(Passenger passenger, Flight flight, String seatNumber) throws SeatAlreadyBookedException {
        if (flight.getStatus() == FlightStatus.CANCELLED) {
            throw new IllegalStateException("Cannot book a cancelled flight.");
        }
        Seat seat = flight.findSeat(seatNumber);
        if (seat == null) {
            throw new IllegalArgumentException("Invalid seat number: " + seatNumber);
        }
        double price = flight.calculateDynamicPrice(seat.getSeatClass());
        seat.assignPassenger(passenger);

        String bookingId = "BK-" + (bookingCounter++);
        Booking booking = new Booking(bookingId, passenger, flight, seat, price);
        bookings.add(booking);
        passenger.receiveNotification("Booking Confirmed [" + bookingId + "]: Flight " + flight.getFlightNumber() +
                " | Seat " + seat.getSeatNumber() + " (" + seat.getSeatClass() + ") | Paid: $" + price);
        return booking;
    }

    public Booking autoBookClass(Passenger passenger, Flight flight, SeatClass seatClass) throws SeatAlreadyBookedException {
        Seat seat = flight.allocateNextAvailableSeat(seatClass);
        if (seat == null) {
            throw new SeatAlreadyBookedException("No available seats in " + seatClass);
        }
        return bookSeat(passenger, flight, seat.getSeatNumber());
    }

    public void cancelBooking(Booking booking) {
        if (booking.getStatus() == BookingStatus.CANCELLED) return;
        booking.getSeat().releaseSeat();
        booking.setStatus(BookingStatus.CANCELLED);
        booking.getPassenger().receiveNotification("Booking Cancelled [" + booking.getBookingId() + "] for Flight " +
                booking.getFlight().getFlightNumber());
    }

    public void rescheduleBooking(Booking booking, Flight newFlight, String newSeatNumber) throws SeatAlreadyBookedException {
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Cancelled booking cannot be rescheduled.");
        }
        Seat newSeat = newFlight.findSeat(newSeatNumber);
        if (newSeat == null) {
            throw new IllegalArgumentException("Invalid seat: " + newSeatNumber);
        }
        double newPrice = newFlight.calculateDynamicPrice(newSeat.getSeatClass());
        newSeat.assignPassenger(booking.getPassenger());

        booking.getSeat().releaseSeat();
        booking.setFlight(newFlight);
        booking.setSeat(newSeat);
        booking.setPricePaid(newPrice);
        booking.setStatus(BookingStatus.RESCHEDULED);

        booking.getPassenger().receiveNotification("Booking Rescheduled [" + booking.getBookingId() + "]: New Flight " +
                newFlight.getFlightNumber() + " | Seat " + newSeatNumber + " | New Fare: $" + newPrice);
    }

    public void checkInPassenger(Booking booking) {
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Cannot check in a cancelled booking.");
        }
        if (booking.getFlight().getStatus() == FlightStatus.CANCELLED) {
            throw new IllegalStateException("Flight is cancelled.");
        }
        booking.setStatus(BookingStatus.CHECKED_IN);
        booking.getPassenger().receiveNotification("Checked-In [" + booking.getBookingId() + "]: Boarding Pass issued for " +
                booking.getFlight().getFlightNumber() + ", Seat " + booking.getSeat().getSeatNumber());
    }

    public void updateFlightStatusAndNotify(Flight flight, FlightStatus newStatus, String newTime, String note) {
        if (newTime != null && !newTime.trim().isEmpty()) {
            flight.setDepartureTime(newTime.trim());
        }
        flight.updateStatus(newStatus, note);

        for (Booking b : bookings) {
            if (b.getFlight().equals(flight) && b.getStatus() != BookingStatus.CANCELLED) {
                b.getPassenger().receiveNotification("ALERT for Flight " + flight.getFlightNumber() +
                        ": Status changed to " + newStatus + " (" + note + "). Departure: " + flight.getDepartureTime());
            }
        }
    }

    public void addFlight(Flight flight) { flights.add(flight); }
    public void addAircraft(Aircraft aircraft) { aircraftFleet.add(aircraft); }
    public void addPassenger(Passenger passenger) { passengers.add(passenger); }

    public List<Aircraft> getAircraftFleet() { return aircraftFleet; }
    public List<Flight> getFlights() { return flights; }
    public List<Passenger> getPassengers() { return passengers; }
    public List<Booking> getBookings() { return bookings; }
    public Admin getAdmin() { return admin; }
}
