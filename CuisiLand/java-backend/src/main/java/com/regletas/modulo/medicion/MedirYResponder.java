package com.regletas.modulo.medicion;

import com.regletas.dominio.Composicion;
import com.regletas.dominio.Regleta;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.MaterialReto.ObjetoMedible;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaMedicion;

import java.util.List;
import java.util.Optional;

public class MedirYResponder extends RetoBase<RespuestaMedicion> {

    private final Composicion fijas;
    private final List<Fila> filas;
    private final Pregunta pregunta;
    private final boolean creacion;
    private final String mensaje;
    private final MaterialReto material;

    public MedirYResponder(String id, String titulo, String consigna, NivelReto nivel, CategoriaActividad categoria,
                           List<ObjetoMedible> objetos, Composicion fijas, List<Fila> filas, Pregunta pregunta,
                           boolean creacion, String mensaje, List<String> pistas) {
        super(id, titulo, consigna, nivel, categoria, RespuestaMedicion.class, pistas);
        this.fijas = fijas == null ? Composicion.vacia() : fijas;
        this.filas = List.copyOf(filas);
        this.pregunta = pregunta;
        this.creacion = creacion;
        this.mensaje = mensaje;
        MaterialReto.Builder b = MaterialReto.lienzo().objetos(objetos).modelo(this.fijas)
                .filasMarcadas(filas.stream().map(Fila::fila).toList());
        if (pregunta != null) b.pregunta(pregunta.texto()).opciones(pregunta.opciones());
        this.material = b.build();
    }

    @Override public MaterialReto material() { return material; }

    public List<Fila> filas() { return filas; }

    @Override
    public Retroalimentacion evaluar(RespuestaMedicion r) {
        Optional<Retroalimentacion> f = Fila.revisarTodas(filas, r.composicion(), fijas);
        if (f.isPresent()) return f.get();
        if (pregunta != null) {
            Optional<Retroalimentacion> p = pregunta.revisar(r.numero(), r.opciones(), !r.composicion().estaVacia(), null);
            if (p.isPresent()) return p.get();
        }
        String m = mensaje;
        if (!filas.isEmpty()) {
            List<Regleta> kr = filas.get(0).regletasEn(r.composicion());
            if (!kr.isEmpty()) m = m.replace("{c}", kr.get(0).color().contar(kr.size())).replace("{v}", String.valueOf(kr.get(0).longitud()));
        }
        return creacion ? Retroalimentacion.creacion(m) : Retroalimentacion.logrado(m);
    }
}
