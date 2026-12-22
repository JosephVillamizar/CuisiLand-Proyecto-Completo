package com.regletas.reto;

import com.regletas.reto.respuesta.Respuesta;

import java.util.List;
import java.util.Objects;

/**
 * Implementación base de {@link Reto}.
 *
 * <p>Guarda los datos comunes (id, título, consigna, nivel, categoría, tipo de respuesta y pistas)
 * y los valida al crear el reto con {@code Objects.requireNonNull}. Cada reto concreto hereda de esta
 * clase y solo implementa {@code evaluar(R)}.</p>
 */
public abstract class RetoBase<R extends Respuesta> implements Reto<R> {

    private final String id;
    private final String titulo;
    private final String consigna;
    private final NivelReto nivel;
    private final CategoriaActividad categoria;
    private final Class<R> tipoRespuesta;
    private final List<String> pistas;

    protected RetoBase(String id, String titulo, String consigna, NivelReto nivel,
                       CategoriaActividad categoria, Class<R> tipoRespuesta, List<String> pistas) {
        this.id = Objects.requireNonNull(id);
        this.titulo = Objects.requireNonNull(titulo);
        this.consigna = Objects.requireNonNull(consigna);
        this.nivel = Objects.requireNonNull(nivel);
        this.categoria = Objects.requireNonNull(categoria);
        this.tipoRespuesta = Objects.requireNonNull(tipoRespuesta);
        this.pistas = List.copyOf(pistas);
    }

    @Override public String id() { return id; }
    @Override public String titulo() { return titulo; }
    @Override public String consigna() { return consigna; }
    @Override public NivelReto nivel() { return nivel; }
    @Override public CategoriaActividad categoria() { return categoria; }
    @Override public Class<R> tipoRespuesta() { return tipoRespuesta; }
    @Override public List<String> pistas() { return pistas; }

    protected static boolean sinTexto(String s) { return s == null || s.isBlank(); }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + id + " | " + categoria + " | " + nivel + " | " + titulo + "]";
    }
}
