public class Seat {
    private String seatNumber;
    private SeatClass seatClass;
    private boolean booked;
    private Passenger bookedBy;

    public Seat(String seatNumber, SeatClass seatClass) {
        this.seatNumber = seatNumber;
        this.seatClass = seatClass;
        this.booked = false;
        this.bookedBy = null;
    }

    public String getSeatNumber() { return seatNumber; }
    public SeatClass getSeatClass() { return seatClass; }
    public boolean isBooked() { return booked; }
    public Passenger getBookedBy() { return bookedBy; }

    public void assignPassenger(Passenger passenger) throws SeatAlreadyBookedException {
        if (this.booked) {
            throw new SeatAlreadyBookedException("Seat " + seatNumber + " is already occupied.");
        }
        this.booked = true;
        this.bookedBy = passenger;
    }

    public void releaseSeat() {
        this.booked = false;
        this.bookedBy = null;
    }
}
