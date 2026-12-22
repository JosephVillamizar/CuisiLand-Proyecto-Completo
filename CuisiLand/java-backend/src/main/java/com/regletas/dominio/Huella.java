package com.regletas.dominio;

public record Huella(ColorRegleta color, Celda origen, Orientacion orientacion) {
    public Huella desplazada(int df, int dc) {
        return new Huella(color, origen.desplazada(df, dc), orientacion);
    }
}
