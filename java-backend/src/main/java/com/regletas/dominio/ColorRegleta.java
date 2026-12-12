package com.regletas.dominio;

public enum ColorRegleta {
    BLANCA(1, "#F7F4EC", "blanca", "blancas"),
    ROJA(2, "#D7263D", "roja", "rojas"),
    VERDE_CLARO(3, "#7BC043", "verde clara", "verdes claras"),
    ROSADA(4, "#C2185B", "rosada", "rosadas"),
    AMARILLA(5, "#F6C90E", "amarilla", "amarillas"),
    VERDE_OSCURO(6, "#1E7B3C", "verde oscura", "verdes oscuras"),
    NEGRA(7, "#2B2B2B", "negra", "negras"),
    CAFE(8, "#7A4A2A", "café", "cafés"),
    AZUL(9, "#1F6FD1", "azul", "azules"),
    NARANJA(10, "#F28C28", "naranja", "naranjas");

    private final int longitud;
    private final String hex;
    private final String nombre;
    private final String plural;

    ColorRegleta(int longitud, String hex, String nombre, String plural) {
        this.longitud = longitud;
        this.hex = hex;
        this.nombre = nombre;
        this.plural = plural;
    }

    public int longitud() { return longitud; }
    public String hex() { return hex; }

    public String nombre() { return nombre; }
    public String plural() { return plural; }

    public String contar(int n) { return n + " " + (n == 1 ? nombre : plural); }

    public static ColorRegleta deLongitud(int longitud) {
        for (ColorRegleta c : values()) {
            if (c.longitud == longitud) return c;
        }
        throw new IllegalArgumentException("No existe regleta de longitud " + longitud);
    }
}
