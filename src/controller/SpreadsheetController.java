package controller;

import model.Cell;
import model.Sheet;
import model.SheetList;

/**
 * Controlador principal de la hoja de cálculo.
 *
 * Responsabilidades:
 *   1. Gestionar la lista de hojas y la hoja activa.
 *   2. Escribir valores/fórmulas en celdas.
 *   3. Evaluar fórmulas: =SUMA, =MULT, =PROM, =MAX, =MIN, =CONTAR,
 *      operaciones binarias y referencias simples.
 *
 * Fórmulas soportadas:
 *   =SUMA(A1:A5)        suma de rango
 *   =MULT(A1:A5)        producto de rango
 *   =PROM(A1:A5)        promedio de rango
 *   =MAX(A1:A5)         valor máximo del rango
 *   =MIN(A1:A5)         valor mínimo del rango
 *   =CONTAR(A1:A5)      cantidad de celdas con valor
 *   =A1+B2              suma de dos celdas
 *   =A1-B2              resta de dos celdas
 *   =A1*B2              multiplicación de dos celdas
 *   =A1/B2              división de dos celdas
 *   =A1+5               celda + número literal
 *   =10*B3              número literal * celda
 *   =A1                 referencia simple (copia el valor)
 */
public class SpreadsheetController {

    // ─── Campos ──────────────────────────────────────────────────────────────
    private SheetList sheets;
    private int       activeSheetIndex;

    // ─── Constructor ─────────────────────────────────────────────────────────

    public SpreadsheetController() {
        sheets            = new SheetList();
        activeSheetIndex  = 0;
        // Crear la primera hoja por defecto
        sheets.addSheet("Hoja1");
    }

    // ─── Gestión de hojas ─────────────────────────────────────────────────────

    public Sheet getActiveSheet() {
        return sheets.getSheet(activeSheetIndex);
    }

    public void setActiveSheet(int index) {
        if (index >= 0 && index < sheets.getSize())
            activeSheetIndex = index;
    }

    public Sheet addSheet(String name) {
        Sheet s = sheets.addSheet(name);
        activeSheetIndex = sheets.getSize() - 1;
        return s;
    }

    public boolean removeSheet(int index) {
        boolean ok = sheets.removeSheet(index);
        if (ok && activeSheetIndex >= sheets.getSize())
            activeSheetIndex = sheets.getSize() - 1;
        return ok;
    }

    public SheetList getSheets()           { return sheets; }
    public int       getActiveSheetIndex() { return activeSheetIndex; }
    public String[]  getSheetNames()       { return sheets.getSheetNames(); }

    // ─── Escritura de celdas ──────────────────────────────────────────────────

    /**
     * Escribe un valor en la celda (row, col) de la hoja activa.
     * Si es una fórmula, la evalúa inmediatamente.
     */
    public void setCellValue(int row, int col, String value) {
        Sheet sheet = getActiveSheet();
        sheet.setCell(row, col, value);

        Cell cell = sheet.getCell(row, col);
        if (cell.isFormula()) {
            double result = evaluateFormula(cell.getRawValue(), sheet);
            sheet.setCellNumeric(row, col, result);
        }

        recalcularHoja(sheet);
    }

    private void recalcularHoja(Sheet sheet) {
        for (int r = 0; r < sheet.getRows(); r++) {
            for (int c = 0; c < sheet.getCols(); c++) {
                Cell cell = sheet.getCell(r, c);
                if (cell.isFormula()) {
                    double result = evaluateFormula(cell.getRawValue(), sheet);
                    sheet.setCellNumeric(r, c, result);
                }
            }
        }
    }

    /**
     * Devuelve el valor para mostrar en pantalla de la celda (row, col).
     */
    public String getDisplayValue(int row, int col) {
        return getActiveSheet().getCell(row, col).getDisplayValue();
    }

    /**
     * Devuelve el contenido raw de la celda (lo que el usuario escribió).
     */
    public String getRawValue(int row, int col) {
        return getActiveSheet().getCell(row, col).getRawValue();
    }

    // ─── Evaluador de fórmulas ────────────────────────────────────────────────

    /**
     * Evalúa una fórmula y devuelve el resultado numérico.
     * @param formula  texto de la fórmula, ej: "=SUMA(A1:B3)" o "=A1+B2"
     * @param sheet    hoja donde resolver las referencias
     */
    public double evaluateFormula(String formula, Sheet sheet) {
        if (formula == null || !formula.startsWith("=")) return 0;

        // Quitar el "=" inicial y eliminar espacios
        String expr = formula.substring(1).trim().toUpperCase();

        try {
            // ── SUMA(rango) ────────────────────────────────────────────────
            if (expr.startsWith("SUMA(") && expr.endsWith(")")) {
                String range = expr.substring(5, expr.length() - 1);
                return sumRange(range, sheet);
            }

            // ── MULT(rango) ────────────────────────────────────────────────
            if (expr.startsWith("MULT(") && expr.endsWith(")")) {
                String range = expr.substring(5, expr.length() - 1);
                return multRange(range, sheet);
            }

            // ── PROM(rango) ────────────────────────────────────────────────
            if (expr.startsWith("PROM(") && expr.endsWith(")")) {
                String range = expr.substring(5, expr.length() - 1);
                return promRange(range, sheet);
            }

            // ── MAX(rango) ─────────────────────────────────────────────────
            if (expr.startsWith("MAX(") && expr.endsWith(")")) {
                String range = expr.substring(4, expr.length() - 1);
                return maxRange(range, sheet);
            }

            // ── MIN(rango) ─────────────────────────────────────────────────
            if (expr.startsWith("MIN(") && expr.endsWith(")")) {
                String range = expr.substring(4, expr.length() - 1);
                return minRange(range, sheet);
            }

            // ── CONTAR(rango) ──────────────────────────────────────────────
            if (expr.startsWith("CONTAR(") && expr.endsWith(")")) {
                String range = expr.substring(7, expr.length() - 1);
                return contarRange(range, sheet);
            }

            // ── Expresión binaria: operandoA OP operandoB ──────────────────
            int plusIdx  = expr.lastIndexOf('+');
            int minusIdx = expr.lastIndexOf('-');
            int multIdx  = expr.lastIndexOf('*');
            int divIdx   = expr.lastIndexOf('/');

            if (plusIdx > 0) {
                double left  = resolveOperand(expr.substring(0, plusIdx).trim(), sheet);
                double right = resolveOperand(expr.substring(plusIdx + 1).trim(), sheet);
                return left + right;
            }

            if (minusIdx > 0) {
                double left  = resolveOperand(expr.substring(0, minusIdx).trim(), sheet);
                double right = resolveOperand(expr.substring(minusIdx + 1).trim(), sheet);
                return left - right;
            }

            if (multIdx > 0) {
                double left  = resolveOperand(expr.substring(0, multIdx).trim(), sheet);
                double right = resolveOperand(expr.substring(multIdx + 1).trim(), sheet);
                return left * right;
            }

            if (divIdx > 0) {
                double left  = resolveOperand(expr.substring(0, divIdx).trim(), sheet);
                double right = resolveOperand(expr.substring(divIdx + 1).trim(), sheet);
                return right != 0 ? left / right : 0;
            }

            // ── Referencia simple: =A1 ─────────────────────────────────────
            return resolveOperand(expr, sheet);

        } catch (Exception e) {
            return 0; // Error en la fórmula → mostrar 0
        }
    }

    // ─── Helpers privados ─────────────────────────────────────────────────────

    /**
     * Resuelve un operando: puede ser una referencia de celda (A1) o un número.
     */
    private double resolveOperand(String operand, Sheet sheet) {
        operand = operand.trim();
        if (isCellRef(operand)) {
            int[] rc = parseCellRef(operand);
            return sheet.getCell(rc[0], rc[1]).getNumericValue();
        }
        return Double.parseDouble(operand);
    }

    /**
     * Suma todos los valores numéricos en un rango, ej: "A1:B3"
     */
    private double sumRange(String range, Sheet sheet) {
        int[][] bounds = parseRange(range);
        double  sum    = 0;
        for (int r = bounds[0][0]; r <= bounds[1][0]; r++)
            for (int c = bounds[0][1]; c <= bounds[1][1]; c++)
                sum += sheet.getCell(r, c).getNumericValue();
        return sum;
    }

    /**
     * Multiplica todos los valores numéricos en un rango, ej: "A1:B3"
     */
    private double multRange(String range, Sheet sheet) {
        int[][] bounds  = parseRange(range);
        double  product = 1;
        for (int r = bounds[0][0]; r <= bounds[1][0]; r++)
            for (int c = bounds[0][1]; c <= bounds[1][1]; c++) {
                double v = sheet.getCell(r, c).getNumericValue();
                if (v != 0) product *= v; // ignorar celdas vacías
            }
        return product;
    }

    /**
     * Promedio de los valores numéricos en un rango, ej: "A1:B3"
     */
    private double promRange(String range, Sheet sheet) {
        int[][] bounds = parseRange(range);
        double  sum    = 0;
        int     count  = 0;
        for (int r = bounds[0][0]; r <= bounds[1][0]; r++)
            for (int c = bounds[0][1]; c <= bounds[1][1]; c++) {
                double v = sheet.getCell(r, c).getNumericValue();
                if (v != 0) { sum += v; count++; }
            }
        return count > 0 ? sum / count : 0;
    }

    /**
     * Valor máximo en un rango, ej: "A1:B3"
     */
    private double maxRange(String range, Sheet sheet) {
        int[][] bounds = parseRange(range);
        double  max    = Double.NEGATIVE_INFINITY;
        for (int r = bounds[0][0]; r <= bounds[1][0]; r++)
            for (int c = bounds[0][1]; c <= bounds[1][1]; c++) {
                double v = sheet.getCell(r, c).getNumericValue();
                if (v > max) max = v;
            }
        return max == Double.NEGATIVE_INFINITY ? 0 : max;
    }

    /**
     * Valor mínimo en un rango, ej: "A1:B3"
     */
    private double minRange(String range, Sheet sheet) {
        int[][] bounds = parseRange(range);
        double  min    = Double.POSITIVE_INFINITY;
        for (int r = bounds[0][0]; r <= bounds[1][0]; r++)
            for (int c = bounds[0][1]; c <= bounds[1][1]; c++) {
                double v = sheet.getCell(r, c).getNumericValue();
                if (v != 0 && v < min) min = v;
            }
        return min == Double.POSITIVE_INFINITY ? 0 : min;
    }

    /**
     * Cuenta celdas con valor distinto de 0 en un rango, ej: "A1:B3"
     */
    private double contarRange(String range, Sheet sheet) {
        int[][] bounds = parseRange(range);
        int     count  = 0;
        for (int r = bounds[0][0]; r <= bounds[1][0]; r++)
            for (int c = bounds[0][1]; c <= bounds[1][1]; c++)
                if (sheet.getCell(r, c).getNumericValue() != 0) count++;
        return count;
    }

    /**
     * Parsea un rango "A1:B3" → {{rowStart, colStart}, {rowEnd, colEnd}}
     */
    private int[][] parseRange(String range) {
        String[] parts = range.split(":");
        int[]    start = parseCellRef(parts[0].trim());
        int[]    end   = parseCellRef(parts[1].trim());
        return new int[][]{ start, end };
    }

    /**
     * Parsea una referencia de celda "B3" → {row=2, col=1} (0-based)
     */
    private int[] parseCellRef(String ref) {
        ref = ref.trim().toUpperCase();
        int i = 0;
        while (i < ref.length() && Character.isLetter(ref.charAt(i))) i++;
        String colStr = ref.substring(0, i);
        int    rowNum = Integer.parseInt(ref.substring(i));
        return new int[]{ rowNum - 1, Sheet.colLetterToIndex(colStr) };
    }

    /**
     * Devuelve true si el texto parece una referencia de celda (letras + dígitos).
     */
    private boolean isCellRef(String s) {
        return s.matches("[A-Z]+[0-9]+");
    }
}