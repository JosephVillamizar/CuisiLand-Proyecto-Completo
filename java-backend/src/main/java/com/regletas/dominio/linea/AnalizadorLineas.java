package com.regletas.dominio.linea;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Analiza tramos de regleta colocados sobre una cuadrícula y los agrupa en figuras.
 *
 * <p>Cada tramo se descompone en lados de la cuadrícula. Los lados que comparten un vértice se unen
 * con una estructura de conjuntos disjuntos (unión y búsqueda de raíz), de modo que cada componente
 * conectado se devuelve como una {@link FiguraLinea}.</p>
 */
public final class AnalizadorLineas {

    private AnalizadorLineas() {}

    /**
     * Agrupa los tramos en figuras conectadas.
     *
     * @param tramos tramos de regleta ya colocados en la cuadrícula
     * @return una figura por cada grupo de tramos conectados entre sí
     */
    public static List<FiguraLinea> analizar(List<Tramo> tramos) {

        Map<String, String> padre = new HashMap<>();
        record Lado(String clave, Tramo tramo, String a, String b, char dir) {}
        List<Lado> lados = new ArrayList<>();
        for (Tramo t : tramos) {
            for (String l : t.lados()) {
                String[] xy = l.substring(1).split(",");
                int x = Integer.parseInt(xy[0]), y = Integer.parseInt(xy[1]);
                String a = x + "," + y, b = l.charAt(0) == 'h' ? (x + 1) + "," + y : x + "," + (y + 1);
                lados.add(new Lado(l, t, a, b, l.charAt(0)));
                unir(padre, a, b);
            }
        }

        Map<String, List<Lado>> grupos = new LinkedHashMap<>();
        for (Lado l : lados) grupos.computeIfAbsent(raiz(padre, l.a()), k -> new ArrayList<>()).add(l);

        List<FiguraLinea> figuras = new ArrayList<>();
        for (List<Lado> g : grupos.values()) {
            Map<String, Integer> grado = new HashMap<>();
            Map<String, Set<Character>> dirs = new HashMap<>();
            Set<Tramo> ts = new LinkedHashSet<>();
            for (Lado l : g) {
                ts.add(l.tramo());
                for (String p : List.of(l.a(), l.b())) {
                    grado.merge(p, 1, Integer::sum);
                    dirs.computeIfAbsent(p, k -> new HashSet<>()).add(l.dir());
                }
            }
            boolean ramas = grado.values().stream().anyMatch(d -> d > 2);
            boolean cerrada = !ramas && grado.values().stream().allMatch(d -> d == 2);
            int esquinas = (int) grado.keySet().stream().filter(p -> grado.get(p) == 2 && dirs.get(p).size() == 2).count();
            int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
            for (String p : grado.keySet()) {
                String[] xy = p.split(",");
                int x = Integer.parseInt(xy[0]), y = Integer.parseInt(xy[1]);
                minX = Math.min(minX, x); maxX = Math.max(maxX, x); minY = Math.min(minY, y); maxY = Math.max(maxY, y);
            }
            Set<String> extremos = new LinkedHashSet<>();
            grado.forEach((p, d) -> { if (d == 1) extremos.add(p); });
            figuras.add(new FiguraLinea(List.copyOf(ts), g.size(), cerrada, ramas, esquinas,
                    cerrada ? esquinas : esquinas + 1, maxX - minX, maxY - minY, extremos, Set.copyOf(grado.keySet())));
        }
        figuras.sort(Comparator.comparingInt(FiguraLinea::longitud).reversed());
        return figuras;
    }

    /**
     * Devuelve el orden en que se recorre una figura partiendo de un vértice.
     *
     * @param f figura a recorrer
     * @param desde vértice inicial en formato {@code "x,y"}
     * @return vértices en el orden del recorrido
     */
    public static List<String> recorrido(FiguraLinea f, String desde) {
        Map<String, List<String>> vecinos = new HashMap<>();
        for (Tramo t : f.tramos()) {
            for (String l : t.lados()) {
                String[] xy = l.substring(1).split(",");
                int x = Integer.parseInt(xy[0]), y = Integer.parseInt(xy[1]);
                String a = x + "," + y, b = l.charAt(0) == 'h' ? (x + 1) + "," + y : x + "," + (y + 1);
                vecinos.computeIfAbsent(a, k -> new ArrayList<>()).add(b);
                vecinos.computeIfAbsent(b, k -> new ArrayList<>()).add(a);
            }
        }
        List<String> camino = new ArrayList<>(List.of(desde));
        Set<String> vistos = new HashSet<>(camino);
        String actual = desde;
        while (true) {
            String sig = vecinos.getOrDefault(actual, List.of()).stream().filter(n -> !vistos.contains(n)).findFirst().orElse(null);
            if (sig == null) return camino;
            camino.add(sig); vistos.add(sig); actual = sig;
        }
    }

    private static String raiz(Map<String, String> padre, String a) {
        padre.putIfAbsent(a, a);
        String p = padre.get(a);
        if (p.equals(a)) return a;
        String r = raiz(padre, p);
        padre.put(a, r);
        return r;
    }

    private static void unir(Map<String, String> padre, String a, String b) {
        padre.put(raiz(padre, a), raiz(padre, b));
    }
}
