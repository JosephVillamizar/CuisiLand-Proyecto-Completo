package com.regletas.reto.respuesta;

import com.regletas.dominio.Composicion;

public record RespuestaComposicion(Composicion composicion, String descripcion) implements Respuesta {
    public RespuestaComposicion {
        if (composicion == null) composicion = Composicion.vacia();
    }

    public static RespuestaComposicion de(Composicion c) { return new RespuestaComposicion(c, null); }
}
