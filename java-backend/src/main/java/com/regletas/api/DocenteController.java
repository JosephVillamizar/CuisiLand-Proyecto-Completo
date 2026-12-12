package com.regletas.api;

import com.regletas.api.dto.Dtos.MomentoDTO;
import com.regletas.api.dto.Dtos.NuevaSesionDTO;
import com.regletas.api.dto.Dtos.RetoDTO;
import com.regletas.api.dto.Dtos.SesionDTO;
import com.regletas.docente.GestorSesiones;
import com.regletas.docente.GuiaDocente;
import com.regletas.docente.MomentoPedagogico;
import com.regletas.docente.SesionDeClase;
import com.regletas.motor.ServicioRetos;
import com.regletas.perfil.Docente;
import com.regletas.perfil.GestorPerfiles;
import com.regletas.perfil.GestorPerfiles.Accion;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.NivelReto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/docente")
public class DocenteController {

    private final ServicioRetos servicio;
    private final GuiaDocente guia;
    private final GestorSesiones sesiones;
    private final GestorPerfiles perfiles;

    public DocenteController(ServicioRetos servicio, GuiaDocente guia, GestorSesiones sesiones, GestorPerfiles perfiles) {
        this.servicio = servicio;
        this.guia = guia;
        this.sesiones = sesiones;
        this.perfiles = perfiles;
    }

    @GetMapping("/momentos")
    public List<MomentoDTO> momentos() {
        return Arrays.stream(MomentoPedagogico.values()).map(MomentoDTO::de).toList();
    }

    @GetMapping("/plan")
    public GuiaDocente.PlanDeClase plan(@RequestParam String moduloId, @RequestParam CategoriaActividad actividad,
                                        @RequestParam NivelReto nivel) {
        return guia.planPara(servicio.modulo(moduloId), actividad, nivel);
    }

    @GetMapping("/ejemplos")
    public List<RetoDTO> ejemplos(@RequestParam String moduloId, @RequestParam CategoriaActividad actividad,
                                  @RequestParam NivelReto nivel) {
        return guia.ejemplos(servicio.modulo(moduloId), actividad, nivel).stream().map(RetoDTO::de).toList();
    }

    @PostMapping("/sesiones")
    public SesionDTO iniciar(@RequestBody NuevaSesionDTO pedido) {
        Docente d = (Docente) perfiles.exigir(pedido.docenteId(), Accion.GESTIONAR_SESION);
        SesionDeClase s = sesiones.iniciar(d, pedido.moduloId(), pedido.actividad(), pedido.nivel());
        s.asignarRetos(servicio.modulo(pedido.moduloId()).retos(pedido.actividad(), pedido.nivel())
                .stream().map(r -> r.id()).toList());
        return SesionDTO.de(s);
    }

    @GetMapping("/sesiones/{id}")
    public SesionDTO sesion(@PathVariable String id) { return SesionDTO.de(sesiones.obtener(id)); }

    @PostMapping("/sesiones/{id}/avanzar")
    public SesionDTO avanzar(@PathVariable String id) {
        SesionDeClase s = sesiones.obtener(id);
        s.avanzar();
        return SesionDTO.de(s);
    }

    @PostMapping("/sesiones/{id}/retroceder")
    public SesionDTO retroceder(@PathVariable String id) {
        SesionDeClase s = sesiones.obtener(id);
        s.retroceder();
        return SesionDTO.de(s);
    }

    @PostMapping("/sesiones/unirse")
    public SesionDTO unirse(@RequestParam String codigo, @RequestParam String estudianteId) {
        SesionDeClase s = sesiones.porCodigo(codigo)
                .orElseThrow(() -> new java.util.NoSuchElementException("No hay una clase con el código " + codigo));
        s.unirEstudiante(estudianteId);
        return SesionDTO.de(s);
    }

    @GetMapping("/sesiones/{id}/cierre")
    public SesionDeClase.ResumenCierre cierre(@PathVariable String id) {
        return sesiones.obtener(id).resumenCierre(servicio.intentosPorEstudiante());
    }

    @PostMapping("/estudiantes/{estudianteId}/desbloquear")
    public Map<String, String> desbloquear(@PathVariable String estudianteId, @RequestParam String docenteId) {
        perfiles.exigir(docenteId, Accion.DESBLOQUEAR_NIVELES);
        servicio.progreso(estudianteId).desbloquearTodo();
        return Map.of("estado", "Niveles desbloqueados para " + estudianteId);
    }

    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Map<String, String> prohibido(SecurityException e) { return Map.of("error", e.getMessage()); }

    @ExceptionHandler(java.util.NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> noEncontrado(java.util.NoSuchElementException e) { return Map.of("error", e.getMessage()); }
}
