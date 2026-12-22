package com.regletas.reto;

import com.regletas.dominio.Complejidad;
import com.regletas.reto.respuesta.Respuesta;

import java.util.List;

/**
 * Contrato común de todos los retos del juego.
 *
 * <p>Es genérico en el tipo de respuesta {@code R}: un reto de simetría recibe una
 * {@code RespuestaComposicion} y un reto de secuencias recibe una {@code RespuestaSecuencia}.
 * El compilador impide mezclarlos, así que no hace falta comprobar tipos al evaluar.</p>
 *
 * <p>Existe como interfaz separada de {@link RetoBase} porque {@code ServicioRetos} guarda todos los
 * retos en un mismo catálogo como {@code Reto<?>} y solo necesita id, nivel, categoría y evaluar().
 * La interfaz deja esa dependencia mínima; la clase base evita repetir campos y validaciones en cada reto.</p>
 */
public interface Reto<R extends Respuesta> {

    String id();

    String titulo();

    String consigna();

    NivelReto nivel();

    CategoriaActividad categoria();

    MaterialReto material();

    Class<R> tipoRespuesta();

    Retroalimentacion evaluar(R respuesta);

    default Retroalimentacion evaluar(R respuesta, Complejidad complejidad) { return evaluar(respuesta); }

    default List<String> pistas() { return List.of(); }
}
