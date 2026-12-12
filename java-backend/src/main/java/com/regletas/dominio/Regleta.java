package com.regletas.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public record Regleta(String id, ColorRegleta color, Celda origen, Orientacion orientacion) {

    private static final AtomicLong CONTADOR = new AtomicLong();

    public Regleta {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(origen, "origen");

        if (orientacion == null || color.longitud() == 1) {
            orientacion = Orientacion.HORIZONTAL;
        }
    }

    public static Regleta horizontal(ColorRegleta color, int fila, int columna) {
        return new Regleta(nuevoId(color), color, new Celda(fila, columna), Orientacion.HORIZONTAL);
    }

    public static Regleta vertical(ColorRegleta color, int fila, int columna) {
        return new Regleta(nuevoId(color), color, new Celda(fila, columna), Orientacion.VERTICAL);
    }

    private static String nuevoId(ColorRegleta color) {
        return color.name().toLowerCase() + "-" + CONTADOR.incrementAndGet();
    }

    public int longitud() { return color.longitud(); }

    public List<Celda> celdas() {
        List<Celda> celdas = new ArrayList<>(longitud());
        for (int i = 0; i < longitud(); i++) {
            celdas.add(orientacion == Orientacion.HORIZONTAL
                    ? origen.desplazada(0, i)
                    : origen.desplazada(i, 0));
        }
        return celdas;
    }

    public Huella huella() { return new Huella(color, origen, orientacion); }

    public Regleta movidaA(Celda destino) { return new Regleta(id, color, destino, orientacion); }

    public Regleta desplazada(int df, int dc) { return movidaA(origen.desplazada(df, dc)); }

    public Regleta girada() {
        return new Regleta(id, color, origen,
                orientacion == Orientacion.HORIZONTAL ? Orientacion.VERTICAL : Orientacion.HORIZONTAL);
    }

    public Regleta reflejada(EjeSimetria eje) {
        int fila = Integer.MAX_VALUE, columna = Integer.MAX_VALUE;
        boolean mismaFila = true;
        Integer primeraFila = null;
        for (Celda c : celdas()) {
            Celda r = eje.reflejar(c);
            fila = Math.min(fila, r.fila());
            columna = Math.min(columna, r.columna());
            if (primeraFila == null) primeraFila = r.fila(); else if (r.fila() != primeraFila) mismaFila = false;
        }
        Orientacion o = mismaFila ? Orientacion.HORIZONTAL : Orientacion.VERTICAL;
        return new Regleta(id + "-espejo", color, new Celda(fila, columna), o);
    }
}
