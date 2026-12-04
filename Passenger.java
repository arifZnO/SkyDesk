import java.util.ArrayList;
import java.util.List;

public class Passenger extends Person implements Notifiable {
    private String passportNumber;
    private List<String> notifications;

    public Passenger(String id, String name, String email, String phone, String passportNumber) {
        super(id, name, email, phone);
        this.passportNumber = passportNumber;
        this.notifications = new ArrayList<>();
    }

    public String getPassportNumber() { return passportNumber; }
    public List<String> getNotifications() { return notifications; }

    @Override
    public void receiveNotification(String message) {
        notifications.add(message);
    }

    @Override
    public String getRole() {
        return "Passenger";
    }
}
