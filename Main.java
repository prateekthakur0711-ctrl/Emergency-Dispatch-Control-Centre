import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DispatchManager manager = new DispatchManager();
            EmergencyResponseGUI view = new EmergencyResponseGUI();
            AppController controller = new AppController(manager, view);
            view.setVisible(true);
        });
    }
}