import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {}

            UIManager.put("control", new Color(241, 245, 249));
            UIManager.put("nimbusBase", new Color(15, 23, 42));
            UIManager.put("nimbusFocus", new Color(2, 132, 199));

            AirlineSystem system = new AirlineSystem();
            Ui app = new Ui(system);
            app.setVisible(true);
        });
    }
}