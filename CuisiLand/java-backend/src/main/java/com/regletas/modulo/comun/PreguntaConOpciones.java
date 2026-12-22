package com.regletas.modulo.comun;

import com.regletas.dominio.Composicion;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaOpcion;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PreguntaConOpciones extends RetoBase<RespuestaOpcion> {

    private final Set<String> correctas;
    private final String explicacion;
    private final MaterialReto material;

    public PreguntaConOpciones(String id, String titulo, NivelReto nivel, CategoriaActividad categoria,
                               Composicion escena, String pregunta, List<String> opciones, Set<String> correctas,
                               String explicacion, List<String> pistas) {
        super(id, titulo, "Observa el tablero y responde: " + pregunta, nivel, categoria, RespuestaOpcion.class, pistas);
        this.correctas = Set.copyOf(correctas);
        this.explicacion = explicacion;
        this.material = MaterialReto.lienzo().modelo(escena).pregunta(pregunta).opciones(opciones)
                .cantidadEsperada(correctas.size()).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaOpcion r) {
        if (r.opciones().isEmpty()) return Retroalimentacion.otraVez("Haz clic en una tarjeta para responder.", null);
        if (r.opciones().equals(correctas)) return Retroalimentacion.logrado(explicacion);
        if (correctas.size() == 1) return Retroalimentacion.otraVez("Esa no es. Observa otra vez el tablero.", null);
        Set<String> malas = new HashSet<>(r.opciones());
        malas.removeAll(correctas);
        if (!malas.isEmpty()) {
            return Retroalimentacion.casi("Marcaste " + malas.size() + (malas.size() > 1 ? " frases que no son verdaderas." : " frase que no es verdadera."),
                    "Lee cada frase y compárala con el tablero.", Set.of());
        }
        int faltan = correctas.size() - r.opciones().size();
        return Retroalimentacion.casi("Te falta" + (faltan > 1 ? "n " : " ") + faltan + " frase" + (faltan > 1 ? "s verdaderas." : " verdadera."), null, Set.of());
    }
}
