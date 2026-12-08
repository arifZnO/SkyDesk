import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Theme colours must be set before the look & feel is applied
            UIManager.put("control", new Color(241, 245, 249));
            UIManager.put("nimbusBase", new Color(51, 65, 85));
            UIManager.put("nimbusFocus", new Color(2, 132, 199));
            UIManager.put("defaultFont", new Font("SansSerif", Font.PLAIN, 13));

            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {}

            AirlineSystem system = new AirlineSystem();
            Ui app = new Ui(system);
            app.setVisible(true);
        });
    }
}
