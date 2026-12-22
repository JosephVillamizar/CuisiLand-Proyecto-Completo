package com.regletas.modulo.familiarizacion.memoria;

import com.regletas.dominio.Comparador;
import com.regletas.dominio.Composicion;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaComposicion;

import java.util.List;

public class ReconstruirConfiguracion extends RetoBase<RespuestaComposicion> {

    private static final double UMBRAL_CASI = 0.6;

    private final Composicion original;
    private final MaterialReto material;

    public ReconstruirConfiguracion(String id, NivelReto nivel, Composicion original, int segundos) {
        super(id, "Constrúyelo de memoria",
                "Observa la figura " + segundos + " segundos. Luego se esconderá: ¡constrúyela igualita!",
                nivel, CategoriaActividad.MEMORIA_VISUAL, RespuestaComposicion.class,
                List.of("Primero recuerda dónde iba la regleta más larga.",
                        "Cuenta cuántas regletas había de cada color."));
        this.original = original;
        this.material = MaterialReto.lienzo().modelo(original).segundosObservacion(segundos)
                .cantidadEsperada(original.cantidad()).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaComposicion r) {
        if (r.composicion().estaVacia()) {
            return Retroalimentacion.otraVez("¿Qué recuerdas? Empieza con la regleta que más te llamó la atención.", null);
        }
        Comparador.Resultado cmp = Comparador.comparar(original, r.composicion(), true);
        if (cmp.identico()) {
            return Retroalimentacion.logrado("¡Igualita! Tu memoria es increíble.");
        }
        if (cmp.proporcion() >= UMBRAL_CASI) {
            return Retroalimentacion.casi("¡Muy cerca! " + cmp.coincidencias() + " de " + cmp.esperadas()
                    + " regletas están en su lugar.", null, cmp.idsSobrantes());
        }
        return Retroalimentacion.otraVez("¡Buen intento! Puedes volver a mirar el modelo.", null);
    }
}
