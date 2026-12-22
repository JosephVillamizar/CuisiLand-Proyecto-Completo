package com.regletas.perfil;

import com.regletas.dominio.Complejidad;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ProgresoEstudiante {

    public static final int RETOS_PARA_AVANZAR = 2;

    private final String estudianteId;
    private final Map<CategoriaActividad, Map<NivelReto, Set<String>>> completados = new EnumMap<>(CategoriaActividad.class);
    private final Map<String, Integer> mejoresEstrellas = new HashMap<>();
    private boolean todoDesbloqueado;
    private Integer edad;

    public ProgresoEstudiante(String estudianteId) { this.estudianteId = estudianteId; }

    public String estudianteId() { return estudianteId; }

    public synchronized Integer edad() { return edad; }

    public synchronized void cambiarEdad(int anios) {
        if (anios < 5 || anios > 10) throw new IllegalArgumentException("La edad debe estar entre 5 y 10 años");
        this.edad = anios;
    }

    public synchronized Complejidad complejidad() { return Complejidad.deEdad(edad); }

    public synchronized void elegirPersonaje(com.regletas.dominio.Personaje p) { this.edad = p.edad(); }

    public synchronized com.regletas.dominio.Personaje personaje() {
        return edad == null ? null : com.regletas.dominio.Personaje.deEdad(edad);
    }

    public synchronized void registrarLogro(Reto<?> reto, int estrellas) {
        completados.computeIfAbsent(reto.categoria(), k -> new EnumMap<>(NivelReto.class))
                .computeIfAbsent(reto.nivel(), k -> new HashSet<>())
                .add(reto.id());
        mejoresEstrellas.merge(reto.id(), estrellas, Math::max);
    }

    public synchronized int completados(CategoriaActividad c, NivelReto n) {
        return completados.getOrDefault(c, Map.of()).getOrDefault(n, Set.of()).size();
    }

    public synchronized NivelReto nivelMaximo(CategoriaActividad c) {
        if (todoDesbloqueado) return NivelReto.CREADOR;
        NivelReto nivel = NivelReto.values()[complejidad().nivelesAbiertos() - 1];
        while (nivel.siguiente().isPresent() && completados(c, nivel) >= RETOS_PARA_AVANZAR) {
            nivel = nivel.siguiente().get();
        }
        return nivel;
    }

    public boolean puedeIntentar(Reto<?> reto) {
        return reto.nivel().ordinal() <= nivelMaximo(reto.categoria()).ordinal();
    }

    public synchronized boolean completo(String retoId) { return mejoresEstrellas.containsKey(retoId); }

    public synchronized int estrellasTotales() {
        return mejoresEstrellas.values().stream().mapToInt(Integer::intValue).sum();
    }

    public synchronized void desbloquearTodo() { todoDesbloqueado = true; }
}
