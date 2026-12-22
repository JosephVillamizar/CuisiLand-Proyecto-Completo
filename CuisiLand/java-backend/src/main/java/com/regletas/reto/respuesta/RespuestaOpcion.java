package com.regletas.reto.respuesta;

import java.util.Set;

public record RespuestaOpcion(Set<String> opciones, String explicacion) implements Respuesta {
    public RespuestaOpcion {
        opciones = Set.copyOf(opciones == null ? Set.of() : opciones);
    }

    public static RespuestaOpcion una(String opcion) { return new RespuestaOpcion(Set.of(opcion), null); }
}
