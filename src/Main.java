import view.MainFrame;
import javax.swing.*;

/**
 * Punto de entrada de la aplicación.
 * Lanza la ventana principal en el Event Dispatch Thread de Swing.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}