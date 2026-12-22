package com.regletas.reto.respuesta;

import com.regletas.dominio.Composicion;

import java.util.List;

public record RespuestaVariasComposiciones(List<Composicion> composiciones) implements Respuesta {
    public RespuestaVariasComposiciones {
        composiciones = List.copyOf(composiciones == null ? List.of() : composiciones);
    }
}
