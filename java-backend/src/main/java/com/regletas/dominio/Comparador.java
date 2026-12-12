package com.regletas.dominio;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class Comparador {

    private Comparador() {}

    public record Resultado(int esperadas, int coincidencias, List<Huella> faltantes, Set<String> idsSobrantes) {
        public boolean identico() { return faltantes.isEmpty() && idsSobrantes.isEmpty(); }

        public double proporcion() { return esperadas == 0 ? 1.0 : (double) coincidencias / esperadas; }
    }

    public static Resultado comparar(Composicion esperada, Composicion respuesta, boolean permitirTraslado) {
        int mejorDf = 0, mejorDc = 0;
        if (permitirTraslado) {
            int mejor = -1;
            Set<Huella> objetivo = esperada.huellas();
            for (Regleta e : esperada.piezas()) {
                for (Regleta r : respuesta.piezas()) {
                    if (e.color() != r.color() || e.orientacion() != r.orientacion()) continue;
                    int df = e.origen().fila() - r.origen().fila();
                    int dc = e.origen().columna() - r.origen().columna();
                    int coincidencias = 0;
                    for (Regleta p : respuesta.piezas()) {
                        if (objetivo.contains(p.huella().desplazada(df, dc))) coincidencias++;
                    }
                    if (coincidencias > mejor) {
                        mejor = coincidencias;
                        mejorDf = df;
                        mejorDc = dc;
                    }
                }
            }
        }
        Composicion alineada = respuesta.desplazada(mejorDf, mejorDc);
        Set<Huella> dadas = alineada.huellas();
        Set<Huella> esperadas = esperada.huellas();

        List<Huella> faltantes = new ArrayList<>();
        for (Huella h : esperadas) if (!dadas.contains(h)) faltantes.add(h);

        Set<String> sobrantes = new LinkedHashSet<>();
        for (Regleta p : alineada.piezas()) if (!esperadas.contains(p.huella())) sobrantes.add(p.id());

        return new Resultado(esperadas.size(), esperadas.size() - faltantes.size(), faltantes, sobrantes);
    }
}
