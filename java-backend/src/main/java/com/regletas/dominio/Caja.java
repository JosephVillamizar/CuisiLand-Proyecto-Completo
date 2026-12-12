package com.regletas.dominio;

public record Caja(int fila0, int columna0, int fila1, int columna1) {

    public static Caja de(Regleta r) {
        int f0 = Integer.MAX_VALUE, c0 = Integer.MAX_VALUE, f1 = Integer.MIN_VALUE, c1 = Integer.MIN_VALUE;
        for (Celda c : r.celdas()) {
            f0 = Math.min(f0, c.fila()); c0 = Math.min(c0, c.columna());
            f1 = Math.max(f1, c.fila()); c1 = Math.max(c1, c.columna());
        }
        return new Caja(f0, c0, f1, c1);
    }

    public boolean compartenFilas(Caja o) { return fila0 <= o.fila1 && fila1 >= o.fila0; }
    public boolean compartenColumnas(Caja o) { return columna0 <= o.columna1 && columna1 >= o.columna0; }
}
