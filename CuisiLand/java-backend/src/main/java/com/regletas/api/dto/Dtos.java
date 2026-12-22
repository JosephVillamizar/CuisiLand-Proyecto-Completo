package com.regletas.api.dto;

import com.regletas.api.JacksonConfig;
import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Complejidad;
import com.regletas.docente.MomentoPedagogico;
import com.regletas.docente.SesionDeClase;
import com.regletas.modulo.Modulo;
import com.regletas.perfil.ProgresoEstudiante;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;

import java.util.Arrays;
import java.util.List;

public final class Dtos {

    private Dtos() {}

    public record RegletaDTO(ColorRegleta color, int longitud, String hex, String nombre) {
        public static List<RegletaDTO> todas() {
            return Arrays.stream(ColorRegleta.values())
                    .map(c -> new RegletaDTO(c, c.longitud(), c.hex(), c.nombre())).toList();
        }
    }

    public record ModuloDTO(String id, int numero, String nombre, String descripcion, List<CategoriaActividad> actividades) {
        public static ModuloDTO de(Modulo m) {
            return new ModuloDTO(m.id(), m.numero(), m.nombre(), m.descripcion(), m.categorias());
        }
    }

    public record RetoDTO(String id, String titulo, String consigna, NivelReto nivel, CategoriaActividad actividad,
                          String tipoRespuesta, MaterialReto material) {
        public static RetoDTO de(Reto<?> r) {
            return new RetoDTO(r.id(), r.titulo(), r.consigna(), r.nivel(), r.categoria(),
                    JacksonConfig.nombreTipo(r.tipoRespuesta()), r.material());
        }
    }

    public record AvanceActividadDTO(CategoriaActividad actividad, NivelReto nivelMaximo,
                                     int explorador, int constructor, int creador) {}

    public record ProgresoDTO(String estudianteId, Integer edad, com.regletas.dominio.Personaje personaje,
                              Complejidad complejidad, int estrellas,
                              List<AvanceActividadDTO> actividades) {
        public static ProgresoDTO de(ProgresoEstudiante p) {
            List<AvanceActividadDTO> av = Arrays.stream(CategoriaActividad.values())
                    .map(c -> new AvanceActividadDTO(c, p.nivelMaximo(c),
                            p.completados(c, NivelReto.EXPLORADOR),
                            p.completados(c, NivelReto.CONSTRUCTOR),
                            p.completados(c, NivelReto.CREADOR)))
                    .toList();
            return new ProgresoDTO(p.estudianteId(), p.edad(), p.personaje(), p.complejidad(), p.estrellasTotales(), av);
        }
    }

    public record MomentoDTO(int orden, String nombre, String descripcion, MomentoPedagogico.ModoApp modoApp) {
        public static MomentoDTO de(MomentoPedagogico m) {
            return new MomentoDTO(m.orden(), m.nombre(), m.descripcion(), m.modoApp());
        }
    }

    public record NuevaSesionDTO(String docenteId, String moduloId, CategoriaActividad actividad, NivelReto nivel) {}

    public record SesionDTO(String id, String codigoClase, String docente, CategoriaActividad actividad, NivelReto nivel,
                            MomentoDTO momento, List<String> estudiantes, List<String> retosAsignados) {
        public static SesionDTO de(SesionDeClase s) {
            return new SesionDTO(s.id(), s.codigoClase(), s.docente().nombre(), s.actividad(), s.nivel(),
                    MomentoDTO.de(s.momento()), List.copyOf(s.estudiantes()), s.retosAsignados());
        }
    }
}
