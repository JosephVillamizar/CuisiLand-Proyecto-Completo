package com.regletas.dominio;

public record Celda(int fila, int columna) {
    public Celda desplazada(int df, int dc) {
        return new Celda(fila + df, columna + dc);
    }
}
