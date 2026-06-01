package model;

/**
 * Matriz ortogonal (lista enlazada ortogonal) para almacenar celdas.
 *
 * Estructura:
 *   - Cada nodo representa una celda con punteros: right, down, left, up.
 *   - Cabeceras de fila y columna para navegación eficiente.
 *   - Solo se crean nodos para celdas con contenido (sparse matrix).
 *
 *   Ejemplo visual (3x3):
 *
 *       [H0]─[H1]─[H2]         ← cabeceras de columna
 *        │    │    │
 *       [R0]─────────── →      ← cabecera de fila 0
 *        │
 *       [R1]─[A1,1]──── →      ← cabecera de fila 1, nodo en col 1
 *        │    │
 *       [R2]─────────── →
 */
public class OrtogonalMatrix {

    // ─── Nodo interno ────────────────────────────────────────────────────────
    public static class Node {
        public int  row, col;
        public Cell cell;

        public Node right, left, up, down;

        public Node(int row, int col) {
            this.row  = row;
            this.col  = col;
            this.cell = new Cell();
        }
    }

    // ─── Campos ──────────────────────────────────────────────────────────────
    private final int rows;
    private final int cols;

    /** Cabeceras de fila: rowHeaders[i] apunta al primer nodo de la fila i */
    private final Node[] rowHeaders;
    /** Cabeceras de columna: colHeaders[j] apunta al primer nodo de la col j */
    private final Node[] colHeaders;

    // ─── Constructor ─────────────────────────────────────────────────────────

    public OrtogonalMatrix(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        rowHeaders = new Node[rows];
        colHeaders = new Node[cols];
    }

    // ─── Acceso a celdas ─────────────────────────────────────────────────────

    /**
     * Devuelve la celda en (row, col). Si no existe nodo, devuelve celda vacía.
     */
    public Cell getCell(int row, int col) {
        Node node = findNode(row, col);
        return (node != null) ? node.cell : new Cell();
    }

    /**
     * Asigna valor a la celda (row, col).
     * Si el valor es vacío y el nodo existe, lo elimina de la matriz.
     * Si el valor no está vacío, crea o actualiza el nodo.
     */
    public void setCell(int row, int col, String value) {
        checkBounds(row, col);

        if (value == null || value.trim().isEmpty()) {
            removeNode(row, col);
            return;
        }

        Node node = findNode(row, col);
        if (node == null) {
            node = createNode(row, col);
        }
        node.cell.setValue(value);
    }

    /**
     * Asigna el resultado numérico de una fórmula en (row, col).
     */
    public void setCellNumericValue(int row, int col, double value) {
        Node node = findNode(row, col);
        if (node != null) {
            node.cell.setNumericValue(value);
        }
    }

    // ─── Búsqueda de nodo ────────────────────────────────────────────────────

    private Node findNode(int row, int col) {
        Node header = rowHeaders[row];
        if (header == null) return null;

        Node current = header;
        while (current != null) {
            if (current.col == col) return current;
            if (current.col > col)  return null; // pasamos de largo
            current = current.right;
        }
        return null;
    }

    // ─── Creación de nodo ────────────────────────────────────────────────────

    private Node createNode(int row, int col) {
        Node node = new Node(row, col);

        // ── Insertar en la lista de fila ──────────────────────────────────
        Node prevInRow = null;
        Node nextInRow = rowHeaders[row];

        while (nextInRow != null && nextInRow.col < col) {
            prevInRow = nextInRow;
            nextInRow = nextInRow.right;
        }

        node.right = nextInRow;
        node.left  = prevInRow;

        if (prevInRow != null) prevInRow.right = node;
        else                   rowHeaders[row] = node;

        if (nextInRow != null) nextInRow.left = node;

        // ── Insertar en la lista de columna ───────────────────────────────
        Node prevInCol = null;
        Node nextInCol = colHeaders[col];

        while (nextInCol != null && nextInCol.row < row) {
            prevInCol = nextInCol;
            nextInCol = nextInCol.down;
        }

        node.down = nextInCol;
        node.up   = prevInCol;

        if (prevInCol != null) prevInCol.down = node;
        else                   colHeaders[col] = node;

        if (nextInCol != null) nextInCol.up = node;

        return node;
    }

    // ─── Eliminación de nodo ─────────────────────────────────────────────────

    private void removeNode(int row, int col) {
        Node node = findNode(row, col);
        if (node == null) return;

        // Desenlazar de la fila
        if (node.left  != null) node.left.right  = node.right;
        else                    rowHeaders[row]   = node.right;
        if (node.right != null) node.right.left   = node.left;

        // Desenlazar de la columna
        if (node.up    != null) node.up.down      = node.down;
        else                    colHeaders[col]   = node.down;
        if (node.down  != null) node.down.up      = node.up;
    }

    // ─── Utilidades ──────────────────────────────────────────────────────────

    public int getRows() { return rows; }
    public int getCols() { return cols; }

    private void checkBounds(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols)
            throw new IndexOutOfBoundsException(
                "Celda fuera de rango: (" + row + ", " + col + ")"
            );
    }

    /**
     * Devuelve una representación de texto de la matriz (útil para depuración).
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            Node cur = rowHeaders[r];
            for (int c = 0; c < cols; c++) {
                if (cur != null && cur.col == c) {
                    sb.append(String.format("%-10s", cur.cell.getDisplayValue()));
                    cur = cur.right;
                } else {
                    sb.append(String.format("%-10s", ""));
                }
                if (c < cols - 1) sb.append("|");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}