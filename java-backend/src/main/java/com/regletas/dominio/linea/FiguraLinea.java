package com.regletas.dominio.linea;

import java.util.List;
import java.util.Set;

public record FiguraLinea(List<Tramo> tramos, int longitud, boolean cerrada, boolean conRamas, int esquinas,
                          int segmentos, int ancho, int alto, Set<String> extremos, Set<String> puntos) {

    public boolean abierta() { return !cerrada && !conRamas; }

    public boolean esCuadrado() { return cerrada && esquinas == 4 && ancho == alto; }

    public boolean esRectanguloNoCuadrado() { return cerrada && esquinas == 4 && ancho != alto; }

    public List<String> ids() { return tramos.stream().map(Tramo::id).toList(); }
}
