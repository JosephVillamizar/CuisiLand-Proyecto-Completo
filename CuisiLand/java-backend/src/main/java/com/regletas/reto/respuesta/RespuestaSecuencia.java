package com.regletas.reto.respuesta;

import com.regletas.dominio.Secuencia;

public record RespuestaSecuencia(Secuencia secuencia, String regla) implements Respuesta {
    public RespuestaSecuencia {
        if (secuencia == null) secuencia = new Secuencia(null);
    }

    public static RespuestaSecuencia de(Secuencia s) { return new RespuestaSecuencia(s, null); }
}
