package com.regletas.reto.respuesta;

import com.regletas.dominio.Composicion;

import java.util.Set;

public record RespuestaMedicion(Composicion composicion, Integer numero, Set<String> opciones, Integer estimacion)
        implements Respuesta {
    public RespuestaMedicion {
        if (composicion == null) composicion = Composicion.vacia();
        opciones = Set.copyOf(opciones == null ? Set.of() : opciones);
    }

    public static RespuestaMedicion de(Composicion c, Integer numero) { return new RespuestaMedicion(c, numero, Set.of(), null); }

    public static RespuestaMedicion opcion(String o) { return new RespuestaMedicion(null, null, Set.of(o), null); }
}
