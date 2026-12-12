package com.regletas.modulo.medicion;

import com.regletas.dominio.linea.AnalizadorLineas;
import com.regletas.dominio.linea.FiguraLinea;
import com.regletas.dominio.linea.Tramo;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaLineas;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class LineaPoligonal extends RetoBase<RespuestaLineas> {

    public record Requisito(Boolean cerrada, Integer total, Integer minSegmentos, Integer segmentos, Integer lados,
                            String forma, int cantidad, boolean distintos, List<Integer> usa) {
        public static Requisito lineaAbierta() { return new Requisito(false, null, null, null, null, null, 1, false, List.of()); }
        public static Requisito poligono() { return new Requisito(true, null, null, null, null, null, 1, false, List.of()); }
        public Requisito total(int t) { return new Requisito(cerrada, t, minSegmentos, segmentos, lados, forma, cantidad, distintos, usa); }
        public Requisito minSegmentos(int n) { return new Requisito(cerrada, total, n, segmentos, lados, forma, cantidad, distintos, usa); }
        public Requisito segmentos(int n) { return new Requisito(cerrada, total, minSegmentos, n, lados, forma, cantidad, distintos, usa); }
        public Requisito lados(int n) { return new Requisito(cerrada, total, minSegmentos, segmentos, n, forma, cantidad, distintos, usa); }
        public Requisito forma(String f) { return new Requisito(cerrada, total, minSegmentos, segmentos, lados, f, cantidad, distintos, usa); }
        public Requisito varias(int n, boolean distintas) { return new Requisito(cerrada, total, minSegmentos, segmentos, lados, forma, n, distintas, usa); }
        public Requisito usa(Integer... l) { return new Requisito(cerrada, total, minSegmentos, segmentos, lados, forma, cantidad, distintos, List.of(l)); }

        boolean cumple(FiguraLinea f) {
            if (cerrada != null && f.cerrada() != cerrada) return false;
            if (total != null && f.longitud() != total) return false;
            if (minSegmentos != null && f.segmentos() < minSegmentos) return false;
            if (segmentos != null && f.segmentos() != segmentos) return false;
            if (lados != null && f.esquinas() != lados) return false;
            if ("cuadrado".equals(forma) && !f.esCuadrado()) return false;
            if ("rectangulo".equals(forma) && !f.esRectanguloNoCuadrado()) return false;
            return !"rect4".equals(forma) || f.esquinas() == 4;
        }
    }

    private final List<Tramo> fijos;
    private final List<int[]> estrellas;
    private final boolean cerrarEstrellas;
    private final Requisito requisito;
    private final Pregunta pregunta;
    private final boolean sinConstruir, creacion;
    private final String mensaje;
    private final MaterialReto material;

    public LineaPoligonal(String id, String titulo, String consigna, NivelReto nivel, CategoriaActividad cat,
                          List<Tramo> fijos, List<int[]> estrellas, boolean cerrarEstrellas, Requisito requisito,
                          Pregunta pregunta, boolean sinConstruir, boolean creacion, String mensaje, List<String> pistas) {
        super(id, titulo, consigna, nivel, cat, RespuestaLineas.class, pistas);
        this.fijos = List.copyOf(fijos);
        this.estrellas = List.copyOf(estrellas);
        this.cerrarEstrellas = cerrarEstrellas;
        this.requisito = requisito;
        this.pregunta = pregunta;
        this.sinConstruir = sinConstruir;
        this.creacion = creacion;
        this.mensaje = mensaje;
        MaterialReto.Builder b = MaterialReto.lienzo().tableroDeLineas(fijos, estrellas);
        if (pregunta != null) b.pregunta(pregunta.texto()).opciones(pregunta.opciones());
        if (sinConstruir) b.paleta(java.util.EnumSet.noneOf(com.regletas.dominio.ColorRegleta.class));
        this.material = b.build();
    }

    @Override public MaterialReto material() { return material; }

    private static Retroalimentacion casi(String m, String pista, FiguraLinea f) {
        return Retroalimentacion.casi(m, pista, f == null ? Set.of() : new HashSet<>(f.ids()));
    }

    @Override
    public Retroalimentacion evaluar(RespuestaLineas r) {
        Set<String> elegidas = r.opcion() == null ? Set.of() : Set.of(r.opcion());
        if (sinConstruir) {
            Optional<Retroalimentacion> p = pregunta.revisar(r.numero(), elegidas, false, null);
            return p.orElseGet(() -> Retroalimentacion.logrado(mensaje));
        }
        if (r.tramos().isEmpty()) return Retroalimentacion.otraVez("Arrastra una regleta sobre una línea de la cuadrícula para empezar.", null);
        List<Tramo> todos = new ArrayList<>(fijos);
        todos.addAll(r.tramos());
        List<FiguraLinea> figuras = AnalizadorLineas.analizar(todos);
        Optional<FiguraLinea> ramas = figuras.stream().filter(FiguraLinea::conRamas).findFirst();
        if (ramas.isPresent()) {
            return casi("Una regleta toca la mitad de otra o se cruzan. En una línea poligonal cada regleta se une solo por sus puntas.", null, ramas.get());
        }
        FiguraLinea principal = figuras.get(0);

        if (!estrellas.isEmpty()) {
            List<String> st = estrellas.stream().map(e -> e[0] + "," + e[1]).toList();
            Optional<FiguraLinea> fo = figuras.stream().filter(f -> f.puntos().containsAll(st)).findFirst();
            if (fo.isEmpty()) return casi("Tu línea todavía no pasa por todas las estrellas.", pistas().isEmpty() ? null : pistas().get(0), null);
            FiguraLinea f = fo.get();
            int necesaria = 0;
            for (int i = 1; i < estrellas.size(); i++) necesaria += distancia(estrellas.get(i - 1), estrellas.get(i));
            if (cerrarEstrellas) {
                necesaria += distancia(estrellas.get(estrellas.size() - 1), estrellas.get(0));
                if (!f.cerrada()) return casi("¡Casi! Ahora vuelve a la estrella 1 para cerrar la figura.", null, f);
            } else {
                if (!f.abierta()) return casi("Une las estrellas en orden sin cerrar la figura.", null, f);
                if (!(f.extremos().contains(st.get(0)) && f.extremos().contains(st.get(st.size() - 1)))) {
                    return casi("La línea debe empezar en la estrella 1 y terminar en la última estrella.", null, f);
                }
                List<String> camino = AnalizadorLineas.recorrido(f, st.get(0));
                for (int i = 1; i < st.size(); i++) {
                    if (camino.indexOf(st.get(i)) < camino.indexOf(st.get(i - 1))) return casi("Une las estrellas en orden: 1, 2, 3...", null, f);
                }
            }
            if (f.longitud() != necesaria) return casi("Ve de una estrella a la siguiente en línea recta, por el camino más corto.", null, f);
            if (figuras.size() > 1) return Retroalimentacion.casi("Hay regletas sueltas que no forman parte de la constelación. Quítalas.", null,
                    figuras.stream().filter(x -> x != f).flatMap(x -> x.ids().stream()).collect(Collectors.toSet()));
            principal = f;
        }

        if (requisito != null) {
            List<FiguraLinea> ok = figuras.stream().filter(requisito::cumple).toList();
            int quiero = requisito.cantidad();
            if (ok.size() >= quiero && figuras.size() == quiero) {
                if (requisito.distintos() && ok.stream().map(f -> Math.min(f.ancho(), f.alto()) + "x" + Math.max(f.ancho(), f.alto()))
                        .collect(Collectors.toSet()).size() < quiero) {
                    return casi("Tus dos rectángulos son iguales. Haz uno con otros lados.", null, ok.get(1));
                }
                if (!requisito.usa().isEmpty()) {
                    List<Integer> usadas = ok.get(0).tramos().stream().map(Tramo::longitud).sorted().toList();
                    if (!usadas.equals(requisito.usa().stream().sorted().toList())) {
                        return casi("Usa exactamente las regletas que se piden.", null, ok.get(0));
                    }
                }
                principal = ok.get(0);
            } else {
                if (figuras.size() > quiero && ok.size() >= quiero) {
                    return Retroalimentacion.casi("Hay regletas de más. Quita las que no forman parte de tu figura.", null,
                            figuras.stream().filter(f -> !ok.contains(f)).flatMap(f -> f.ids().stream()).collect(Collectors.toSet()));
                }
                FiguraLinea f = figuras.stream().filter(x -> !ok.contains(x)).findFirst().orElse(figuras.get(0));
                Requisito q = requisito;
                if (Boolean.TRUE.equals(q.cerrada()) && !f.cerrada())
                    return casi("Tu línea está abierta: el final no se junta con el principio. Ciérrala para formar un polígono.", pistas().isEmpty() ? null : pistas().get(0), f);
                if (Boolean.FALSE.equals(q.cerrada()) && f.cerrada()) return casi("Tu línea está cerrada. Esta vez debe quedar abierta.", null, f);
                if (q.total() != null && f.longitud() != q.total()) {
                    return casi((f.cerrada() ? "Tu polígono tiene un contorno de " : "Tu línea mide ") + f.longitud() + " unidades. Debe medir " + q.total() + ".",
                            f.longitud() < q.total() ? "Le faltan " + (q.total() - f.longitud()) + " unidades." : "Le sobran " + (f.longitud() - q.total()) + " unidades.", f);
                }
                if ("cuadrado".equals(q.forma())) return casi("Un cuadrado tiene 4 lados que miden lo mismo.", null, f);
                if ("rectangulo".equals(q.forma())) return casi(f.esquinas() == 4 ? "Tu figura es un cuadrado. El rectángulo debe tener dos lados largos y dos cortos." : "Un rectángulo tiene 4 lados y 4 esquinas.", null, f);
                if ("rect4".equals(q.forma())) return casi("Cada figura debe ser un rectángulo: 4 lados y 4 esquinas.", null, f);
                if (q.lados() != null) return casi("Tu polígono tiene " + f.esquinas() + " lados. Debe tener " + q.lados() + ".", null, f);
                if (q.segmentos() != null) return casi("Tu línea tiene " + f.segmentos() + " segmentos. Debe tener " + q.segmentos() + ".", "Un segmento termina cada vez que la línea dobla.", f);
                if (q.minSegmentos() != null) return casi("Tu línea tiene " + f.segmentos() + " segmentos. Debe tener al menos " + q.minSegmentos() + ": haz que doble.", null, f);
                if (quiero > 1) return Retroalimentacion.casi("Llevas " + ok.size() + " de " + quiero + " figuras.", null, Set.of());
                return casi("Une todas las regletas en una sola figura, punta con punta.", null, f);
            }
        }
        if (pregunta != null) {
            Optional<Retroalimentacion> p = pregunta.revisar(r.numero(), elegidas, true, principal.longitud());
            if (p.isPresent()) return p.get();
        }
        String m = mensaje.replace("{t}", String.valueOf(principal.longitud()));
        return creacion ? Retroalimentacion.creacion(m) : Retroalimentacion.logrado(m);
    }

    private static int distancia(int[] a, int[] b) { return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]); }
}
