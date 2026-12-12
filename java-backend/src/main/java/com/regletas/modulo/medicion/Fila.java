package com.regletas.modulo.medicion;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Composicion;
import com.regletas.dominio.Regleta;
import com.regletas.dominio.Orientacion;
import com.regletas.reto.Retroalimentacion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public record Fila(int fila, int inicio, Integer total, Integer cantidad, ColorRegleta color, boolean mismoColor,
                   boolean distintos, List<Integer> incluye, int[] entre, String desde) {

    public static Fila de(int fila) { return new Fila(fila, 0, null, null, null, false, false, List.of(), null, null); }

    public Fila total(int t) { return new Fila(fila, inicio, t, cantidad, color, mismoColor, distintos, incluye, entre, desde); }
    public Fila cantidad(int n) { return new Fila(fila, inicio, total, n, color, mismoColor, distintos, incluye, entre, desde); }
    public Fila color(ColorRegleta c) { return new Fila(fila, inicio, total, cantidad, c, mismoColor, distintos, incluye, entre, desde); }
    public Fila todasDelMismoColor() { return new Fila(fila, inicio, total, cantidad, color, true, distintos, incluye, entre, desde); }
    public Fila coloresDistintos() { return new Fila(fila, inicio, total, cantidad, color, mismoColor, true, incluye, entre, desde); }
    public Fila incluye(Integer... l) { return new Fila(fila, inicio, total, cantidad, color, mismoColor, distintos, List.of(l), entre, desde); }
    public Fila entre(int a, int b) { return new Fila(fila, inicio, total, cantidad, color, mismoColor, distintos, incluye, new int[]{a, b}, desde); }
    public Fila desde(int columna, String texto) { return new Fila(fila, columna, total, cantidad, color, mismoColor, distintos, incluye, entre, texto); }

    public List<Regleta> regletasEn(Composicion c) {
        return c.piezas().stream().filter(p -> p.origen().fila() == fila)
                .sorted(Comparator.comparingInt(p -> p.origen().columna())).toList();
    }

    public Optional<Retroalimentacion> revisar(Composicion delNino, Composicion fijas) {
        int n = fila + 1;
        List<Regleta> kr = regletasEn(delNino);
        Set<String> ids = kr.stream().map(Regleta::id).collect(Collectors.toSet());
        if (kr.isEmpty()) return casi("Falta poner regletas en la fila " + n + ".", null, Set.of());
        Set<String> ve = kr.stream().filter(p -> p.longitud() > 1 && p.orientacion() == Orientacion.VERTICAL)
                .map(Regleta::id).collect(Collectors.toSet());
        if (!ve.isEmpty()) return casi("En la fila " + n + " las regletas van en Hz (horizontal). Haz clic sobre ellas para girarlas.", null, ve);
        List<Regleta> todas = new ArrayList<>(regletasEn(fijas));
        todas.addAll(kr);
        todas.sort(Comparator.comparingInt(p -> p.origen().columna()));
        boolean pegadas = true;
        for (int i = 1; i < todas.size(); i++) {
            if (todas.get(i).origen().columna() != todas.get(i - 1).origen().columna() + todas.get(i - 1).longitud()) pegadas = false;
        }
        int medida = todas.stream().mapToInt(Regleta::longitud).sum();
        if (!pegadas) return casi("En la fila " + n + " pon las regletas pegaditas, sin espacios entre ellas.", null, ids);
        if (todas.get(0).origen().columna() != inicio) {
            return casi(desde != null ? ("En la fila " + n + " empieza justo después de " + desde + ".").replace(" de el ", " del ")
                    : "En la fila " + n + " empieza en el borde izquierdo.", null, ids);
        }
        if (color != null && kr.stream().anyMatch(p -> p.color() != color)) {
            return casi("En la fila " + n + " usa solo regletas " + color.plural() + ".", null,
                    kr.stream().filter(p -> p.color() != color).map(Regleta::id).collect(Collectors.toSet()));
        }
        Set<ColorRegleta> colores = kr.stream().map(Regleta::color).collect(Collectors.toSet());
        if (mismoColor && colores.size() > 1) return casi("En la fila " + n + " todas tus regletas deben ser del mismo color.", null, ids);
        if (distintos && colores.size() < kr.size()) return casi("En la fila " + n + " cada regleta debe ser de un color diferente.", null, ids);
        if (total != null && medida != total) {
            return casi("Tus regletas de la fila " + n + " miden " + medida + " unidades. Deben medir " + total + ".",
                    medida < total ? "Le faltan " + (total - medida) + " unidades." : "Le sobran " + (medida - total) + " unidades: cambia una regleta por una más corta.", ids);
        }
        if (cantidad != null && kr.size() != cantidad) {
            return casi("En la fila " + n + " usa exactamente " + cantidad + (cantidad > 1 ? " regletas." : " regleta."), null, ids);
        }
        Set<Integer> largos = new HashSet<>(kr.stream().map(Regleta::longitud).toList());
        for (Integer l : incluye) {
            if (!largos.contains(l)) return casi("En la fila " + n + " debe estar la regleta " + ColorRegleta.deLongitud(l).nombre() + ".", null, Set.of());
        }
        if (entre != null && !(kr.size() == 1 && kr.get(0).longitud() > entre[0] && kr.get(0).longitud() < entre[1])) {
            return casi("En la fila " + n + " pon una sola regleta más larga que " + entre[0] + " y más corta que " + entre[1] + ".", null, ids);
        }
        return Optional.empty();
    }

    private static Optional<Retroalimentacion> casi(String m, String pista, Set<String> ids) {
        return Optional.of(Retroalimentacion.casi(m, pista, ids));
    }

    public static Optional<Retroalimentacion> revisarTodas(List<Fila> filas, Composicion delNino, Composicion fijas) {
        for (Fila f : filas) {
            Optional<Retroalimentacion> r = f.revisar(delNino, fijas);
            if (r.isPresent()) return r;
        }
        return Optional.empty();
    }
}
