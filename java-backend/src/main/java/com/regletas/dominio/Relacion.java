package com.regletas.dominio;

public enum Relacion {
    IZQUIERDA("a la izquierda de"), DERECHA("a la derecha de"),
    ARRIBA("arriba de"), ABAJO("abajo de"),
    DENTRO("dentro de"), FUERA("fuera de");

    private final String texto;

    Relacion(String texto) { this.texto = texto; }

    public String texto() { return texto; }

    public String frase(String referencia) { return (texto + " " + referencia).replace(" de el ", " del "); }

    public boolean cumple(Caja p, Caja ref) {
        return switch (this) {
            case IZQUIERDA -> p.columna1() < ref.columna0() && p.compartenFilas(ref);
            case DERECHA -> p.columna0() > ref.columna1() && p.compartenFilas(ref);
            case ARRIBA -> p.fila1() < ref.fila0() && p.compartenColumnas(ref);
            case ABAJO -> p.fila0() > ref.fila1() && p.compartenColumnas(ref);
            case DENTRO -> p.fila0() > ref.fila0() && p.fila1() < ref.fila1()
                    && p.columna0() > ref.columna0() && p.columna1() < ref.columna1();
            case FUERA -> p.fila1() < ref.fila0() || p.fila0() > ref.fila1()
                    || p.columna1() < ref.columna0() || p.columna0() > ref.columna1();
        };
    }
}
