package com.regletas.modulo.familiarizacion.patrones;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Secuencia;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaColor;

import java.util.EnumSet;
import java.util.List;

public class SeleccionarSiguientePieza extends RetoBase<RespuestaColor> {

    private final ColorRegleta correcta;
    private final MaterialReto material;

    public SeleccionarSiguientePieza(String id, Secuencia base, List<ColorRegleta> opciones) {
        super(id, "¿Cuál sigue?", "Haz clic en la regleta de la paleta que va después en el tren.",
                NivelReto.EXPLORADOR, CategoriaActividad.PATRONES, RespuestaColor.class,
                List.of("Señala cada regleta con tu dedo y di su color."));
        this.correcta = base.continuacion(1).get(0);
        if (!opciones.contains(correcta)) {
            throw new IllegalArgumentException("Las opciones del reto " + id + " no incluyen la respuesta");
        }
        this.material = MaterialReto.lienzo().secuencia(base).paleta(EnumSet.copyOf(opciones))
                .opciones(opciones.stream().map(Enum::name).toList()).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaColor r) {
        if (r.color() == correcta) {
            return Retroalimentacion.logrado("¡Sí! Después va la regleta " + correcta.nombre() + ".");
        }
        return Retroalimentacion.otraVez("Esa no es. Mira otra vez cómo se repiten los colores.",
                "Fíjate en cuál fue la última regleta del tren.");
    }
}
