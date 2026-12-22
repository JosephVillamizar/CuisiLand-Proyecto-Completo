package com.regletas.modulo.medicion;

import com.regletas.dominio.Complejidad;
import com.regletas.dominio.Composicion;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.MaterialReto.ObjetoMedible;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaMedicion;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class EstimarYMedir extends RetoBase<RespuestaMedicion> {

    private final Composicion fijas;
    private final Fila fila;
    private final int real;
    private final MaterialReto material;

    public EstimarYMedir(String id, String titulo, String consigna, NivelReto nivel, ObjetoMedible objeto,
                         Composicion fijas, Fila fila, List<String> pistas) {
        super(id, titulo, consigna, nivel, CategoriaActividad.ESTIMAR_MEDIDAS, RespuestaMedicion.class, pistas);
        this.fijas = fijas == null ? Composicion.vacia() : fijas;
        this.fila = fila;
        this.real = fila.total();
        this.material = MaterialReto.lienzo().objetos(List.of(objeto)).modelo(this.fijas).filasMarcadas(List.of(fila.fila()))
                .pregunta("¿Cuántas unidades mide de verdad?").build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaMedicion r) { return evaluar(r, Complejidad.INTERMEDIA); }

    @Override
    public Retroalimentacion evaluar(RespuestaMedicion r, Complejidad cx) {
        if (r.estimacion() == null) {
            return Retroalimentacion.casi("Primero haz clic en tu estimación y en «Guardar mi estimación».", null, Set.of());
        }
        Optional<Retroalimentacion> f = fila.revisar(r.composicion(), fijas);
        if (f.isPresent()) return f.get();
        Optional<Retroalimentacion> p = Pregunta.numero("", real).revisar(r.numero(), Set.of(), true, null);
        if (p.isPresent()) return p.get();
        int d = Math.abs(r.estimacion() - real);
        String m = d == 0 ? "¡Exacto! Estimaste " + real + " y mide " + real + " unidades."
                : "Estimaste " + r.estimacion() + " y mide " + real + " unidades: "
                + (d <= cx.toleranciaEstimar() ? "te faltó muy poquito." : "te diferenciaste en " + d + " unidades. ¡La próxima vez estimarás mejor!");
        return Retroalimentacion.logrado(m).conEstrellasFijas(cx.estrellasEstimacion(r.estimacion(), real));
    }
}
