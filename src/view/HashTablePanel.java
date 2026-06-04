package view;

import model.HashTable;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class HashTablePanel extends JPanel {

    private static final Color COLOR_HEADER = new Color(52, 73, 94);
    private static final Color COLOR_COL_A  = new Color(232, 245, 233);
    private static final Color COLOR_IDX    = new Color(255, 243, 205);
    private static final Color COLOR_BUCKET = new Color(227, 242, 253);
    private static final Color COLOR_GRID   = new Color(210, 215, 220);

    private HashTable  hashTable;
    private int[]      inputValues;
    private int        inputCount;

    private JTable     table;
    private HashModel  tableModel;
    private JTextField inputField;
    private JSpinner   bucketSpinner;
    private JLabel     statusLabel;

    public HashTablePanel() {
        hashTable   = new HashTable(7);
        inputValues = new int[200];
        inputCount  = 0;
        setLayout(new BorderLayout());
        buildToolbar();
        buildTable();
        buildStatus();
    }

    private void buildToolbar() {
        JPanel tb = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        tb.setBackground(new Color(240, 242, 245));
        tb.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_GRID));

        tb.add(new JLabel("Cubetas (n):"));
        bucketSpinner = new JSpinner(new SpinnerNumberModel(7, 1, 99, 1));
        bucketSpinner.setPreferredSize(new Dimension(60, 26));
        bucketSpinner.addChangeListener(e -> rebuildTable());
        tb.add(bucketSpinner);

        tb.add(Box.createHorizontalStrut(12));
        tb.add(new JLabel("Valor:"));
        inputField = new JTextField(8);
        inputField.setFont(new Font("Monospaced", Font.PLAIN, 13));
        inputField.addActionListener(e -> insertValue());
        tb.add(inputField);

        JButton btnAdd = makeBtn("Agregar", new Color(39, 174, 96));
        btnAdd.addActionListener(e -> insertValue());
        tb.add(btnAdd);

        JButton btnClear = makeBtn("Limpiar", new Color(192, 57, 43));
        btnClear.addActionListener(e -> clearAll());
        tb.add(btnClear);

        add(tb, BorderLayout.NORTH);
    }

    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
        return b;
    }

    private void buildTable() {
        tableModel = new HashModel();
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setGridColor(COLOR_GRID);
        table.setFont(new Font("Monospaced", Font.PLAIN, 13));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setDefaultRenderer(Object.class, new HashCellRenderer());
        table.setEnabled(false);

        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                lbl.setBackground(COLOR_HEADER);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setOpaque(true);
                return lbl;
            }
        });
        header.setPreferredSize(new Dimension(header.getWidth(), 26));
        refreshColWidths();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);
    }

    private void refreshColWidths() {
        if (table == null) return;
        table.getColumnModel().getColumn(0).setPreferredWidth(130);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        for (int i = 2; i < tableModel.getColumnCount(); i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(100);
    }

    private void buildStatus() {
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void insertValue() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;
        try {
            int value = Integer.parseInt(text);
            if (hashTable.contains(value)) {
                statusLabel.setText("El valor " + value + " ya existe.");
                inputField.selectAll(); return;
            }
            if (inputCount >= inputValues.length) {
                int[] bigger = new int[inputValues.length * 2];
                System.arraycopy(inputValues, 0, bigger, 0, inputValues.length);
                inputValues = bigger;
            }
            inputValues[inputCount++] = value;
            hashTable.insert(value);
            tableModel.fireTableDataChanged();
            statusLabel.setText("Insertado: " + value + "  →  cubeta " + hashTable.hash(value));
            inputField.setText("");
            inputField.requestFocus();
        } catch (NumberFormatException ex) {
            statusLabel.setText("Ingresa un número entero válido.");
            inputField.selectAll();
        }
    }

    private void clearAll() {
        hashTable.clear();
        inputCount = 0;
        tableModel.fireTableDataChanged();
        statusLabel.setText("Tabla limpiada.");
    }

    private void rebuildTable() {
        int n = (int) bucketSpinner.getValue();
        int[] saved = new int[inputCount];
        System.arraycopy(inputValues, 0, saved, 0, inputCount);
        hashTable = new HashTable(n);
        inputCount = 0;
        for (int v : saved) { inputValues[inputCount++] = v; hashTable.insert(v); }
        tableModel = new HashModel();
        table.setModel(tableModel);
        table.setDefaultRenderer(Object.class, new HashCellRenderer());
        refreshColWidths();
        tableModel.fireTableDataChanged();
        statusLabel.setText("Reconstruida con n=" + n + " cubetas.");
    }

    // ── Modelo ────────────────────────────────────────────────────────────────
    private class HashModel extends AbstractTableModel {
        private int n() { return hashTable.getN(); }
        public int getRowCount() {
            int max = 0;
            for (int i = 0; i < n(); i++) max = Math.max(max, hashTable.getBucket(i).length);
            return Math.max(inputCount, max);
        }
        public int getColumnCount() { return 2 + n(); }
        public String getColumnName(int col) {
            if (col == 0) return "Columna A (datos)";
            if (col == 1) return "h(k) = k MOD " + n();
            return "Cubeta " + (col - 2);
        }
        public Object getValueAt(int row, int col) {
            if (col == 0) return row < inputCount ? String.valueOf(inputValues[row]) : "";
            if (col == 1) return row < inputCount ? String.valueOf(hashTable.hash(inputValues[row])) : "";
            int[] bucket = hashTable.getBucket(col - 2);
            return row < bucket.length ? String.valueOf(bucket[row]) : "";
        }
    }

    // ── Renderer ──────────────────────────────────────────────────────────────
    private class HashCellRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(
                JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
            String text = value == null ? "" : value.toString();
            setForeground(Color.BLACK);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            setFont(new Font("Monospaced", text.isEmpty() ? Font.PLAIN : Font.BOLD, 13));
            setHorizontalAlignment(SwingConstants.CENTER);
            if (col == 0) setBackground(COLOR_COL_A);
            else if (col == 1) setBackground(COLOR_IDX);
            else setBackground(text.isEmpty() ? Color.WHITE : COLOR_BUCKET);
            return this;
        }
    }
}