package com.regletas.reto;

import java.util.Set;

public record Retroalimentacion(Resultado resultado, int estrellas, boolean fijas, String mensaje,
                                Set<String> resaltar, String pista, String retoGeneradoId) {

    public enum Resultado { LOGRADO, CREACION_GUARDADA, CASI, OTRA_VEZ }

    public Retroalimentacion {
        resaltar = resaltar == null ? Set.of() : Set.copyOf(resaltar);
    }

    public static Retroalimentacion logrado(String mensaje) {
        return new Retroalimentacion(Resultado.LOGRADO, 3, false, mensaje, Set.of(), null, null);
    }

    public static Retroalimentacion creacion(String mensaje) {
        return new Retroalimentacion(Resultado.CREACION_GUARDADA, 3, false, mensaje, Set.of(), null, null);
    }

    public static Retroalimentacion casi(String mensaje, String pista, Set<String> resaltar) {
        return new Retroalimentacion(Resultado.CASI, 0, false, mensaje, resaltar, pista, null);
    }

    public static Retroalimentacion otraVez(String mensaje, String pista) {
        return new Retroalimentacion(Resultado.OTRA_VEZ, 0, false, mensaje, Set.of(), pista, null);
    }

    public boolean esExito() {
        return resultado == Resultado.LOGRADO || resultado == Resultado.CREACION_GUARDADA;
    }

    public Retroalimentacion conEstrellas(int n) {
        return new Retroalimentacion(resultado, n, fijas, mensaje, resaltar, pista, retoGeneradoId);
    }

    public Retroalimentacion conEstrellasFijas(int n) {
        return new Retroalimentacion(resultado, n, true, mensaje, resaltar, pista, retoGeneradoId);
    }

    public Retroalimentacion conPista(String p) {
        return new Retroalimentacion(resultado, estrellas, fijas, mensaje, resaltar, p, retoGeneradoId);
    }

    public Retroalimentacion conRetoGenerado(String id) {
        return new Retroalimentacion(resultado, estrellas, fijas, mensaje, resaltar, pista, id);
    }
}
