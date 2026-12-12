package com.regletas.dominio;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public record Composicion(List<Regleta> piezas) {

    public Composicion {
        piezas = List.copyOf(piezas == null ? List.of() : piezas);
    }

    public static Composicion vacia() { return new Composicion(List.of()); }

    public static Composicion de(Regleta... piezas) { return new Composicion(List.of(piezas)); }

    public Composicion agregar(Regleta r) {
        List<Regleta> nuevas = new ArrayList<>(piezas);
        nuevas.add(r);
        return new Composicion(nuevas);
    }

    public Composicion quitar(String id) {
        return new Composicion(piezas.stream().filter(p -> !p.id().equals(id)).toList());
    }

    public Composicion reemplazar(Regleta r) {
        return new Composicion(piezas.stream().map(p -> p.id().equals(r.id()) ? r : p).toList());
    }

    public Composicion unir(Composicion otra) {
        List<Regleta> nuevas = new ArrayList<>(piezas);
        nuevas.addAll(otra.piezas());
        return new Composicion(nuevas);
    }

    public Composicion desplazada(int df, int dc) {
        return new Composicion(piezas.stream().map(p -> p.desplazada(df, dc)).toList());
    }

    public Composicion normalizada() {
        if (piezas.isEmpty()) return this;
        int minF = Integer.MAX_VALUE, minC = Integer.MAX_VALUE;
        for (Celda c : celdasOcupadas()) {
            minF = Math.min(minF, c.fila());
            minC = Math.min(minC, c.columna());
        }
        return desplazada(-minF, -minC);
    }

    public Composicion reflejada(EjeSimetria eje) {
        return new Composicion(piezas.stream().map(p -> p.reflejada(eje)).toList());
    }

    public Optional<Regleta> buscar(String id) {
        return piezas.stream().filter(p -> p.id().equals(id)).findFirst();
    }

    public int cantidad() { return piezas.size(); }

    public boolean estaVacia() { return piezas.isEmpty(); }

    public int longitudTotal() { return piezas.stream().mapToInt(Regleta::longitud).sum(); }

    public Set<ColorRegleta> colores() {
        return piezas.stream().map(Regleta::color)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(ColorRegleta.class)));
    }

    public Map<ColorRegleta, Long> conteoPorColor() {
        Map<ColorRegleta, Long> conteo = new EnumMap<>(ColorRegleta.class);
        piezas.forEach(p -> conteo.merge(p.color(), 1L, Long::sum));
        return conteo;
    }

    public Set<Huella> huellas() {
        return piezas.stream().map(Regleta::huella).collect(Collectors.toSet());
    }

    public Set<Celda> celdasOcupadas() {
        Set<Celda> celdas = new HashSet<>();
        piezas.forEach(p -> celdas.addAll(p.celdas()));
        return celdas;
    }

    public Set<String> idsSolapados() {
        Map<Celda, List<String>> ocupacion = new HashMap<>();
        for (Regleta p : piezas) {
            for (Celda c : p.celdas()) {
                ocupacion.computeIfAbsent(c, k -> new ArrayList<>()).add(p.id());
            }
        }
        Set<String> ids = new LinkedHashSet<>();
        ocupacion.values().stream().filter(l -> l.size() > 1).forEach(ids::addAll);
        return ids;
    }

    public boolean haySolapamiento() { return !idsSolapados().isEmpty(); }

    public boolean cabeEn(int filas, int columnas) {
        return celdasOcupadas().stream().allMatch(c ->
                c.fila() >= 0 && c.fila() < filas && c.columna() >= 0 && c.columna() < columnas);
    }

    public boolean mismaFormaQue(Composicion otra) {
        return normalizada().huellas().equals(otra.normalizada().huellas());
    }

    public boolean mismaDisposicionQue(Composicion otra) {
        return huellas().equals(otra.huellas());
    }

    public boolean esSimetrica(EjeSimetria eje) {
        return idsSinReflejo(eje).isEmpty();
    }

    public Set<String> idsSinReflejo(EjeSimetria eje) {
        Set<Huella> presentes = huellas();
        Set<String> ids = new LinkedHashSet<>();
        for (Regleta p : piezas) {
            if (!presentes.contains(p.reflejada(eje).huella())) ids.add(p.id());
        }
        return ids;
    }
}
