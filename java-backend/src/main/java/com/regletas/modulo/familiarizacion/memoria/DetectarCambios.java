package com.regletas.modulo.familiarizacion.memoria;

import com.regletas.dominio.Composicion;
import com.regletas.dominio.Regleta;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaSeleccion;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class DetectarCambios extends RetoBase<RespuestaSeleccion> {

    private final Set<String> cambiadas;
    private final MaterialReto material;

    public DetectarCambios(String id, NivelReto nivel, Composicion original, Composicion modificada, int segundos) {
        super(id, "¿Qué cambió?",
                consignaPara(cambiadasEntre(original, modificada).size()),
                nivel, CategoriaActividad.MEMORIA_VISUAL, RespuestaSeleccion.class,
                List.of("Fíjate en dónde empieza y dónde termina cada regleta.",
                        "Recuerda qué regleta estaba más cerca del borde."));
        this.cambiadas = cambiadasEntre(original, modificada);
        if (cambiadas.isEmpty()) throw new IllegalArgumentException("El reto " + id + " no tiene cambios");
        this.material = MaterialReto.lienzo().modelo(original).modificada(modificada)
                .segundosObservacion(segundos).cantidadEsperada(cambiadas.size()).build();
    }

    private static String consignaPara(int n) {
        return n == 1
                ? "Observa con atención. Una regleta se va a mover... ¡tócala!"
                : "Observa con atención. " + n + " regletas van a cambiar de lugar. ¡Encuéntralas todas!";
    }

    static Set<String> cambiadasEntre(Composicion original, Composicion modificada) {
        Set<String> ids = new LinkedHashSet<>();
        for (Regleta m : modificada.piezas()) {
            boolean igual = original.buscar(m.id()).map(o -> o.huella().equals(m.huella())).orElse(false);
            if (!igual) ids.add(m.id());
        }
        return ids;
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaSeleccion r) {
        Set<String> aciertos = new HashSet<>(r.idsPiezas());
        aciertos.retainAll(cambiadas);
        Set<String> equivocadas = new HashSet<>(r.idsPiezas());
        equivocadas.removeAll(cambiadas);

        if (aciertos.size() == cambiadas.size() && equivocadas.isEmpty()) {
            return Retroalimentacion.logrado(cambiadas.size() == 1
                    ? "¡La encontraste! Tienes ojos de águila."
                    : "¡Encontraste los " + cambiadas.size() + " cambios! Tienes ojos de águila.");
        }
        if (!aciertos.isEmpty()) {
            String extra = equivocadas.isEmpty() ? "" : " Una de las que marcaste no cambió.";
            return Retroalimentacion.casi("¡Encontraste " + aciertos.size() + " de " + cambiadas.size() + "!" + extra,
                    null, aciertos);
        }
        return Retroalimentacion.otraVez("Esa regleta está en el mismo lugar. ¡Busca otra!", null);
    }
}
