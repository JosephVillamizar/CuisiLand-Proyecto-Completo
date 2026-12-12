package com.regletas.modulo.familiarizacion.construcciones;

import com.regletas.dominio.Comparador;
import com.regletas.dominio.Composicion;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaComposicion;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ReproducirModelo extends RetoBase<RespuestaComposicion> {

    private final Composicion modelo;
    private final MaterialReto material;

    public ReproducirModelo(String id, String nombreFigura, Composicion modelo) {
        super(id, "Copia " + nombreFigura,
                "Mira el modelo y construye uno igualito a su lado.",
                NivelReto.CONSTRUCTOR, CategoriaActividad.CONSTRUCCIONES_CREATIVAS, RespuestaComposicion.class,
                List.of("Empieza por la regleta más larga del modelo.",
                        "Cuenta cuántas regletas de cada color tiene el modelo."));
        this.modelo = modelo;
        this.material = MaterialReto.lienzo().modelo(modelo).cantidadEsperada(modelo.cantidad()).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaComposicion r) {
        Composicion c = r.composicion();
        if (c.estaVacia()) {
            return Retroalimentacion.otraVez("Mira el modelo y arrastra tu primera regleta.", null);
        }
        Comparador.Resultado cmp = Comparador.comparar(modelo, c, true);
        if (cmp.identico()) {
            return Retroalimentacion.logrado("¡Idéntica al modelo! Tienes ojo de constructor.");
        }
        if (c.conteoPorColor().equals(modelo.conteoPorColor())) {
            return Retroalimentacion.casi("Tienes todas las regletas correctas. Revisa dónde va cada una.",
                    null, cmp.idsSobrantes());
        }
        if (cmp.idsSobrantes().isEmpty()) {
            String faltan = cmp.faltantes().stream().map(h -> h.color().nombre()).distinct()
                    .collect(Collectors.joining(", "));
            return Retroalimentacion.casi("¡Casi! Te faltan " + cmp.faltantes().size() + " regletas.",
                    "Busca regletas de color: " + faltan, Set.of());
        }
        return Retroalimentacion.casi("Llevas " + cmp.coincidencias() + " de " + cmp.esperadas()
                + " regletas en su lugar. Las que parpadean no están en el modelo.", null, cmp.idsSobrantes());
    }

    public Composicion modelo() { return modelo; }
}
