package model;

/**
 * Representa una hoja individual dentro del libro de cálculo.
 * Contiene un nombre y su propia matriz ortogonal de celdas.
 */
public class Sheet {

    // ─── Configuración por defecto ────────────────────────────────────────────
    public static final int DEFAULT_ROWS = 50;
    public static final int DEFAULT_COLS = 26; // columnas A–Z

    // ─── Campos ──────────────────────────────────────────────────────────────
    private String          name;
    private OrtogonalMatrix matrix;

    // ─── Constructores ───────────────────────────────────────────────────────

    public Sheet(String name) {
        this(name, DEFAULT_ROWS, DEFAULT_COLS);
    }

    public Sheet(String name, int rows, int cols) {
        this.name   = name;
        this.matrix = new OrtogonalMatrix(rows, cols);
    }

    // ─── Delegación a la matriz ──────────────────────────────────────────────

    public Cell getCell(int row, int col)                     { return matrix.getCell(row, col); }
    public void setCell(int row, int col, String value)       { matrix.setCell(row, col, value); }
    public void setCellNumeric(int row, int col, double val)  { matrix.setCellNumericValue(row, col, val); }

    // ─── Getters / Setters ───────────────────────────────────────────────────

    public String          getName()           { return name; }
    public void            setName(String n)   { this.name = n; }
    public OrtogonalMatrix getMatrix()         { return matrix; }
    public int             getRows()           { return matrix.getRows(); }
    public int             getCols()           { return matrix.getCols(); }

    /**
     * Convierte un índice de columna (0-based) en letra(s): 0→A, 1→B, …, 25→Z
     */
    public static String colIndexToLetter(int col) {
        StringBuilder sb = new StringBuilder();
        col++; // 1-based para el algoritmo
        while (col > 0) {
            col--;
            sb.insert(0, (char) ('A' + col % 26));
            col /= 26;
        }
        return sb.toString();
    }

    /**
     * Convierte letra(s) de columna a índice 0-based: A→0, B→1, …, Z→25
     */
    public static int colLetterToIndex(String letters) {
        letters = letters.toUpperCase();
        int result = 0;
        for (char ch : letters.toCharArray()) {
            result = result * 26 + (ch - 'A' + 1);
        }
        return result - 1;
    }

    @Override
    public String toString() {
        return "Hoja[" + name + "]\n" + matrix.toString();
    }
}