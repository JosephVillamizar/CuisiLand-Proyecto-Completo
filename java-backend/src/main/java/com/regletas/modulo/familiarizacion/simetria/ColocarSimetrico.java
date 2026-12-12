package com.regletas.modulo.familiarizacion.simetria;

import com.regletas.dominio.Comparador;
import com.regletas.dominio.Composicion;
import com.regletas.dominio.EjeSimetria;
import com.regletas.dominio.Regleta;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaComposicion;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ColocarSimetrico extends RetoBase<RespuestaComposicion> {

    private final EjeSimetria eje;
    private final Composicion modelo;
    private final Composicion esperado;
    private final MaterialReto material;

    public ColocarSimetrico(String id, String titulo, NivelReto nivel, EjeSimetria eje, Composicion modelo, boolean guiaVisual) {
        super(id, titulo,
                guiaVisual
                        ? "Pon las regletas sobre las sombras del otro lado de la línea, como en un espejo."
                        : "Construye al otro lado de la línea lo mismo, como si fuera un espejo.",
                nivel, CategoriaActividad.SIMETRIA, RespuestaComposicion.class,
                List.of("Cuenta cuántos cuadritos hay desde la regleta hasta la línea.",
                        "En un espejo, lo que está cerca de la línea queda cerca de la línea."));
        this.eje = eje;
        this.modelo = modelo;
        this.esperado = modelo.reflejada(eje);
        MaterialReto.Builder b = MaterialReto.lienzo().eje(eje).modelo(modelo)
                .paleta(modelo.colores()).cantidadEsperada(modelo.cantidad());
        if (guiaVisual) b.guia(esperado);
        this.material = b.build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaComposicion r) {
        Composicion c = r.composicion();
        if (c.estaVacia()) {
            return Retroalimentacion.otraVez("Arrastra una regleta al otro lado de la línea.", null);
        }
        EjeSimetria.Lado ladoModelo = eje.ladoDe(modelo.piezas().get(0));
        Set<String> delMismoLado = c.piezas().stream().filter(p -> eje.ladoDe(p) == ladoModelo)
                .map(Regleta::id).collect(Collectors.toSet());
        if (delMismoLado.size() == c.cantidad()) {
            return Retroalimentacion.casi("¡Recuerda! Tus regletas van al OTRO lado de la línea.", null, delMismoLado);
        }
        Comparador.Resultado cmp = Comparador.comparar(esperado, c, false);
        if (cmp.identico()) {
            return Retroalimentacion.logrado("¡Simetría perfecta! Los dos lados son como un espejo.");
        }

        if (c.mismaFormaQue(modelo) && !c.mismaFormaQue(esperado)) {
            return Retroalimentacion.casi("Copiaste la figura, ¡pero en un espejo todo se ve al revés!",
                    "Lo que está pegado a la línea debe quedar pegado a la línea.", Set.of());
        }
        return Retroalimentacion.casi("Llevas " + cmp.coincidencias() + " de " + cmp.esperadas()
                + " regletas como en el espejo.", null, cmp.idsSobrantes());
    }
}
