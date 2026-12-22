package com.regletas.modulo.familiarizacion.construcciones;

import com.regletas.dominio.Composicion;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaComposicion;

import java.util.List;
import java.util.Set;

public class ConstruccionLibre extends RetoBase<RespuestaComposicion> {

    private final int minimoPiezas;
    private final MaterialReto material = MaterialReto.lienzo().build();

    public ConstruccionLibre(String id, String tema, int minimoPiezas) {
        super(id, "Construye " + tema,
                "Construye " + tema + " con las regletas que quieras. Después cuéntanos qué es.",
                NivelReto.EXPLORADOR, CategoriaActividad.CONSTRUCCIONES_CREATIVAS, RespuestaComposicion.class,
                List.of("Haz clic en una regleta del tablero para cambiarla de Hz a Ve.",
                        "Piensa: ¿lo que imaginas es alto, largo o redondo?"));
        this.minimoPiezas = minimoPiezas;
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaComposicion r) {
        Composicion c = r.composicion();
        if (c.estaVacia()) {
            return Retroalimentacion.otraVez("¡Tu lienzo te espera! Arrastra una regleta para empezar.", null);
        }
        if (c.cantidad() < minimoPiezas) {
            return Retroalimentacion.casi("¡Buen comienzo! Usa al menos " + minimoPiezas + " regletas.", null, Set.of());
        }
        if (c.haySolapamiento()) {
            return Retroalimentacion.casi("Algunas regletas quedaron una encima de otra. ¡Muévelas un poquito!",
                    null, c.idsSolapados());
        }
        if (sinTexto(r.descripcion())) {
            return Retroalimentacion.casi("¡Qué construcción tan interesante! ¿Qué es? Escríbelo o grábalo con tu voz.",
                    null, Set.of());
        }
        return Retroalimentacion.creacion("¡Guardamos tu creación: \"" + r.descripcion().trim() + "\"!");
    }
}
