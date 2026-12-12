package com.regletas.reto.condicion;

import com.regletas.dominio.Celda;
import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Composicion;
import com.regletas.dominio.EjeSimetria;
import com.regletas.dominio.Orientacion;
import com.regletas.dominio.Regleta;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Fábrica de condiciones reutilizables que un reto puede exigir a una construcción.
 *
 * <p>Cada método devuelve una {@code Condicion} lista para combinar. Así un reto dice «debe ser simétrica
 * y usar tres colores» sin repetir la lógica de comprobación en cada reto.</p>
 */
public final class Condiciones {

    private Condiciones() {}

    private record Simple(String descripcion, Predicate<Composicion> regla) implements Condicion {
        @Override public boolean cumple(Composicion c) { return regla.test(c); }
    }

    public static Condicion de(String descripcion, Predicate<Composicion> regla) {
        return new Simple(descripcion, regla);
    }

    public static Condicion cantidadExactaDePiezas(int n) {
        return de("Usa exactamente " + n + " regletas", c -> c.cantidad() == n);
    }

    public static Condicion minimoDePiezas(int n) {
        return de("Usa al menos " + n + " regletas", c -> c.cantidad() >= n);
    }

    public static Condicion minimoColoresDistintos(int n) {
        return de("Usa al menos " + n + " colores diferentes", c -> c.colores().size() >= n);
    }

    public static Condicion soloColores(ColorRegleta... permitidos) {
        Set<ColorRegleta> ok = EnumSet.copyOf(Arrays.asList(permitidos));
        String nombres = Arrays.stream(permitidos).map(ColorRegleta::nombre).collect(Collectors.joining(", "));
        return de("Usa solo regletas de estos colores: " + nombres, c -> ok.containsAll(c.colores()));
    }

    public static Condicion incluyeColor(ColorRegleta color) {
        return de("Incluye al menos una regleta " + color.nombre(), c -> c.colores().contains(color));
    }

    public static Condicion longitudTotal(int n) {
        return de("Que todas tus regletas juntas midan " + n, c -> c.longitudTotal() == n);
    }

    public static Condicion sinRegletasEncimadas() {
        return de("Ninguna regleta puede quedar encima de otra", c -> !c.haySolapamiento());
    }

    public static Condicion conHorizontalesYVerticales() {
        return de("Usa regletas en Hz (horizontal) y en Ve (vertical)", c ->
                c.piezas().stream().anyMatch(p -> p.longitud() > 1 && p.orientacion() == Orientacion.HORIZONTAL)
                        && c.piezas().stream().anyMatch(p -> p.longitud() > 1 && p.orientacion() == Orientacion.VERTICAL));
    }

    public static Condicion simetricaRespectoA(EjeSimetria eje) {
        return de("Que los dos lados de la línea sean como un espejo", c -> c.esSimetrica(eje));
    }

    public static Condicion trenDeLongitud(int n) {
        return de("Forma un tren que mida lo mismo que la regleta " + ColorRegleta.deLongitud(n).nombre(), c -> {
            if (c.estaVacia() || c.haySolapamiento() || c.longitudTotal() != n) return false;
            int fila = c.piezas().get(0).origen().fila();
            for (Regleta p : c.piezas()) {
                if (p.orientacion() != Orientacion.HORIZONTAL || p.origen().fila() != fila) return false;
            }
            int min = c.celdasOcupadas().stream().mapToInt(Celda::columna).min().orElse(0);
            int max = c.celdasOcupadas().stream().mapToInt(Celda::columna).max().orElse(-1);
            return max - min + 1 == n;
        });
    }
}
