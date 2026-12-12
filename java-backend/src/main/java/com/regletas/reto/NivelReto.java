package com.regletas.reto;

import java.util.Optional;

public enum NivelReto {
    EXPLORADOR("Reto Explorador", "Observo, pruebo y descubro", "brujula"),
    CONSTRUCTOR("Reto Constructor", "Reproduzco y sigo reglas", "martillo"),
    CREADOR("Reto Creador", "Diseño y invento mis propias reglas", "estrella");

    public static final int MINIMO_RETOS_POR_CASILLA = 3;

    private final String nombre;
    private final String lema;
    private final String icono;

    NivelReto(String nombre, String lema, String icono) {
        this.nombre = nombre;
        this.lema = lema;
        this.icono = icono;
    }

    public String nombre() { return nombre; }
    public String lema() { return lema; }
    public String icono() { return icono; }

    public Optional<NivelReto> siguiente() {
        int i = ordinal() + 1;
        return i < values().length ? Optional.of(values()[i]) : Optional.empty();
    }
}
