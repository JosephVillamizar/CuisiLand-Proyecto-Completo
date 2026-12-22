package com.regletas.modulo.familiarizacion.relaciones;

import com.regletas.dominio.Caja;
import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Composicion;
import com.regletas.dominio.Regleta;
import com.regletas.dominio.Relacion;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaMedicion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class UbicarEnElEspacio extends RetoBase<RespuestaMedicion> {

    public record Referencia(Integer indiceFija, Caja caja, ColorRegleta colorDelNino, String nombre) {
        public static Referencia fija(int i, String nombre) { return new Referencia(i, null, null, nombre); }
        public static Referencia caja(Caja c, String nombre) { return new Referencia(null, c, null, nombre); }
        public static Referencia delNino(ColorRegleta c, String nombre) { return new Referencia(null, null, c, nombre); }
    }

    public record Tarea(ColorRegleta color, Relacion relacion, Referencia ref) {
        public String texto() {
            return relacion == null ? "Una " + color.nombre() + " donde quieras"
                    : "Una " + color.nombre() + " " + relacion.frase(ref.nombre());
        }
    }

    private final Composicion fijas;
    private final List<Tarea> tareas;
    private final boolean creacion;
    private final String mensajeFinal;
    private final MaterialReto material;

    public UbicarEnElEspacio(String id, String titulo, String consigna, NivelReto nivel, Composicion fijas,
                             List<Tarea> tareas, boolean creacion, String mensajeFinal, List<String> pistas) {
        super(id, titulo, consigna, nivel, CategoriaActividad.RELACIONES_ESPACIALES, RespuestaMedicion.class, pistas);
        this.fijas = fijas;
        this.tareas = List.copyOf(tareas);
        this.creacion = creacion;
        this.mensajeFinal = mensajeFinal;
        this.material = MaterialReto.lienzo().modelo(fijas)
                .condiciones(tareas.stream().map(Tarea::texto).toList()).cantidadEsperada(tareas.size()).build();
    }

    @Override public MaterialReto material() { return material; }

    public List<Tarea> tareas() { return tareas; }

    private Caja cajaDe(Referencia ref, Composicion delNino) {
        if (ref.caja() != null) return ref.caja();
        if (ref.indiceFija() != null) return Caja.de(fijas.piezas().get(ref.indiceFija()));
        return delNino.piezas().stream().filter(p -> p.color() == ref.colorDelNino()).findFirst().map(Caja::de).orElse(null);
    }

    public List<Regleta> asignar(Composicion delNino) {
        Set<String> usadas = new HashSet<>();
        List<Regleta> out = new ArrayList<>();
        for (Tarea t : tareas) {
            Regleta encontrada = null;
            for (Regleta p : delNino.piezas()) {
                if (p.color() != t.color() || usadas.contains(p.id())) continue;
                if (t.relacion() == null) { encontrada = p; break; }
                Caja ref = cajaDe(t.ref(), delNino);
                if (ref != null && t.relacion().cumple(Caja.de(p), ref)) { encontrada = p; break; }
            }
            if (encontrada != null) usadas.add(encontrada.id());
            out.add(encontrada);
        }
        return out;
    }

    @Override
    public Retroalimentacion evaluar(RespuestaMedicion r) {
        Composicion c = r.composicion();
        if (c.estaVacia()) return Retroalimentacion.otraVez("Arrastra la primera regleta al tablero.", null);
        List<Regleta> asignadas = asignar(c);
        for (int i = 0; i < tareas.size(); i++) {
            if (asignadas.get(i) != null) continue;
            Tarea t = tareas.get(i);
            Set<String> delColor = c.piezas().stream().filter(p -> p.color() == t.color()).map(Regleta::id).collect(Collectors.toSet());
            if (delColor.isEmpty()) return Retroalimentacion.casi("Falta: " + t.texto().toLowerCase() + ".", null, Set.of());
            return Retroalimentacion.casi("Revisa la " + t.color().nombre() + ": debe estar " + t.relacion().frase(t.ref().nombre()) + ".",
                    pistas().isEmpty() ? null : pistas().get(0), delColor);
        }
        Set<String> usadas = asignadas.stream().map(Regleta::id).collect(Collectors.toSet());
        Set<String> sobran = c.piezas().stream().map(Regleta::id).filter(id -> !usadas.contains(id)).collect(Collectors.toSet());
        if (!sobran.isEmpty()) {
            return Retroalimentacion.casi("¡Muy bien ubicadas! Pero sobran regletas que no se piden. Quítalas.", null, sobran);
        }
        return creacion ? Retroalimentacion.creacion(mensajeFinal) : Retroalimentacion.logrado(mensajeFinal);
    }
}
