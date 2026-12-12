package com.regletas.modulo.familiarizacion.patrones;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Secuencia;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.GeneraRetoParaCompanero;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaSecuencia;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class InventarPatron extends RetoBase<RespuestaSecuencia> implements GeneraRetoParaCompanero<RespuestaSecuencia> {

    private final int minimoColores;
    private final int minimoRepeticiones;
    private final MaterialReto material;

    public InventarPatron(String id, int minimoColores, int minimoRepeticiones) {
        super(id, "Inventa tu patrón",
                "Inventa un patrón con al menos " + minimoColores + " colores, repítelo "
                        + minimoRepeticiones + " veces y escribe su regla.",
                NivelReto.CREADOR, CategoriaActividad.PATRONES, RespuestaSecuencia.class,
                List.of("Primero arma tu grupito de colores. Luego cópialo igualito."));
        this.minimoColores = minimoColores;
        this.minimoRepeticiones = minimoRepeticiones;
        this.material = MaterialReto.lienzo()
                .condiciones(List.of("Al menos " + minimoColores + " colores",
                        "Repetir el grupo " + minimoRepeticiones + " veces", "Escribir la regla"))
                .build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaSecuencia r) {
        Secuencia s = r.secuencia();
        if (s.tamano() < 2) {
            return Retroalimentacion.otraVez("Arrastra regletas para armar tu tren.", null);
        }
        Optional<List<ColorRegleta>> nucleo = s.nucleo();
        if (nucleo.isEmpty()) {
            return Retroalimentacion.casi("Tu tren es muy creativo, pero no encuentro un grupo que se repita.",
                    "Elige un grupo de colores y cópialo igualito varias veces.", Set.of());
        }
        List<ColorRegleta> nc = nucleo.get();
        int distintos = new HashSet<>(nc).size();
        if (distintos < minimoColores) {
            return Retroalimentacion.casi("Tu patrón usa " + distintos + " color(es). Usa al menos " + minimoColores + ".",
                    null, Set.of());
        }
        if (s.tamano() / nc.size() < minimoRepeticiones) {
            return Retroalimentacion.casi("¡Buen patrón! Repite tu grupo hasta completar " + minimoRepeticiones + " veces.",
                    null, Set.of());
        }
        if (sinTexto(r.regla())) {
            return Retroalimentacion.casi("¡Patrón perfecto! Ahora escribe o graba la regla: ¿qué se repite?", null, Set.of());
        }
        return Retroalimentacion.creacion("¡Patrón guardado! Tu grupo es: " + Secuencia.describir(nc)
                + ". Ahora un compañero puede intentar continuarlo.");
    }

    @Override
    public Reto<?> crearRetoParaCompanero(RespuestaSecuencia creacion, String autorId) {
        return new ContinuarSecuencia("companero-" + UUID.randomUUID(), "El patrón de " + autorId,
                NivelReto.CONSTRUCTOR, creacion.secuencia(), 2);
    }
}
