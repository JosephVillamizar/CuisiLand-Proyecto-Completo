package com.regletas.modulo.familiarizacion.construcciones;

import com.regletas.dominio.Composicion;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.condicion.Condicion;
import com.regletas.reto.respuesta.RespuestaComposicion;

import java.util.List;
import java.util.Set;

public class ComposicionConCondiciones extends RetoBase<RespuestaComposicion> {

    private final List<Condicion> condiciones;
    private final MaterialReto material;

    public ComposicionConCondiciones(String id, String titulo, NivelReto nivel, List<Condicion> condiciones) {
        super(id, titulo,
                nivel == NivelReto.CREADOR
                        ? "Diseña tu propia composición. Debe cumplir todas las condiciones."
                        : "Crea una figura que cumpla la condición.",
                nivel, CategoriaActividad.CONSTRUCCIONES_CREATIVAS, RespuestaComposicion.class,
                List.of("Lee cada condición y marca con tu dedo las que ya cumples."));
        if (condiciones.isEmpty()) throw new IllegalArgumentException("Se necesita al menos una condición");
        this.condiciones = List.copyOf(condiciones);
        this.material = MaterialReto.lienzo()
                .condiciones(condiciones.stream().map(Condicion::descripcion).toList())
                .build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaComposicion r) {
        Composicion c = r.composicion();
        if (c.estaVacia()) {
            return Retroalimentacion.otraVez("Arrastra regletas al lienzo para empezar tu diseño.", null);
        }
        List<Condicion> pendientes = condiciones.stream().filter(k -> !k.cumple(c)).toList();
        if (pendientes.isEmpty()) {
            return nivel() == NivelReto.CREADOR
                    ? Retroalimentacion.creacion("¡Tu diseño cumple todas las condiciones! Quedó guardado en tu galería.")
                    : Retroalimentacion.logrado("¡Cumpliste la condición!");
        }
        int cumplidas = condiciones.size() - pendientes.size();
        String mensaje = cumplidas > 0
                ? "¡Ya cumples " + cumplidas + " de " + condiciones.size() + " condiciones!"
                : "Todavía falta cumplir la condición.";
        return Retroalimentacion.casi(mensaje, "Revisa: " + pendientes.get(0).descripcion(), Set.of());
    }

    public List<Condicion> condiciones() { return condiciones; }
}
