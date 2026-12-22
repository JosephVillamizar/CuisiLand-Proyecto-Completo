package com.regletas.modulo.familiarizacion.construcciones;

import com.regletas.dominio.Composicion;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.condicion.Condicion;
import com.regletas.reto.respuesta.RespuestaVariasComposiciones;

import java.util.List;
import java.util.Set;

public class VariasFormasMismaIdea extends RetoBase<RespuestaVariasComposiciones> {

    private final int cantidad;
    private final Condicion condicion;
    private final MaterialReto material;

    public VariasFormasMismaIdea(String id, String idea, int cantidad, Condicion condicion) {
        super(id, "Muchas formas de " + idea,
                "Representa " + idea + " de " + cantidad + " maneras diferentes.",
                NivelReto.EXPLORADOR, CategoriaActividad.CONSTRUCCIONES_CREATIVAS, RespuestaVariasComposiciones.class,
                List.of("Cambia una regleta larga por dos más cortitas.",
                        "Prueba usando colores que todavía no has usado."));
        this.cantidad = cantidad;
        this.condicion = condicion;
        MaterialReto.Builder b = MaterialReto.lienzo().cantidadEsperada(cantidad);
        if (condicion != null) b.condiciones(List.of(condicion.descripcion()));
        this.material = b.build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaVariasComposiciones r) {
        List<Composicion> hechas = r.composiciones().stream().filter(c -> !c.estaVacia()).toList();
        if (hechas.isEmpty()) {
            return Retroalimentacion.otraVez("Arrastra regletas para crear tu primera forma.", null);
        }
        if (condicion != null) {
            for (int i = 0; i < hechas.size(); i++) {
                if (!condicion.cumple(hechas.get(i))) {
                    return Retroalimentacion.casi("La forma " + (i + 1) + " todavía no cumple: "
                            + condicion.descripcion().toLowerCase() + ".", null, Set.of());
                }
            }
        }
        for (int i = 0; i < hechas.size(); i++) {
            for (int j = i + 1; j < hechas.size(); j++) {
                if (hechas.get(i).mismaFormaQue(hechas.get(j))) {
                    return Retroalimentacion.casi("Las formas " + (i + 1) + " y " + (j + 1)
                            + " son iguales. ¡Busca otra combinación!", null, Set.of());
                }
            }
        }
        if (hechas.size() < cantidad) {
            return Retroalimentacion.casi("¡Vas muy bien! Llevas " + hechas.size() + " de " + cantidad
                    + " formas diferentes.", null, Set.of());
        }
        return Retroalimentacion.logrado("¡Encontraste " + hechas.size() + " maneras diferentes! Hay muchos caminos para la misma idea.");
    }
}
