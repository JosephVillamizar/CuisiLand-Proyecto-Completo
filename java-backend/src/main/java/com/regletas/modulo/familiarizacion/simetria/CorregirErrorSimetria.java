package com.regletas.modulo.familiarizacion.simetria;

import com.regletas.dominio.Composicion;
import com.regletas.dominio.EjeSimetria;
import com.regletas.dominio.Regleta;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaSeleccion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CorregirErrorSimetria extends RetoBase<RespuestaSeleccion> {

    private final Set<String> conError;
    private final MaterialReto material;

    public CorregirErrorSimetria(String id, NivelReto nivel, EjeSimetria eje, Composicion figura) {
        super(id, "¿Qué rompe el espejo?",
                "Esta figura debería ser simétrica, pero algo está mal. Haz clic en las regletas que rompen el espejo.",
                nivel, CategoriaActividad.SIMETRIA, RespuestaSeleccion.class,
                List.of("Compara cada regleta con su pareja del otro lado."));
        Set<String> sinReflejo = figura.idsSinReflejo(eje);
        this.conError = new LinkedHashSet<>();
        for (Regleta p : figura.piezas()) {
            if (sinReflejo.contains(p.id()) && eje.ladoDe(p) == EjeSimetria.Lado.SEGUNDO) conError.add(p.id());
        }
        if (conError.isEmpty()) throw new IllegalArgumentException("La figura del reto " + id + " no tiene errores");
        this.material = MaterialReto.lienzo().eje(eje).modelo(figura).cantidadEsperada(conError.size()).build();
    }

    public static CorregirErrorSimetria desdeMitad(String id, EjeSimetria eje, Composicion mitad, int... indicesConError) {
        List<Regleta> reflejadas = new ArrayList<>(mitad.reflejada(eje).piezas());
        for (int i : indicesConError) reflejadas.set(i, reflejadas.get(i).desplazada(1, 0));
        return new CorregirErrorSimetria(id, NivelReto.CONSTRUCTOR, eje, mitad.unir(new Composicion(reflejadas)));
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaSeleccion r) {
        Set<String> aciertos = new HashSet<>(r.idsPiezas());
        aciertos.retainAll(conError);
        boolean sobran = r.idsPiezas().size() > aciertos.size();
        if (aciertos.size() == conError.size() && !sobran) {
            return Retroalimentacion.logrado("¡Las encontraste! Ahora arrástralas a su lugar correcto.");
        }
        if (!aciertos.isEmpty()) {
            return Retroalimentacion.casi("¡Encontraste " + aciertos.size() + " de " + conError.size() + "!"
                    + (sobran ? " Alguna de las que marcaste sí estaba bien." : ""), null, aciertos);
        }
        return Retroalimentacion.otraVez("Esa regleta sí tiene su pareja en el espejo. ¡Busca otra!", null);
    }
}
