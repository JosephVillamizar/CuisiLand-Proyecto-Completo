package com.regletas.modulo.familiarizacion;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Composicion;
import com.regletas.dominio.Regleta;

import static com.regletas.dominio.ColorRegleta.*;

public final class Figuras {

    private Figuras() {}

    static Regleta h(ColorRegleta c, int fila, int col) { return Regleta.horizontal(c, fila, col); }
    static Regleta v(ColorRegleta c, int fila, int col) { return Regleta.vertical(c, fila, col); }

    public static Composicion casa() {
        return Composicion.de(
                h(ROJA, 0, 3), h(ROSADA, 1, 2), h(VERDE_OSCURO, 2, 1),
                v(AMARILLA, 3, 1), v(AMARILLA, 3, 6),
                v(VERDE_CLARO, 5, 3),
                h(NEGRA, 8, 0));
    }

    public static Composicion tren() {
        return Composicion.de(
                h(NARANJA, 2, 0),
                v(ROJA, 0, 2),
                h(BLANCA, 3, 1), h(BLANCA, 3, 4), h(BLANCA, 3, 7));
    }

    public static Composicion escalera() {
        return Composicion.de(
                h(AMARILLA, 0, 0), h(ROSADA, 1, 0), h(VERDE_CLARO, 2, 0), h(ROJA, 3, 0), h(BLANCA, 4, 0));
    }

    public static Composicion mitadUnaAmarilla() { return Composicion.de(h(AMARILLA, 2, 5)); }
    public static Composicion mitadUnaRojaParada() { return Composicion.de(v(ROJA, 1, 8)); }
    public static Composicion mitadUnaVerde() { return Composicion.de(h(VERDE_CLARO, 4, 7)); }

    public static Composicion mitadBandera() { return Composicion.de(h(ROSADA, 1, 6), v(ROJA, 2, 8)); }
    public static Composicion mitadEscalonada() { return Composicion.de(h(AMARILLA, 0, 5), h(VERDE_CLARO, 2, 7), h(ROJA, 4, 8)); }

    public static Composicion mitadMariposa() { return Composicion.de(h(NARANJA, 4, 0), v(ROSADA, 0, 9), h(AMARILLA, 2, 4)); }
    public static Composicion mitadRobot() { return Composicion.de(h(VERDE_OSCURO, 0, 4), h(BLANCA, 2, 5), h(ROJA, 2, 8), h(NEGRA, 4, 3)); }
    public static Composicion mitadCohete() { return Composicion.de(v(VERDE_CLARO, 0, 9), v(AMARILLA, 3, 8), h(BLANCA, 5, 7), h(ROJA, 8, 6)); }

    public static Composicion mitadArbol() { return Composicion.de(h(ROSADA, 0, 6), h(ROJA, 2, 8), h(NEGRA, 4, 3)); }

    public static Composicion mariposa() {
        return Composicion.de(v(NEGRA, 2, 9), h(BLANCA, 1, 8), h(VERDE_CLARO, 2, 5), h(AMARILLA, 3, 3), h(ROSADA, 5, 4), h(ROJA, 6, 6));
    }

    public static Composicion gato() {
        return Composicion.de(v(ROJA, 1, 4), h(AMARILLA, 3, 4), h(BLANCA, 5, 6), h(VERDE_CLARO, 7, 3), h(ROSADA, 9, 6));
    }

    public static Composicion cohete() {
        return Composicion.de(v(ROJA, 0, 9), v(VERDE_OSCURO, 2, 8), h(BLANCA, 4, 9), h(VERDE_CLARO, 8, 5), h(ROSADA, 10, 6));
    }

    public static Composicion arbolConSol() {
        return Composicion.de(v(ROJA, 4, 9), h(VERDE_OSCURO, 3, 7), h(VERDE_CLARO, 2, 8), h(BLANCA, 1, 9), h(AMARILLA, 0, 15));
    }

    public static Composicion nube() { return Composicion.de(h(AZUL, 2, 4), h(ROSADA, 1, 6)); }

    public static Composicion escaleraDiagonal() { return Composicion.de(h(AMARILLA, 0, 2), h(ROSADA, 2, 5), h(ROJA, 4, 7)); }

    public static Composicion corral() {
        return Composicion.de(h(CAFE, 3, 8), h(CAFE, 8, 8), v(ROSADA, 4, 8), v(ROSADA, 4, 15));
    }
}
