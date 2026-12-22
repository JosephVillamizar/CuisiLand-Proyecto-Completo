package com.regletas.modulo.familiarizacion.patrones;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Secuencia;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaSecuencia;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class CorregirErrorSecuencia extends RetoBase<RespuestaSecuencia> {

    private final Secuencia correcta;
    private final int erroresOriginales;
    private final MaterialReto material;

    public CorregirErrorSecuencia(String id, String titulo, NivelReto nivel, Secuencia correcta, Secuencia conErrores) {
        super(id, titulo, "¡Detective de patrones! Algo no encaja en este tren. Encuéntralo y cámbialo.",
                nivel, CategoriaActividad.PATRONES, RespuestaSecuencia.class,
                List.of("Lee los colores en voz alta. ¿Dónde suena raro?",
                        "Compara cada grupo con el primer grupo del tren."));
        this.correcta = correcta;
        this.erroresOriginales = correcta.diferencias(conErrores).size();
        if (erroresOriginales == 0) throw new IllegalArgumentException("La secuencia del reto " + id + " no tiene errores");
        this.material = MaterialReto.lienzo().secuencia(conErrores).paleta(correcta.colores())
                .cantidadEsperada(erroresOriginales).build();
    }

    public static CorregirErrorSecuencia conErroresEn(String id, Secuencia correcta, Map<Integer, ColorRegleta> errores) {
        return new CorregirErrorSecuencia(id, "Encuentra el error", NivelReto.CONSTRUCTOR, correcta, correcta.conCambios(errores));
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaSecuencia r) {
        int pendientes = correcta.diferencias(r.secuencia()).size();
        if (pendientes == 0) {
            return Retroalimentacion.logrado("¡Encontraste y corregiste el error! Eres un gran detective de patrones.");
        }
        int corregidos = erroresOriginales - pendientes;
        if (corregidos > 0) {
            return Retroalimentacion.casi("¡Corregiste " + corregidos + "! Todavía hay algo que no encaja.", null, Set.of());
        }
        return Retroalimentacion.otraVez("Busca la regleta que rompe el patrón.", null);
    }
}
