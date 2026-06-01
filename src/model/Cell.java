package model;

/**
 * Representa una celda individual dentro de la hoja de cálculo.
 * Cada celda puede contener un valor numérico, texto, o una fórmula.
 */
public class Cell {

    // ─── Tipos de contenido ──────────────────────────────────────────────────
    public static final int EMPTY   = 0;
    public static final int NUMBER  = 1;
    public static final int TEXT    = 2;
    public static final int FORMULA = 3;

    // ─── Campos ──────────────────────────────────────────────────────────────
    private String rawValue;   // Lo que el usuario escribe (ej: "=A1+B1", "42", "Hola")
    private double numericValue; // Resultado numérico evaluado
    private int    type;       // EMPTY, NUMBER, TEXT, FORMULA

    // ─── Constructores ───────────────────────────────────────────────────────

    public Cell() {
        this.rawValue    = "";
        this.numericValue = 0.0;
        this.type        = EMPTY;
    }

    public Cell(String rawValue) {
        setValue(rawValue);
    }

    // ─── Setter principal ────────────────────────────────────────────────────

    /**
     * Asigna contenido a la celda e infiere el tipo automáticamente.
     */
    public void setValue(String rawValue) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            this.rawValue     = "";
            this.numericValue = 0.0;
            this.type         = EMPTY;
            return;
        }

        this.rawValue = rawValue.trim();

        if (this.rawValue.startsWith("=")) {
            // Fórmula — el controlador la evaluará y llamará setNumericValue()
            this.type         = FORMULA;
            this.numericValue = 0.0;
        } else {
            try {
                this.numericValue = Double.parseDouble(this.rawValue);
                this.type         = NUMBER;
            } catch (NumberFormatException e) {
                this.numericValue = 0.0;
                this.type         = TEXT;
            }
        }
    }

    // ─── Getters / Setters ───────────────────────────────────────────────────

    public String getRawValue()                   { return rawValue; }
    public double getNumericValue()               { return numericValue; }
    public void   setNumericValue(double value)   { this.numericValue = value; }
    public int    getType()                       { return type; }

    public boolean isEmpty()   { return type == EMPTY; }
    public boolean isNumber()  { return type == NUMBER; }
    public boolean isText()    { return type == TEXT; }
    public boolean isFormula() { return type == FORMULA; }

    /**
     * Valor para mostrar en pantalla:
     *   - Números: sin decimales si es entero (42 en vez de 42.0)
     *   - Fórmulas: el resultado numérico
     *   - Texto: el texto
     *   - Vacía: cadena vacía
     */
    public String getDisplayValue() {
        switch (type) {
            case NUMBER:
            case FORMULA:
                if (numericValue == Math.floor(numericValue) && !Double.isInfinite(numericValue))
                    return String.valueOf((long) numericValue);
                return String.valueOf(numericValue);
            case TEXT:
                return rawValue;
            default:
                return "";
        }
    }

    @Override
    public String toString() {
        return getDisplayValue();
    }
}