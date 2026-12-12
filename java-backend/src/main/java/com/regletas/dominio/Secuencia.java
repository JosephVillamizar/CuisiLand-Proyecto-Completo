package com.regletas.dominio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public record Secuencia(List<ColorRegleta> elementos) {

    public Secuencia {
        elementos = List.copyOf(elementos == null ? List.of() : elementos);
    }

    public static Secuencia de(ColorRegleta... colores) { return new Secuencia(Arrays.asList(colores)); }

    public static Secuencia repetir(List<ColorRegleta> nucleo, int longitud) {
        if (nucleo.isEmpty()) throw new IllegalArgumentException("El núcleo no puede estar vacío");
        List<ColorRegleta> out = new ArrayList<>(longitud);
        for (int i = 0; i < longitud; i++) out.add(nucleo.get(i % nucleo.size()));
        return new Secuencia(out);
    }

    public int tamano() { return elementos.size(); }

    public ColorRegleta en(int i) { return elementos.get(i); }

    public Set<ColorRegleta> colores() {
        return elementos.isEmpty() ? EnumSet.noneOf(ColorRegleta.class) : EnumSet.copyOf(elementos);
    }

    public Optional<List<ColorRegleta>> nucleo() {
        int n = elementos.size();
        for (int p = 1; p * 2 <= n; p++) {
            boolean periodica = true;
            for (int i = p; i < n && periodica; i++) {
                periodica = elementos.get(i) == elementos.get(i - p);
            }
            if (periodica) return Optional.of(elementos.subList(0, p));
        }
        return Optional.empty();
    }

    public List<ColorRegleta> continuacion(int k) {
        List<ColorRegleta> nc = nucleo().orElseThrow(() ->
                new IllegalStateException("La secuencia no tiene un patrón que se repita"));
        List<ColorRegleta> out = new ArrayList<>(k);
        for (int i = 0; i < k; i++) out.add(nc.get((elementos.size() + i) % nc.size()));
        return out;
    }

    public Secuencia conCambios(Map<Integer, ColorRegleta> cambios) {
        List<ColorRegleta> out = new ArrayList<>(elementos);
        cambios.forEach(out::set);
        return new Secuencia(out);
    }

    public List<Integer> diferencias(Secuencia otra) {
        List<Integer> pos = new ArrayList<>();
        int max = Math.max(tamano(), otra.tamano());
        for (int i = 0; i < max; i++) {
            if (i >= tamano() || i >= otra.tamano() || en(i) != otra.en(i)) pos.add(i);
        }
        return pos;
    }

    public record Inferencia(List<ColorRegleta> nucleo, List<Integer> posicionesConError) {}

    public Optional<Inferencia> inferirPatron(int maxErrores) {
        int n = elementos.size();
        for (int p = 1; p * 3 <= n; p++) {
            List<ColorRegleta> nucleo = new ArrayList<>(p);
            boolean ambiguo = false;
            for (int r = 0; r < p && !ambiguo; r++) {
                Map<ColorRegleta, Integer> votos = new EnumMap<>(ColorRegleta.class);
                for (int i = r; i < n; i += p) votos.merge(elementos.get(i), 1, Integer::sum);
                int max = votos.values().stream().max(Integer::compare).orElse(0);
                List<ColorRegleta> ganadores = votos.entrySet().stream()
                        .filter(e -> e.getValue() == max).map(Map.Entry::getKey).toList();
                if (ganadores.size() != 1) ambiguo = true;
                else nucleo.add(ganadores.get(0));
            }
            if (ambiguo) continue;
            List<Integer> errores = new ArrayList<>();
            for (int i = 0; i < n; i++) if (elementos.get(i) != nucleo.get(i % p)) errores.add(i);
            if (errores.size() <= maxErrores) return Optional.of(new Inferencia(nucleo, errores));
        }
        return nucleo().map(nc -> new Inferencia(nc, List.of()));
    }

    public static String describir(List<ColorRegleta> colores) {
        return colores.stream().map(ColorRegleta::nombre).collect(Collectors.joining(", "));
    }
}
