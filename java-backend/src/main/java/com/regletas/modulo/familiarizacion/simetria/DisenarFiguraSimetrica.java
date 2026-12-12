package com.regletas.modulo.familiarizacion.simetria;

import com.regletas.dominio.Composicion;
import com.regletas.dominio.EjeSimetria;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.condicion.Condicion;
import com.regletas.reto.respuesta.RespuestaComposicion;

import java.util.List;
import java.util.Set;

public class DisenarFiguraSimetrica extends RetoBase<RespuestaComposicion> {

    private final EjeSimetria eje;
    private final List<Condicion> condiciones;
    private final MaterialReto material;

    public DisenarFiguraSimetrica(String id, String titulo, EjeSimetria eje, List<Condicion> condiciones) {
        super(id, titulo,
                "Diseña tu propia figura simétrica usando la línea como espejo."
                        + (condiciones.isEmpty() ? "" : " Además debe cumplir las condiciones."),
                NivelReto.CREADOR, CategoriaActividad.SIMETRIA, RespuestaComposicion.class,
                List.of("Cada vez que pongas una regleta de un lado, pon su pareja del otro."));
        this.eje = eje;
        this.condiciones = List.copyOf(condiciones);
        this.material = MaterialReto.lienzo().eje(eje)
                .condiciones(condiciones.stream().map(Condicion::descripcion).toList()).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaComposicion r) {
        Composicion c = r.composicion();
        if (c.estaVacia()) {
            return Retroalimentacion.otraVez("Tu lienzo te espera. ¡Empieza a cualquier lado de la línea!", null);
        }
        if (c.haySolapamiento()) {
            return Retroalimentacion.casi("Algunas regletas quedaron encimadas.", null, c.idsSolapados());
        }
        boolean fueraDelEje = c.piezas().stream().anyMatch(p -> eje.ladoDe(p) != EjeSimetria.Lado.SOBRE_EL_EJE);
        if (!fueraDelEje) {
            return Retroalimentacion.casi("Construye también a los lados de la línea, no solo encima.", null, Set.of());
        }
        Set<String> sinPareja = c.idsSinReflejo(eje);
        if (!sinPareja.isEmpty()) {
            return Retroalimentacion.casi("Las regletas que parpadean no tienen su pareja en el espejo.",
                    "Debe haber una igual, a la misma distancia, del otro lado.", sinPareja);
        }
        for (Condicion k : condiciones) {
            if (!k.cumple(c)) {
                return Retroalimentacion.casi("¡Es simétrica! Solo falta: " + k.descripcion().toLowerCase() + ".", null, Set.of());
            }
        }
        return Retroalimentacion.creacion("¡Qué figura simétrica tan genial! Quedó guardada en tu galería.");
    }
}
