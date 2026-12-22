package com.regletas.docente;

import com.regletas.perfil.Docente;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.NivelReto;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class GestorSesiones {

    private final Map<String, SesionDeClase> sesiones = new ConcurrentHashMap<>();

    public SesionDeClase iniciar(Docente docente, String moduloId, CategoriaActividad actividad, NivelReto nivel) {
        SesionDeClase s = new SesionDeClase(docente, moduloId, actividad, nivel);
        sesiones.put(s.id(), s);
        return s;
    }

    public SesionDeClase obtener(String id) {
        SesionDeClase s = sesiones.get(id);
        if (s == null) throw new NoSuchElementException("Sesión no encontrada: " + id);
        return s;
    }

    public Optional<SesionDeClase> porCodigo(String codigo) {
        return sesiones.values().stream().filter(s -> s.codigoClase().equalsIgnoreCase(codigo)).findFirst();
    }
}
