package com.regletas.modulo.familiarizacion.patrones;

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

public class SecuenciaConErrorParaCompanero extends RetoBase<RespuestaSecuencia>
        implements GeneraRetoParaCompanero<RespuestaSecuencia> {

    private final int minimoColores;
    private final MaterialReto material = MaterialReto.lienzo()
            .condiciones(List.of("Repite tu grupo al menos 3 veces", "Esconde UN error a propósito"))
            .build();

    public SecuenciaConErrorParaCompanero(String id, String titulo, int minimoColores) {
        super(id, titulo, "Crea un patrón y esconde UN error a propósito. ¡Tu compañero tendrá que encontrarlo!",
                NivelReto.CREADOR, CategoriaActividad.PATRONES, RespuestaSecuencia.class,
                List.of("Primero haz el patrón bien hecho; al final cambia una sola regleta."));
        this.minimoColores = minimoColores;
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaSecuencia r) {
        Optional<Secuencia.Inferencia> inf = r.secuencia().inferirPatron(1);
        if (inf.isEmpty()) {
            return Retroalimentacion.otraVez("No logro descubrir tu patrón. Repite tu grupo al menos 3 veces.", null);
        }
        Secuencia.Inferencia i = inf.get();
        if (new HashSet<>(i.nucleo()).size() < minimoColores) {
            return Retroalimentacion.casi("Usa al menos " + minimoColores + " colores en tu patrón.", null, Set.of());
        }
        if (i.posicionesConError().isEmpty()) {
            return Retroalimentacion.casi("Tu patrón está perfecto... ¡pero falta el error escondido! Cambia una regleta.",
                    null, Set.of());
        }
        return Retroalimentacion.creacion("¡Listo! Escondiste el error en la regleta número "
                + (i.posicionesConError().get(0) + 1) + ". A ver si tu compañero lo encuentra.");
    }

    @Override
    public Reto<?> crearRetoParaCompanero(RespuestaSecuencia creacion, String autorId) {
        Secuencia conError = creacion.secuencia();
        Secuencia.Inferencia i = conError.inferirPatron(1).orElseThrow();
        Secuencia correcta = Secuencia.repetir(i.nucleo(), conError.tamano());
        return new CorregirErrorSecuencia("companero-" + UUID.randomUUID(), "El error escondido de " + autorId,
                NivelReto.CONSTRUCTOR, correcta, conError);
    }
}
