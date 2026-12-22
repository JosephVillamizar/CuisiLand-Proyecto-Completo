package com.regletas.api;

import com.regletas.api.dto.Dtos.ModuloDTO;
import com.regletas.api.dto.Dtos.ProgresoDTO;
import com.regletas.api.dto.Dtos.RegletaDTO;
import com.regletas.api.dto.Dtos.RetoDTO;
import com.regletas.dominio.Complejidad;
import com.regletas.motor.ServicioRetos;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.Respuesta;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
public class RetoController {

    private final ServicioRetos servicio;

    public RetoController(ServicioRetos servicio) { this.servicio = servicio; }

    @GetMapping("/regletas")
    public List<RegletaDTO> regletas() { return RegletaDTO.todas(); }

    @GetMapping("/modulos")
    public List<ModuloDTO> modulos() { return servicio.modulos().stream().map(ModuloDTO::de).toList(); }

    @GetMapping("/modulos/{moduloId}/retos")
    public List<RetoDTO> retos(@PathVariable String moduloId,
                               @RequestParam CategoriaActividad actividad,
                               @RequestParam NivelReto nivel,
                               @RequestParam String estudianteId) {
        return servicio.retosDisponibles(estudianteId, moduloId, actividad, nivel).stream().map(RetoDTO::de).toList();
    }

    @GetMapping("/retos/{retoId}")
    public RetoDTO reto(@PathVariable String retoId) {
        return servicio.buscar(retoId).map(RetoDTO::de)
                .orElseThrow(() -> new NoSuchElementException("Reto no encontrado: " + retoId));
    }

    @PostMapping("/retos/{retoId}/respuestas")
    public Retroalimentacion responder(@PathVariable String retoId,
                                       @RequestParam String estudianteId,
                                       @RequestBody Respuesta respuesta) {
        return servicio.responder(estudianteId, retoId, respuesta);
    }

    @GetMapping("/retos-de-companeros")
    public List<RetoDTO> retosDeCompaneros() {
        return servicio.retosDeCompaneros().stream().map(RetoDTO::de).toList();
    }

    @GetMapping("/estudiantes/{estudianteId}/progreso")
    public ProgresoDTO progreso(@PathVariable String estudianteId) {
        return ProgresoDTO.de(servicio.progreso(estudianteId));
    }

    @PutMapping("/estudiantes/{estudianteId}/edad")
    public ProgresoDTO cambiarEdad(@PathVariable String estudianteId, @RequestParam int anios) {
        servicio.progreso(estudianteId).cambiarEdad(anios);
        return ProgresoDTO.de(servicio.progreso(estudianteId));
    }

    @PutMapping("/estudiantes/{estudianteId}/personaje")
    public ProgresoDTO elegirPersonaje(@PathVariable String estudianteId, @RequestParam String nombre) {
        servicio.progreso(estudianteId).elegirPersonaje(com.regletas.dominio.Personaje.valueOf(nombre.toUpperCase()));
        return ProgresoDTO.de(servicio.progreso(estudianteId));
    }

    @GetMapping("/complejidades")
    public List<Complejidad> complejidades() { return List.of(Complejidad.values()); }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> noEncontrado(NoSuchElementException e) { return Map.of("error", e.getMessage()); }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> peticionInvalida(IllegalArgumentException e) { return Map.of("error", e.getMessage()); }
}
