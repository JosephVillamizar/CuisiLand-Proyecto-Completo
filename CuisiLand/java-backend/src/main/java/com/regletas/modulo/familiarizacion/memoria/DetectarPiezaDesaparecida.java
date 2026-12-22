package com.regletas.modulo.familiarizacion.memoria;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Composicion;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaColor;

import java.util.List;

public class DetectarPiezaDesaparecida extends RetoBase<RespuestaColor> {

    private final ColorRegleta desaparecida;
    private final MaterialReto material;

    public DetectarPiezaDesaparecida(String id, NivelReto nivel, Composicion original, String idQueDesaparece, int segundos) {
        super(id, "¿Cuál desapareció?",
                "Mira bien las regletas. Cuando se escondan y vuelvan, dime: ¿cuál desapareció?",
                nivel, CategoriaActividad.MEMORIA_VISUAL, RespuestaColor.class,
                List.of("Antes de que se escondan, cuenta las regletas en voz alta.",
                        "Inventa una historia con los colores para recordarlos."));
        this.desaparecida = original.buscar(idQueDesaparece)
                .orElseThrow(() -> new IllegalArgumentException("No existe la pieza " + idQueDesaparece)).color();
        this.material = MaterialReto.lienzo()
                .modelo(original)
                .modificada(original.quitar(idQueDesaparece))
                .segundosObservacion(segundos)
                .paleta(original.colores())
                .build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaColor r) {
        if (r.color() == desaparecida) {
            return Retroalimentacion.logrado("¡Qué buena memoria! Desapareció la regleta " + desaparecida.nombre() + ".");
        }
        return Retroalimentacion.otraVez("Esa sigue ahí. ¡Mira otra vez!", null);
    }
}
