package com.regletas.reto.respuesta;

import java.util.Set;

public record RespuestaSeleccion(Set<String> idsPiezas) implements Respuesta {
    public RespuestaSeleccion {
        idsPiezas = Set.copyOf(idsPiezas == null ? Set.of() : idsPiezas);
    }
}
