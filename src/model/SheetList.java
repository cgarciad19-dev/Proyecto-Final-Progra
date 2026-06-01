package model;

/**
 * Lista enlazada simple que almacena las hojas del libro de cálculo.
 * Cumple el requisito de usar listas enlazadas para los tabuladores.
 */
public class SheetList {

    // ─── Nodo interno ────────────────────────────────────────────────────────
    private static class Node {
        Sheet sheet;
        Node  next;

        Node(Sheet sheet) {
            this.sheet = sheet;
            this.next  = null;
        }
    }

    // ─── Campos ──────────────────────────────────────────────────────────────
    private Node head;
    private int  size;

    // ─── Constructor ─────────────────────────────────────────────────────────

    public SheetList() {
        head = null;
        size = 0;
    }

    // ─── Operaciones básicas ─────────────────────────────────────────────────

    /**
     * Agrega una nueva hoja al final de la lista.
     */
    public void addSheet(Sheet sheet) {
        Node newNode = new Node(sheet);
        if (head == null) {
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null) current = current.next;
            current.next = newNode;
        }
        size++;
    }

    /**
     * Crea y agrega una hoja con el nombre dado.
     */
    public Sheet addSheet(String name) {
        Sheet sheet = new Sheet(name);
        addSheet(sheet);
        return sheet;
    }

    /**
     * Elimina la hoja en la posición indicada (0-based).
     * No permite eliminar si solo queda una hoja.
     *
     * @return true si se eliminó, false si no se pudo.
     */
    public boolean removeSheet(int index) {
        if (size <= 1 || index < 0 || index >= size) return false;

        if (index == 0) {
            head = head.next;
        } else {
            Node prev = getNode(index - 1);
            prev.next = prev.next.next;
        }
        size--;
        return true;
    }

    /**
     * Devuelve la hoja en la posición indicada (0-based).
     */
    public Sheet getSheet(int index) {
        Node node = getNode(index);
        return (node != null) ? node.sheet : null;
    }

    /**
     * Busca una hoja por nombre (case-sensitive).
     */
    public Sheet getSheet(String name) {
        Node current = head;
        while (current != null) {
            if (current.sheet.getName().equals(name)) return current.sheet;
            current = current.next;
        }
        return null;
    }

    /**
     * Devuelve el índice de la hoja con el nombre dado, o -1 si no existe.
     */
    public int indexOf(String name) {
        Node current = head;
        int  idx     = 0;
        while (current != null) {
            if (current.sheet.getName().equals(name)) return idx;
            current = current.next;
            idx++;
        }
        return -1;
    }

    /**
     * Renombra la hoja en la posición indicada.
     */
    public boolean renameSheet(int index, String newName) {
        Sheet sheet = getSheet(index);
        if (sheet == null) return false;
        sheet.setName(newName);
        return true;
    }

    public int     getSize() { return size; }
    public boolean isEmpty() { return size == 0; }

    /**
     * Devuelve los nombres de todas las hojas en orden.
     */
    public String[] getSheetNames() {
        String[] names   = new String[size];
        Node     current = head;
        int      i       = 0;
        while (current != null) {
            names[i++] = current.sheet.getName();
            current    = current.next;
        }
        return names;
    }

    // ─── Utilidad privada ────────────────────────────────────────────────────

    private Node getNode(int index) {
        if (index < 0 || index >= size) return null;
        Node current = head;
        for (int i = 0; i < index; i++) current = current.next;
        return current;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("SheetList(" + size + " hojas):\n");
        Node current = head;
        int  i       = 0;
        while (current != null) {
            sb.append("  [").append(i++).append("] ").append(current.sheet.getName()).append("\n");
            current = current.next;
        }
        return sb.toString();
    }
}