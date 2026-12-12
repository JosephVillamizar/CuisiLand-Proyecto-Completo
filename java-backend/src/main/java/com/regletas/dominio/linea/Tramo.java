package com.regletas.dominio.linea;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Orientacion;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public record Tramo(String id, ColorRegleta color, int x, int y, Orientacion orientacion) {

    private static final AtomicLong CONTADOR = new AtomicLong();

    public static Tramo hz(ColorRegleta c, int x, int y) { return new Tramo("t" + CONTADOR.incrementAndGet(), c, x, y, Orientacion.HORIZONTAL); }
    public static Tramo ve(ColorRegleta c, int x, int y) { return new Tramo("t" + CONTADOR.incrementAndGet(), c, x, y, Orientacion.VERTICAL); }

    public int longitud() { return color.longitud(); }

    public Punto inicio() { return new Punto(x, y); }

    public Punto fin() { return orientacion == Orientacion.HORIZONTAL ? new Punto(x + longitud(), y) : new Punto(x, y + longitud()); }

    public List<String> lados() {
        List<String> l = new ArrayList<>();
        for (int i = 0; i < longitud(); i++) {
            l.add(orientacion == Orientacion.HORIZONTAL ? "h" + (x + i) + "," + y : "v" + x + "," + (y + i));
        }
        return l;
    }

    public record Punto(int x, int y) {
        public String clave() { return x + "," + y; }
    }
}
