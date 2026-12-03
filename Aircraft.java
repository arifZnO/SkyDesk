import java.util.ArrayList;
import java.util.List;

public class Aircraft {
    private String aircraftId;
    private String model;
    private int totalRows;
    private int seatsPerRow;
    private List<Seat> seatTemplate;

    public Aircraft(String aircraftId, String model, int totalRows, int seatsPerRow) {
        this.aircraftId = aircraftId;
        this.model = model;
        this.totalRows = totalRows;
        this.seatsPerRow = seatsPerRow;
        this.seatTemplate = generateSeats();
    }

    public List<Seat> generateSeats() {
        List<Seat> seats = new ArrayList<>();
        char[] letters = {'A', 'B', 'C', 'D', 'E', 'F'};
        for (int row = 1; row <= totalRows; row++) {
            SeatClass sClass;
            if (row <= 2) {
                sClass = SeatClass.FIRST_CLASS;
            } else if (row <= 5) {
                sClass = SeatClass.BUSINESS;
            } else {
                sClass = SeatClass.ECONOMY;
            }
            for (int col = 0; col < seatsPerRow && col < letters.length; col++) {
                seats.add(new Seat(row + "" + letters[col], sClass));
            }
        }
        return seats;
    }

    public String getAircraftId() { return aircraftId; }
    public String getModel() { return model; }
    public int getTotalRows() { return totalRows; }
    public int getSeatsPerRow() { return seatsPerRow; }
    public int getCapacity() { return totalRows * seatsPerRow; }

    @Override
    public String toString() {
        return model + " [" + aircraftId + "]";
    }
}
