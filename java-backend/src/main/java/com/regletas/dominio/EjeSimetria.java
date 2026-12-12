package com.regletas.dominio;

public record EjeSimetria(Tipo tipo, int linea) {

    public enum Tipo { VERTICAL, HORIZONTAL, DIAGONAL }

    public enum Lado { PRIMERO, SEGUNDO, SOBRE_EL_EJE }

    public static EjeSimetria vertical(int linea) { return new EjeSimetria(Tipo.VERTICAL, linea); }
    public static EjeSimetria horizontal(int linea) { return new EjeSimetria(Tipo.HORIZONTAL, linea); }
    public static EjeSimetria diagonal() { return new EjeSimetria(Tipo.DIAGONAL, 0); }

    public Celda reflejar(Celda c) {
        return switch (tipo) {
            case VERTICAL -> new Celda(c.fila(), 2 * linea - 1 - c.columna());
            case HORIZONTAL -> new Celda(2 * linea - 1 - c.fila(), c.columna());
            case DIAGONAL -> new Celda(c.columna(), c.fila());
        };
    }

    public Lado ladoDe(Regleta r) {
        boolean antes = false, despues = false;
        for (Celda c : r.celdas()) {
            int s = switch (tipo) {
                case VERTICAL -> c.columna() < linea ? -1 : 1;
                case HORIZONTAL -> c.fila() < linea ? -1 : 1;
                case DIAGONAL -> Integer.compare(c.fila(), c.columna());
            };
            if (s <= 0) antes = true;
            if (s >= 0) despues = true;
        }
        if (antes && despues) return Lado.SOBRE_EL_EJE;
        return antes ? Lado.PRIMERO : Lado.SEGUNDO;
    }

    public String nombre() {
        return switch (tipo) { case VERTICAL -> "vertical"; case HORIZONTAL -> "horizontal"; case DIAGONAL -> "diagonal"; };
    }
}
