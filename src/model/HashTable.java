package model;

/**
 * Tabla Hash propia usando encadenamiento (chaining).
 * Función hash: h(k) = k MOD n  (donde n = número de cubetas)
 *
 * Acepta valores enteros. Las colisiones se resuelven con lista enlazada
 * en cada cubeta.
 */
public class HashTable {

    // ─── Nodo de la lista de colisiones ──────────────────────────────────────
    private static class Node {
        int  value;
        Node next;

        Node(int value) {
            this.value = value;
            this.next  = null;
        }
    }

    // ─── Campos ──────────────────────────────────────────────────────────────
    private Node[] buckets;   // arreglo de cubetas
    private int    n;         // número de cubetas (primo recomendado)
    private int    size;      // cantidad total de elementos

    // ─── Constructor ─────────────────────────────────────────────────────────

    /**
     * Crea una tabla hash con n cubetas.
     * Se recomienda usar un número primo para n.
     */
    public HashTable(int n) {
        this.n       = n;
        this.buckets = new Node[n];
        this.size    = 0;
    }

    // ─── Función hash ─────────────────────────────────────────────────────────

    /**
     * h(k) = |k| MOD n
     */
    public int hash(int key) {
        return Math.abs(key) % n;
    }

    // ─── Operaciones básicas ──────────────────────────────────────────────────

    /**
     * Inserta un valor en la tabla.
     * Si ya existe, no lo duplica.
     */
    public void insert(int value) {
        int  index = hash(value);
        Node cur   = buckets[index];

        // Verificar si ya existe
        while (cur != null) {
            if (cur.value == value) return;
            cur = cur.next;
        }

        // Insertar al inicio de la cubeta (O(1))
        Node newNode  = new Node(value);
        newNode.next  = buckets[index];
        buckets[index] = newNode;
        size++;
    }

    /**
     * Busca si un valor está en la tabla.
     */
    public boolean contains(int value) {
        int  index = hash(value);
        Node cur   = buckets[index];
        while (cur != null) {
            if (cur.value == value) return true;
            cur = cur.next;
        }
        return false;
    }

    /**
     * Elimina un valor de la tabla.
     * @return true si se eliminó, false si no existía.
     */
    public boolean remove(int value) {
        int  index = hash(value);
        Node cur   = buckets[index];
        Node prev  = null;

        while (cur != null) {
            if (cur.value == value) {
                if (prev == null) buckets[index] = cur.next;
                else              prev.next       = cur.next;
                size--;
                return true;
            }
            prev = cur;
            cur  = cur.next;
        }
        return false;
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public int getN()    { return n; }
    public int getSize() { return size; }

    /**
     * Devuelve los valores en la cubeta i como arreglo (puede estar vacío).
     */
    public int[] getBucket(int i) {
        if (i < 0 || i >= n) return new int[0];

        // Contar primero
        int  count = 0;
        Node cur   = buckets[i];
        while (cur != null) { count++; cur = cur.next; }

        // Llenar arreglo
        int[] result = new int[count];
        cur = buckets[i];
        int j = 0;
        while (cur != null) {
            result[j++] = cur.value;
            cur         = cur.next;
        }
        return result;
    }

    /**
     * Devuelve todos los valores insertados (sin orden garantizado).
     */
    public int[] getAllValues() {
        int[] result = new int[size];
        int   idx    = 0;
        for (int i = 0; i < n; i++) {
            Node cur = buckets[i];
            while (cur != null) {
                result[idx++] = cur.value;
                cur           = cur.next;
            }
        }
        return result;
    }

    /**
     * Vacía completamente la tabla.
     */
    public void clear() {
        buckets = new Node[n];
        size    = 0;
    }

    /**
     * Representación visual de la tabla para depuración:
     *   Cubeta 0: [12] → [45] → null
     *   Cubeta 1: null
     *   ...
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("HashTable (n=").append(n).append(", size=").append(size).append(")\n");
        for (int i = 0; i < n; i++) {
            sb.append("  Cubeta ").append(i).append(": ");
            Node cur = buckets[i];
            if (cur == null) {
                sb.append("null");
            } else {
                while (cur != null) {
                    sb.append("[").append(cur.value).append("]");
                    if (cur.next != null) sb.append(" → ");
                    cur = cur.next;
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}