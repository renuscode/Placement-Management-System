package placementpack;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
   

        SwingUtilities.invokeLater(() -> {
            try {
                new LoginMain(); // LoginMain will be part 2
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Startup error: " + e.getMessage());
            }
        });
    }
}

