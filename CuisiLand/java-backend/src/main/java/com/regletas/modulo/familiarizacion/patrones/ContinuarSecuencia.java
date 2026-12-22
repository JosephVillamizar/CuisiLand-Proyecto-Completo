package com.regletas.modulo.familiarizacion.patrones;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Secuencia;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaSecuencia;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ContinuarSecuencia extends RetoBase<RespuestaSecuencia> {

    private final Secuencia base;
    private final int cuantasAgregar;
    private final List<ColorRegleta> nucleo;
    private final MaterialReto material;

    public ContinuarSecuencia(String id, String titulo, NivelReto nivel, Secuencia base, int cuantasAgregar) {
        super(id, titulo,
                "¿Qué sigue? Agrega las próximas " + cuantasAgregar + " regletas al tren.",
                nivel, CategoriaActividad.PATRONES, RespuestaSecuencia.class,
                List.of("Di los colores en voz alta, como una canción.",
                        "Busca el grupito de colores que se repite."));
        this.base = base;
        this.cuantasAgregar = cuantasAgregar;
        this.nucleo = base.nucleo().orElseThrow(() ->
                new IllegalArgumentException("La secuencia base del reto " + id + " no tiene patrón"));
        this.material = MaterialReto.lienzo().secuencia(base).paleta(base.colores())
                .cantidadEsperada(cuantasAgregar).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaSecuencia r) {
        List<ColorRegleta> dadas = r.secuencia().elementos();
        if (dadas.isEmpty()) {
            return Retroalimentacion.otraVez("Arrastra la regleta que crees que va después.", null);
        }
        List<ColorRegleta> esperadas = base.continuacion(Math.max(cuantasAgregar, dadas.size()));
        Set<String> malas = new LinkedHashSet<>();
        for (int i = 0; i < dadas.size(); i++) {
            if (dadas.get(i) != esperadas.get(i)) malas.add("pos-" + (base.tamano() + i));
        }
        if (malas.isEmpty() && dadas.size() >= cuantasAgregar) {
            return Retroalimentacion.logrado("¡Sí! El patrón continúa perfecto.");
        }
        if (malas.isEmpty()) {
            return Retroalimentacion.casi("¡Muy bien! Te faltan " + (cuantasAgregar - dadas.size()) + " más.", null, Set.of());
        }
        return Retroalimentacion.casi("Revisa la regleta que parpadea. ¿Qué color va ahí?",
                "El grupo que se repite es: " + Secuencia.describir(nucleo), malas);
    }
}
