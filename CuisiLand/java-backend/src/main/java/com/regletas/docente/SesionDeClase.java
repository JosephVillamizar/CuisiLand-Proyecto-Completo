package com.regletas.docente;

import com.regletas.motor.Intento;
import com.regletas.perfil.Docente;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Retroalimentacion;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class SesionDeClase {

    private final String id = UUID.randomUUID().toString();
    private final String codigoClase = UUID.randomUUID().toString().substring(0, 5).toUpperCase();
    private final Docente docente;
    private final String moduloId;
    private final CategoriaActividad actividad;
    private final NivelReto nivel;
    private final Set<String> estudiantes = new LinkedHashSet<>();
    private final List<String> retosAsignados = new ArrayList<>();
    private MomentoPedagogico momento = MomentoPedagogico.EXPLORACION_LIBRE;

    public SesionDeClase(Docente docente, String moduloId, CategoriaActividad actividad, NivelReto nivel) {
        this.docente = docente;
        this.moduloId = moduloId;
        this.actividad = actividad;
        this.nivel = nivel;
    }

    public String id() { return id; }

    public String codigoClase() { return codigoClase; }
    public Docente docente() { return docente; }
    public String moduloId() { return moduloId; }
    public CategoriaActividad actividad() { return actividad; }
    public NivelReto nivel() { return nivel; }
    public synchronized MomentoPedagogico momento() { return momento; }
    public synchronized Set<String> estudiantes() { return Set.copyOf(estudiantes); }
    public synchronized List<String> retosAsignados() { return List.copyOf(retosAsignados); }

    public synchronized MomentoPedagogico avanzar() {
        momento = momento.siguiente().orElse(momento);
        return momento;
    }

    public synchronized MomentoPedagogico retroceder() {
        momento = momento.anterior().orElse(momento);
        return momento;
    }

    public synchronized void unirEstudiante(String estudianteId) { estudiantes.add(estudianteId); }

    public synchronized void asignarRetos(Collection<String> retoIds) {
        retosAsignados.clear();
        retosAsignados.addAll(retoIds);
    }

    public record ResumenCierre(int estudiantes, int logros, List<String> retosConDificultad,
                                Map<String, Long> intentosPorReto) {}

    public synchronized ResumenCierre resumenCierre(Map<String, List<Intento>> intentosPorEstudiante) {
        List<Intento> deLaClase = estudiantes.stream()
                .flatMap(e -> intentosPorEstudiante.getOrDefault(e, List.of()).stream())
                .filter(i -> retosAsignados.isEmpty() || retosAsignados.contains(i.retoId()))
                .toList();
        Map<String, Long> intentosPorReto = deLaClase.stream()
                .collect(Collectors.groupingBy(Intento::retoId, Collectors.counting()));
        int logros = (int) deLaClase.stream().filter(i -> i.resultado() == Retroalimentacion.Resultado.LOGRADO
                || i.resultado() == Retroalimentacion.Resultado.CREACION_GUARDADA).count();

        List<String> dificiles = new ArrayList<>();
        intentosPorReto.forEach((retoId, total) -> {
            Set<String> quienes = deLaClase.stream().filter(i -> i.retoId().equals(retoId))
                    .map(Intento::estudianteId).collect(Collectors.toSet());
            long lograron = deLaClase.stream().filter(i -> i.retoId().equals(retoId) && i.fueExito())
                    .map(Intento::estudianteId).distinct().count();
            double promedio = (double) total / quienes.size();
            if (promedio >= 3 || lograron * 2 < quienes.size()) dificiles.add(retoId);
        });
        return new ResumenCierre(estudiantes.size(), logros, dificiles, intentosPorReto);
    }
}
