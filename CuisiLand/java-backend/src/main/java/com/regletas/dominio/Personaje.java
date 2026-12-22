package com.regletas.dominio;

public enum Personaje {
    AVENTURERO("Aventurero", "5 y 6 años", 6, Complejidad.BASICA),
    PIRATA("Pirata", "7 y 8 años", 8, Complejidad.INTERMEDIA),
    CABALLERO("Caballero", "9 años", 9, Complejidad.AVANZADA),
    MAGO("Mago", "10 años", 10, Complejidad.MAESTRA);

    private final String nombre, edades;
    private final int edad;
    private final Complejidad complejidad;

    Personaje(String nombre, String edades, int edad, Complejidad complejidad) {
        this.nombre = nombre; this.edades = edades; this.edad = edad; this.complejidad = complejidad;
    }

    public String nombre() { return nombre; }
    public String edades() { return edades; }

    public int edad() { return edad; }
    public Complejidad complejidad() { return complejidad; }

    public static Personaje deEdad(int anios) {
        if (anios <= 6) return AVENTURERO;
        if (anios <= 8) return PIRATA;
        return anios == 9 ? CABALLERO : MAGO;
    }
}
