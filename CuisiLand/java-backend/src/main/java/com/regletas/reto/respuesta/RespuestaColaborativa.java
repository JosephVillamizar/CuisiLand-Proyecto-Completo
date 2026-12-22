package com.regletas.reto.respuesta;

import com.regletas.dominio.Composicion;

import java.util.Map;

public record RespuestaColaborativa(Map<String, Composicion> aportes, String nombreEscena) implements Respuesta {
    public RespuestaColaborativa {
        aportes = Map.copyOf(aportes == null ? Map.of() : aportes);
    }
}
