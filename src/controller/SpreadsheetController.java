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
 *   =RESTA(A1:A5)       resta acumulada del rango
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

    public String getDisplayValue(int row, int col) {
        return getActiveSheet().getCell(row, col).getDisplayValue();
    }

    public String getRawValue(int row, int col) {
        return getActiveSheet().getCell(row, col).getRawValue();
    }

    // ─── Evaluador de fórmulas ────────────────────────────────────────────────

    public double evaluateFormula(String formula, Sheet sheet) {
        if (formula == null || !formula.startsWith("=")) return 0;

        String expr = formula.substring(1).trim().toUpperCase();

        try {
            // ── Funciones de rango ─────────────────────────────────────────
            if (expr.startsWith("SUMA(") && expr.endsWith(")"))
                return sumRange(expr.substring(5, expr.length() - 1), sheet);

            if (expr.startsWith("MULT(") && expr.endsWith(")"))
                return multRange(expr.substring(5, expr.length() - 1), sheet);

            if (expr.startsWith("PROM(") && expr.endsWith(")"))
                return promRange(expr.substring(5, expr.length() - 1), sheet);

            if (expr.startsWith("MAX(") && expr.endsWith(")"))
                return maxRange(expr.substring(4, expr.length() - 1), sheet);

            if (expr.startsWith("MIN(") && expr.endsWith(")"))
                return minRange(expr.substring(4, expr.length() - 1), sheet);

            if (expr.startsWith("RESTA(") && expr.endsWith(")"))
                return restaRange(expr.substring(6, expr.length() - 1), sheet);

            if (expr.startsWith("CONTAR(") && expr.endsWith(")"))
                return contarRange(expr.substring(7, expr.length() - 1), sheet);

            // ── Expresión binaria ──────────────────────────────────────────
            // Buscar operadores de derecha a izquierda.
            // Para + y - buscamos desde el final para respetar precedencia básica.
            // Para - debemos asegurarnos que NO sea el primer carácter (signo negativo).

            int plusIdx  = expr.lastIndexOf('+');
            int minusIdx = findMinusOperator(expr);   // ignora el signo negativo inicial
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

            // ── Referencia simple o número ─────────────────────────────────
            return resolveOperand(expr, sheet);

        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Busca el índice del operador '-' binario (resta), ignorando el signo
     * negativo cuando aparece al inicio o después de otro operador.
     * Recorre de derecha a izquierda y devuelve el primer '-' cuyo carácter
     * anterior sea un dígito o una letra (fin de número o referencia de celda).
     */
    private int findMinusOperator(String expr) {
        for (int i = expr.length() - 1; i > 0; i--) {
            if (expr.charAt(i) == '-') {
                char prev = expr.charAt(i - 1);
                // Es operador binario si lo que viene antes es un dígito o letra
                if (Character.isLetterOrDigit(prev))
                    return i;
            }
        }
        return -1;
    }

    // ─── Helpers privados ─────────────────────────────────────────────────────

    private double resolveOperand(String operand, Sheet sheet) {
        operand = operand.trim();
        if (isCellRef(operand)) {
            int[] rc = parseCellRef(operand);
            return sheet.getCell(rc[0], rc[1]).getNumericValue();
        }
        return Double.parseDouble(operand);
    }

    private double sumRange(String range, Sheet sheet) {
        int[][] bounds = parseRange(range);
        double  sum    = 0;
        for (int r = bounds[0][0]; r <= bounds[1][0]; r++)
            for (int c = bounds[0][1]; c <= bounds[1][1]; c++)
                sum += sheet.getCell(r, c).getNumericValue();
        return sum;
    }

    private double multRange(String range, Sheet sheet) {
        int[][] bounds  = parseRange(range);
        double  product = 1;
        for (int r = bounds[0][0]; r <= bounds[1][0]; r++)
            for (int c = bounds[0][1]; c <= bounds[1][1]; c++) {
                double v = sheet.getCell(r, c).getNumericValue();
                if (v != 0) product *= v;
            }
        return product;
    }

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

    private double restaRange(String range, Sheet sheet) {
        int[][] bounds = parseRange(range);
        double  result = Double.NaN;
        for (int r = bounds[0][0]; r <= bounds[1][0]; r++)
            for (int c = bounds[0][1]; c <= bounds[1][1]; c++) {
                double v = sheet.getCell(r, c).getNumericValue();
                if (Double.isNaN(result)) result = v;
                else result -= v;
            }
        return Double.isNaN(result) ? 0 : result;
    }

    private double contarRange(String range, Sheet sheet) {
        int[][] bounds = parseRange(range);
        int     count  = 0;
        for (int r = bounds[0][0]; r <= bounds[1][0]; r++)
            for (int c = bounds[0][1]; c <= bounds[1][1]; c++)
                if (sheet.getCell(r, c).getNumericValue() != 0) count++;
        return count;
    }

    private int[][] parseRange(String range) {
        String[] parts = range.split(":");
        int[]    start = parseCellRef(parts[0].trim());
        int[]    end   = parseCellRef(parts[1].trim());
        return new int[][]{ start, end };
    }

    private int[] parseCellRef(String ref) {
        ref = ref.trim().toUpperCase();
        int i = 0;
        while (i < ref.length() && Character.isLetter(ref.charAt(i))) i++;
        String colStr = ref.substring(0, i);
        int    rowNum = Integer.parseInt(ref.substring(i));
        return new int[]{ rowNum - 1, Sheet.colLetterToIndex(colStr) };
    }

    private boolean isCellRef(String s) {
        return s.matches("[A-Z]+[0-9]+");
    }
}