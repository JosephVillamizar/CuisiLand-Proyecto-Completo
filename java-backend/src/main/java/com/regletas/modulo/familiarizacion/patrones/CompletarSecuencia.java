package com.regletas.modulo.familiarizacion.patrones;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Secuencia;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaSecuencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class CompletarSecuencia extends RetoBase<RespuestaSecuencia> {

    private final Secuencia completa;
    private final Set<Integer> huecos;
    private final MaterialReto material;

    public CompletarSecuencia(String id, Secuencia completa, Set<Integer> huecos) {
        super(id, "Completa el tren", "Llena los espacios vacíos para que el patrón no se rompa.",
                NivelReto.CONSTRUCTOR, CategoriaActividad.PATRONES, RespuestaSecuencia.class,
                List.of("Busca un pedazo del tren que esté completo y úsalo como modelo."));
        this.completa = completa;
        this.huecos = new TreeSet<>(huecos);
        List<ColorRegleta> visible = new ArrayList<>(completa.elementos());
        huecos.forEach(i -> visible.set(i, null));
        this.material = MaterialReto.lienzo().secuenciaConHuecos(visible).paleta(completa.colores())
                .cantidadEsperada(huecos.size()).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaSecuencia r) {
        List<Integer> diferencias = completa.diferencias(r.secuencia());
        long malas = diferencias.stream().filter(huecos::contains).count();
        if (diferencias.isEmpty()) {
            return Retroalimentacion.logrado("¡Completaste todo el tren! El patrón quedó perfecto.");
        }
        long bien = huecos.size() - malas;
        int tamanoNucleo = completa.nucleo().map(List::size).orElse(0);
        return Retroalimentacion.casi("¡Bien! Llenaste " + bien + " de " + huecos.size() + " espacios correctamente.",
                "El grupo que se repite tiene " + tamanoNucleo + " regletas.", Set.of());
    }
}
