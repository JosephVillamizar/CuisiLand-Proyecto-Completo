package com.regletas.modulo.familiarizacion.patrones;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Secuencia;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaOpcion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class IdentificarRegularidad extends RetoBase<RespuestaOpcion> {

    private final String correcta;
    private final MaterialReto material;

    public IdentificarRegularidad(String id, NivelReto nivel, Secuencia secuencia) {
        super(id, "¿Qué se repite?",
                "¿Qué es lo que se repite en este tren? Elige la tarjeta y cuéntale a tu compañero cómo lo supiste.",
                nivel, CategoriaActividad.PATRONES, RespuestaOpcion.class,
                List.of("Tapa con tu mano el final del tren y mira solo el comienzo."));
        List<ColorRegleta> nucleo = secuencia.nucleo().orElseThrow();
        this.correcta = "Se repite: " + Secuencia.describir(nucleo);

        List<String> opciones = new ArrayList<>();
        opciones.add(correcta);
        opciones.add("Se repite solo la regleta " + nucleo.get(0).nombre());
        List<ColorRegleta> largo = new ArrayList<>(nucleo);
        largo.add(nucleo.get(nucleo.size() - 1));
        opciones.add("Se repite: " + Secuencia.describir(largo));
        opciones.add("No se repite nada");
        Collections.shuffle(opciones, new Random(id.hashCode()));
        this.material = MaterialReto.lienzo().secuencia(secuencia).opciones(opciones).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaOpcion r) {
        if (r.opciones().size() == 1 && r.opciones().contains(correcta)) {
            return Retroalimentacion.logrado("¡Exacto! " + correcta + ".");
        }
        return Retroalimentacion.otraVez("Mmm, mira de nuevo. Busca el grupo de colores que aparece una y otra vez.", null);
    }
}
