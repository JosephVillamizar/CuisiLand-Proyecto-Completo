package com.regletas.motor;

import com.regletas.modulo.Modulo;
import com.regletas.perfil.ProgresoEstudiante;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.GeneraRetoParaCompanero;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.Respuesta;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Punto de entrada del motor de retos.
 *
 * <p>Recibe los módulos, indexa todos sus retos por id y lleva el progreso y el historial de intentos
 * de cada estudiante. Rechaza al arrancar dos retos con el mismo id, porque el progreso se guarda por id
 * y dos retos con el mismo id se mezclarían.</p>
 */
public class ServicioRetos {

    private final List<Modulo> modulos;
    private final Map<String, Reto<?>> catalogo = new ConcurrentHashMap<>();
    private final Map<String, String> autoresDeRetosCompanero = Collections.synchronizedMap(new LinkedHashMap<>());
    private final Map<String, ProgresoEstudiante> progresos = new ConcurrentHashMap<>();
    private final Map<String, List<Intento>> intentos = new ConcurrentHashMap<>();

    public ServicioRetos(List<Modulo> modulos) {
        this.modulos = List.copyOf(modulos);
        for (Modulo m : modulos) {
            for (Reto<?> r : m.retos()) {
                if (catalogo.putIfAbsent(r.id(), r) != null) {
                    throw new IllegalStateException("Id de reto repetido: " + r.id());
                }
            }
        }
    }

    public List<Modulo> modulos() { return modulos; }

    public Modulo modulo(String id) {
        return modulos.stream().filter(m -> m.id().equals(id)).findFirst()
                .orElseThrow(() -> new NoSuchElementException("Módulo no encontrado: " + id));
    }

    public Optional<Reto<?>> buscar(String retoId) { return Optional.ofNullable(catalogo.get(retoId)); }

    public ProgresoEstudiante progreso(String estudianteId) {
        return progresos.computeIfAbsent(estudianteId, ProgresoEstudiante::new);
    }

    public Map<String, List<Intento>> intentosPorEstudiante() {
        Map<String, List<Intento>> copia = new LinkedHashMap<>();
        intentos.forEach((k, v) -> { synchronized (v) { copia.put(k, List.copyOf(v)); } });
        return copia;
    }

    public List<Reto<?>> retosDisponibles(String estudianteId, String moduloId, CategoriaActividad c, NivelReto n) {
        ProgresoEstudiante p = progreso(estudianteId);
        return modulo(moduloId).retos(c, n).stream().filter(p::puedeIntentar).toList();
    }

    public List<Reto<?>> retosDeCompaneros() {
        synchronized (autoresDeRetosCompanero) {
            return autoresDeRetosCompanero.keySet().stream().map(catalogo::get).toList();
        }
    }

    /**
     * Evalúa la respuesta de un estudiante a un reto.
     *
     * <p>Si el reto sigue bloqueado para ese estudiante, no lo evalúa y devuelve un mensaje de candado.
     * En cualquier otro caso calcula las estrellas (un logro a la primera vez vale más que un logro tras varios
     * intentos), registra el logro en el progreso y guarda el intento en el historial.</p>
     *
     * @param estudianteId id del estudiante que responde
     * @param retoId id del reto respondido
     * @param respuesta respuesta del estudiante, del tipo que espera el reto
     * @return retroalimentación para mostrar al estudiante
     * @throws NoSuchElementException si no existe un reto con ese id
     */
    public Retroalimentacion responder(String estudianteId, String retoId, Respuesta respuesta) {
        Reto<?> reto = buscar(retoId).orElseThrow(() -> new NoSuchElementException("Reto no encontrado: " + retoId));
        ProgresoEstudiante progreso = progreso(estudianteId);
        boolean esDeCompanero = autoresDeRetosCompanero.containsKey(retoId);

        if (!esDeCompanero && !progreso.puedeIntentar(reto)) {
            return Retroalimentacion.otraVez("¡Este reto todavía está con candado! Completa "
                    + ProgresoEstudiante.RETOS_PARA_AVANZAR + " retos del nivel anterior para abrirlo.", null);
        }

        Retroalimentacion r = evaluar(reto, respuesta, progreso.complejidad());
        List<Intento> historial = intentos.computeIfAbsent(estudianteId, k -> Collections.synchronizedList(new ArrayList<>()));
        int numero = (int) historial.stream().filter(i -> i.retoId().equals(retoId)).count() + 1;

        if (r.esExito()) {

            int estrellas = r.fijas() ? r.estrellas()
                    : r.resultado() == Retroalimentacion.Resultado.LOGRADO ? Math.max(1, 4 - numero) : 3;
            r = r.conEstrellas(estrellas);
            progreso.registrarLogro(reto, estrellas);
            if (r.resultado() == Retroalimentacion.Resultado.CREACION_GUARDADA) {
                Optional<Reto<?>> nuevo = generarRetoParaCompanero(reto, respuesta, estudianteId);
                if (nuevo.isPresent()) {
                    catalogo.put(nuevo.get().id(), nuevo.get());
                    autoresDeRetosCompanero.put(nuevo.get().id(), estudianteId);
                    r = r.conRetoGenerado(nuevo.get().id());
                }
            }
        } else {

            int desde = progreso.complejidad().pistaTras();
            if (numero < desde) r = r.conPista(null);
            else if (r.pista() == null && !reto.pistas().isEmpty()) r = r.conPista(reto.pistas().get((numero - desde) % reto.pistas().size()));
        }

        historial.add(new Intento(estudianteId, retoId, numero, r.resultado(), Instant.now()));
        return r;
    }

    private static <R extends Respuesta> Retroalimentacion evaluar(Reto<R> reto, Respuesta respuesta,
                                                                   com.regletas.dominio.Complejidad complejidad) {
        if (!reto.tipoRespuesta().isInstance(respuesta)) {
            throw new IllegalArgumentException("El reto " + reto.id() + " espera una respuesta de tipo "
                    + reto.tipoRespuesta().getSimpleName());
        }
        return reto.evaluar(reto.tipoRespuesta().cast(respuesta), complejidad);
    }

    @SuppressWarnings("unchecked")
    private static <R extends Respuesta> Optional<Reto<?>> generarRetoParaCompanero(Reto<R> reto, Respuesta respuesta, String autor) {
        if (reto instanceof GeneraRetoParaCompanero<?> generador) {
            return Optional.of(((GeneraRetoParaCompanero<R>) generador)
                    .crearRetoParaCompanero(reto.tipoRespuesta().cast(respuesta), autor));
        }
        return Optional.empty();
    }

    public Set<String> idsRetosDeCompaneros() {
        synchronized (autoresDeRetosCompanero) { return Set.copyOf(autoresDeRetosCompanero.keySet()); }
    }
}
