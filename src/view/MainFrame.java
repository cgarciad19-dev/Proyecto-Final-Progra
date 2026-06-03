package view;

import controller.SpreadsheetController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

/**
 * Ventana principal de la hoja de cálculo.
 *
 * Layout:
 *   - Barra de menú (Archivo, Hoja)
 *   - Centro: SpreadsheetPanel (cuadrícula)
 *   - Sur:    pestañas de hojas (JTabbedPane-like con botones)
 */
public class MainFrame extends JFrame {

    private final SpreadsheetController controller;
    private SpreadsheetPanel            spreadsheetPanel;
    private JPanel                      tabBar;

    private static final Color COLOR_TAB_ACTIVE   = new Color(52, 73, 94);
    private static final Color COLOR_TAB_INACTIVE = new Color(189, 195, 199);
    private static final Color COLOR_TAB_FG       = Color.WHITE;
    private static final Color COLOR_BG           = new Color(236, 240, 241);

    public MainFrame() {
        controller = new SpreadsheetController();
        initFrame();
        buildMenuBar();
        buildCenter();
        buildTabBar();
        refreshTabBar();
    }

    // ─── Inicialización del frame ─────────────────────────────────────────────

    private void initFrame() {
        setTitle("Hoja Electrónica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setBackground(COLOR_BG);
        getContentPane().setLayout(new BorderLayout());
    }

    // ─── Menú ─────────────────────────────────────────────────────────────────

    private void buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(44, 62, 80));

        // ── Menú Archivo ──────────────────────────────────────────────────────
        JMenu menuArchivo = darkMenu("Archivo");

        JMenuItem miGuardar = darkItem("Guardar  (Ctrl+S)");
        miGuardar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        miGuardar.addActionListener(e -> guardarArchivo());

        JMenuItem miAbrir = darkItem("Abrir    (Ctrl+O)");
        miAbrir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        miAbrir.addActionListener(e -> abrirArchivo());

        JMenuItem miTablaHash = darkItem("Tabla Hash...");
        miTablaHash.addActionListener(e -> abrirTablaHash());

        JMenuItem miSalir = darkItem("Salir");
        miSalir.addActionListener(e -> System.exit(0));

        menuArchivo.add(miGuardar);
        menuArchivo.add(miAbrir);
        menuArchivo.addSeparator();
        menuArchivo.add(miTablaHash);
        menuArchivo.addSeparator();
        menuArchivo.add(miSalir);

        // ── Menú Hoja ─────────────────────────────────────────────────────────
        JMenu menuHoja = darkMenu("Hoja");

        JMenuItem miNueva = darkItem("Nueva hoja");
        miNueva.addActionListener(e -> nuevaHoja());

        JMenuItem miRenombrar = darkItem("Renombrar hoja...");
        miRenombrar.addActionListener(e -> renombrarHoja());

        JMenuItem miEliminar = darkItem("Eliminar hoja");
        miEliminar.addActionListener(e -> eliminarHoja());

        menuHoja.add(miNueva);
        menuHoja.add(miRenombrar);
        menuHoja.add(miEliminar);

        menuBar.add(menuArchivo);
        menuBar.add(menuHoja);
        setJMenuBar(menuBar);
    }

    private JMenu darkMenu(String text) {
        JMenu m = new JMenu(text);
        m.setForeground(Color.BLACK);
        m.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return m;
    }

    private JMenuItem darkItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return item;
    }

    // ─── Panel central ────────────────────────────────────────────────────────

    private void buildCenter() {
        spreadsheetPanel = new SpreadsheetPanel(controller);
        getContentPane().add(spreadsheetPanel, BorderLayout.CENTER);
    }

    // ─── Barra de pestañas ────────────────────────────────────────────────────

    private void buildTabBar() {
        tabBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 3));
        tabBar.setBackground(new Color(44, 62, 80));
        tabBar.setPreferredSize(new Dimension(getWidth(), 32));
        getContentPane().add(tabBar, BorderLayout.SOUTH);
    }

    private void refreshTabBar() {
        tabBar.removeAll();
        String[] names = controller.getSheetNames();
        int      active = controller.getActiveSheetIndex();

        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            JButton btn = new JButton(names[i]);
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
            btn.setFont(new Font("SansSerif", i == active ? Font.BOLD : Font.PLAIN, 12));
            btn.setBackground(i == active ? new Color(41, 128, 185) : new Color(25, 60, 120));
            btn.setForeground(Color.WHITE);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                controller.setActiveSheet(idx);
                refreshTabBar();
                spreadsheetPanel.refresh();
            });
            tabBar.add(btn);
        }

        // Botón "+"
        JButton btnPlus = new JButton("+");
        btnPlus.setFocusPainted(false);
        btnPlus.setBackground(new Color(39, 174, 96));
        btnPlus.setForeground(Color.WHITE);
        btnPlus.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnPlus.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
        btnPlus.setToolTipText("Nueva hoja");
        btnPlus.addActionListener(e -> nuevaHoja());
        tabBar.add(btnPlus);

        tabBar.revalidate();
        tabBar.repaint();
    }

    // ─── Acciones del menú ────────────────────────────────────────────────────

    private void nuevaHoja() {
        String nombre = JOptionPane.showInputDialog(this,
            "Nombre de la nueva hoja:", "Nueva hoja", JOptionPane.PLAIN_MESSAGE);
        if (nombre == null || nombre.trim().isEmpty()) return;
        controller.addSheet(nombre.trim());
        refreshTabBar();
        spreadsheetPanel.refresh();
    }

    private void renombrarHoja() {
        String actual = controller.getActiveSheet().getName();
        String nuevo  = JOptionPane.showInputDialog(this,
            "Nuevo nombre para \"" + actual + "\":", actual);
        if (nuevo == null || nuevo.trim().isEmpty()) return;
        controller.getSheets().renameSheet(controller.getActiveSheetIndex(), nuevo.trim());
        refreshTabBar();
    }

    private void eliminarHoja() {
        if (controller.getSheets().getSize() <= 1) {
            JOptionPane.showMessageDialog(this,
                "No se puede eliminar la única hoja.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar la hoja \"" + controller.getActiveSheet().getName() + "\"?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        controller.removeSheet(controller.getActiveSheetIndex());
        refreshTabBar();
        spreadsheetPanel.refresh();
    }

    // ─── Guardar / Abrir (CSV simple) ─────────────────────────────────────────

    private void guardarArchivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar hoja");
        chooser.setSelectedFile(new File(controller.getActiveSheet().getName() + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            int rows = controller.getActiveSheet().getRows();
            int cols = controller.getActiveSheet().getCols();
            for (int r = 0; r < rows; r++) {
                StringBuilder line = new StringBuilder();
                for (int c = 0; c < cols; c++) {
                    if (c > 0) line.append(",");
                    String raw = controller.getRawValue(r, c);
                    // Escapar comas y comillas
                    if (raw.contains(",") || raw.contains("\""))
                        raw = "\"" + raw.replace("\"", "\"\"") + "\"";
                    line.append(raw);
                }
                pw.println(line);
            }
            JOptionPane.showMessageDialog(this, "Guardado en:\n" + file.getAbsolutePath(),
                "Guardado", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirArchivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Abrir CSV");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            // Crear nueva hoja con el nombre del archivo
            String name = file.getName().replaceAll("\\.csv$", "");
            controller.addSheet(name);

            String line;
            int row = 0;
            while ((line = br.readLine()) != null && row < controller.getActiveSheet().getRows()) {
                String[] cells = line.split(",", -1);
                for (int col = 0; col < cells.length && col < controller.getActiveSheet().getCols(); col++) {
                    String val = cells[col].trim().replaceAll("^\"|\"$", "").replace("\"\"", "\"");
                    if (!val.isEmpty()) controller.setCellValue(row, col, val);
                }
                row++;
            }
            refreshTabBar();
            spreadsheetPanel.refresh();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al abrir: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ─── Ventana de Tabla Hash ────────────────────────────────────────────────

    private void abrirTablaHash() {
        JDialog dialog = new JDialog(this, "Tabla Hash", false);
        dialog.setSize(900, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JLabel titulo = new JLabel("  Tabla Hash  —  h(k) = k MOD n", SwingConstants.LEFT);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        titulo.setOpaque(true);
        titulo.setBackground(new Color(52, 73, 94));
        titulo.setForeground(Color.WHITE);
        titulo.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        dialog.add(titulo, BorderLayout.NORTH);

        dialog.add(new HashTablePanel(), BorderLayout.CENTER);
        dialog.setVisible(true);
    }
}