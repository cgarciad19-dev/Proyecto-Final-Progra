package view;

import controller.SpreadsheetController;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Panel principal que muestra la cuadrícula de la hoja activa.
 */
public class SpreadsheetPanel extends JPanel {

    private static final Color COLOR_HEADER_BG  = new Color(52, 73, 94);
    private static final Color COLOR_HEADER_FG  = Color.WHITE;
    private static final Color COLOR_CELL_BG    = Color.WHITE;
    private static final Color COLOR_CELL_ALT   = new Color(245, 247, 250);
    private static final Color COLOR_SELECTED   = new Color(204, 229, 255);
    private static final Color COLOR_GRID       = new Color(210, 215, 220);
    private static final Color COLOR_FORMULA_BG = new Color(255, 252, 235);

    private final SpreadsheetController controller;
    private JTable                       table;
    private SpreadsheetTableModel        tableModel;
    private JTextField                   formulaBar;
    private JLabel                       cellLabel;

    public SpreadsheetPanel(SpreadsheetController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        buildFormulaBar();
        buildTable();
    }

    private void buildFormulaBar() {
        JPanel bar = new JPanel(new BorderLayout(4, 0));
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_GRID),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        bar.setBackground(new Color(240, 242, 245));

        cellLabel = new JLabel("A1");
        cellLabel.setPreferredSize(new Dimension(50, 24));
        cellLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        cellLabel.setHorizontalAlignment(SwingConstants.CENTER);
        cellLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_GRID),
            BorderFactory.createEmptyBorder(2, 4, 2, 4)
        ));

        formulaBar = new JTextField();
        formulaBar.setFont(new Font("Monospaced", Font.PLAIN, 13));
        formulaBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_GRID),
            BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));
        formulaBar.addActionListener(e -> commitFormulaBar());

        bar.add(cellLabel, BorderLayout.WEST);
        bar.add(formulaBar, BorderLayout.CENTER);
        add(bar, BorderLayout.NORTH);
    }

    private void buildTable() {
        tableModel = new SpreadsheetTableModel();
        table = new JTable(tableModel);

        table.setRowHeight(22);
        table.setGridColor(COLOR_GRID);
        table.setSelectionBackground(COLOR_SELECTED);
        table.setSelectionForeground(Color.BLACK);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowSelectionAllowed(false);
        table.setCellSelectionEnabled(true);


        JTableHeader header = table.getTableHeader();
        header.setBackground(COLOR_HEADER_BG);
        header.setForeground(Color.BLACK);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(header.getWidth(), 24));
        header.setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        for (int c = 1; c < table.getColumnCount(); c++)
            table.getColumnModel().getColumn(c).setPreferredWidth(90);

        table.setDefaultRenderer(Object.class, new SpreadsheetCellRenderer());
        table.setDefaultEditor(Object.class, new SpreadsheetCellEditor());

        table.getSelectionModel().addListSelectionListener(e -> updateFormulaBar());
        table.getColumnModel().getSelectionModel().addListSelectionListener(e -> updateFormulaBar());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);


    }

    public void refresh() {
        tableModel.fireTableDataChanged();
        updateFormulaBar();
    }

    private void updateFormulaBar() {
        int row = table.getSelectedRow();
        int col = table.getSelectedColumn() - 1;
        if (row < 0 || col < 0) return;
        cellLabel.setText(toColLetter(col) + (row + 1));
        formulaBar.setText(controller.getRawValue(row, col));
    }

    private void commitFormulaBar() {
        int row = table.getSelectedRow();
        int col = table.getSelectedColumn() - 1;
        if (row < 0 || col < 0) return;
        controller.setCellValue(row, col, formulaBar.getText());
        tableModel.fireTableCellUpdated(row, col + 1);
        table.requestFocus();
    }

    private String toColLetter(int col) {
        StringBuilder sb = new StringBuilder();
        col++;
        while (col > 0) { col--; sb.insert(0, (char)('A' + col % 26)); col /= 26; }
        return sb.toString();
    }

    // ── Modelo ────────────────────────────────────────────────────────────────
    private class SpreadsheetTableModel extends AbstractTableModel {
        public int getRowCount()    { return controller.getActiveSheet().getRows(); }
        public int getColumnCount() { return controller.getActiveSheet().getCols() + 1; }
        public String getColumnName(int col) { return col == 0 ? "" : toColLetter(col - 1); }
        public Object getValueAt(int row, int col) {
            return col == 0 ? String.valueOf(row + 1) : controller.getDisplayValue(row, col - 1);
        }
        public boolean isCellEditable(int row, int col) { return col > 0; }
        public void setValueAt(Object value, int row, int col) {
            if (col == 0) return;
            controller.setCellValue(row, col - 1, value == null ? "" : value.toString());
            fireTableDataChanged();
            formulaBar.setText(controller.getRawValue(row, col - 1));
        }
    }

    // ── Renderer ──────────────────────────────────────────────────────────────
    private class SpreadsheetCellRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(
                JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
            if (col == 0) {
                setBackground(COLOR_HEADER_BG); setForeground(COLOR_HEADER_FG);
                setFont(getFont().deriveFont(Font.BOLD));
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
            } else {
                if (isSelected) {
                    setBackground(COLOR_SELECTED);
                } else {
                    String raw = controller.getRawValue(row, col - 1);
                    setBackground((raw != null && raw.startsWith("="))
                        ? COLOR_FORMULA_BG
                        : (row % 2 == 0 ? COLOR_CELL_BG : COLOR_CELL_ALT));
                }
                setForeground(Color.BLACK);
                setFont(new Font("SansSerif", Font.PLAIN, 13));
                String text = value == null ? "" : value.toString();
                try { Double.parseDouble(text); setHorizontalAlignment(SwingConstants.RIGHT); }
                catch (NumberFormatException e) { setHorizontalAlignment(SwingConstants.LEFT); }
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            }
            return this;
        }
    }

    // ── Editor ────────────────────────────────────────────────────────────────
    private class SpreadsheetCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JTextField field = new JTextField();
        public SpreadsheetCellEditor() {
            field.setFont(new Font("Monospaced", Font.PLAIN, 13));
            field.setBorder(BorderFactory.createLineBorder(new Color(66, 133, 244), 2));
            field.addActionListener(e -> stopCellEditing());
            field.addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ESCAPE) cancelCellEditing();
                }
            });
        }
        public Component getTableCellEditorComponent(
                JTable t, Object value, boolean isSelected, int row, int col) {
            field.setText(controller.getRawValue(row, col - 1));
            field.selectAll();
            return field;
        }
        public Object getCellEditorValue() { return field.getText(); }
    }
}