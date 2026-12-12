package com.regletas.reto.respuesta;

import com.regletas.dominio.linea.Tramo;

import java.util.List;

public record RespuestaLineas(List<Tramo> tramos, Integer numero, String opcion) implements Respuesta {
    public RespuestaLineas {
        tramos = List.copyOf(tramos == null ? List.of() : tramos);
    }
}
