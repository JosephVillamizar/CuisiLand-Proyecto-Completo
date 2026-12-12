package com.regletas.motor;

import com.regletas.reto.Retroalimentacion;

import java.time.Instant;

public record Intento(String estudianteId, String retoId, int numero, Retroalimentacion.Resultado resultado, Instant cuando) {
    public boolean fueExito() {
        return resultado == Retroalimentacion.Resultado.LOGRADO || resultado == Retroalimentacion.Resultado.CREACION_GUARDADA;
    }
}
