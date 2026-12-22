package com.regletas.modulo.familiarizacion.comun;

import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaOpcion;

import java.util.List;

public class ReflexionGuiada extends RetoBase<RespuestaOpcion> {

    private final MaterialReto material;

    public ReflexionGuiada(String id, CategoriaActividad categoria, String pregunta, List<String> tarjetas) {
        super(id, "Cuéntanos cómo lo hiciste",
                pregunta + " Elige las tarjetas que te representen y, si quieres, explícalo con tus palabras.",
                NivelReto.CREADOR, categoria, RespuestaOpcion.class, List.of());
        this.material = MaterialReto.lienzo().opciones(tarjetas).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaOpcion r) {
        if (r.opciones().isEmpty() && sinTexto(r.explicacion())) {
            return Retroalimentacion.otraVez("Elige al menos una tarjeta o cuéntalo con tus palabras.", null);
        }
        return Retroalimentacion.creacion("¡Gracias por compartir tu estrategia! Tu profe la verá al final de la clase.");
    }
}
