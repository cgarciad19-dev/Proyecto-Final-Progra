import view.VentanaPrincipal;
import controller.ExcelController;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                VentanaPrincipal vista = new VentanaPrincipal();
                new ExcelController(vista);
                vista.setVisible(true);
            }
        });
    }
}