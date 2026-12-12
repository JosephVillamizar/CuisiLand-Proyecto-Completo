package com.regletas.docente;

import com.regletas.modulo.Modulo;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class GuiaDocente {

    public static final List<String> PREGUNTAS_GENERALES = List.of(
            "¿Qué observas en esta construcción?",
            "¿De qué otra manera podrías organizar las piezas?",
            "¿Qué crees que sucederá si cambias esta regleta?");

    private static final Map<CategoriaActividad, List<String>> PREGUNTAS_POR_ACTIVIDAD = new EnumMap<>(Map.of(
            CategoriaActividad.CONSTRUCCIONES_CREATIVAS, List.of(
                    "¿Qué representa tu construcción?",
                    "¿Qué regletas podrías cambiar sin que deje de ser lo mismo?"),
            CategoriaActividad.PATRONES, List.of(
                    "¿Cómo sabes qué pieza debe continuar el patrón?",
                    "¿Qué grupo de regletas se repite?"),
            CategoriaActividad.MEMORIA_VISUAL, List.of(
                    "¿Qué cambió entre la primera y la segunda imagen?",
                    "¿Qué hiciste para recordar dónde estaba cada regleta?"),
            CategoriaActividad.SIMETRIA, List.of(
                    "¿Cómo sabes que los dos lados son iguales?",
                    "¿Qué pasa con una regleta que está cerca de la línea cuando la reflejas?"),
            CategoriaActividad.DOBLE_Y_MITAD, List.of(
                    "¿Cuántas veces cabe la pequeña en la grande?",
                    "Si la rosada es el doble de la roja, ¿qué es la roja de la rosada?",
                    "¿Por qué la negra no tiene mitad exacta?")));

    private static final Map<CategoriaActividad, String> FOCO_EXPLORACION_DIRIGIDA = new EnumMap<>(Map.of(
            CategoriaActividad.CONSTRUCCIONES_CREATIVAS, "Pida construir algo que se pueda nombrar y luego representarlo con otras piezas.",
            CategoriaActividad.PATRONES, "Pida armar 'trenes' alternando dos colores y preguntar qué viene después.",
            CategoriaActividad.MEMORIA_VISUAL, "Muestre una disposición, cúbrala y pregunte qué recuerdan antes de usar la app.",
            CategoriaActividad.SIMETRIA, "Coloque una línea en la mesa y pida 'hacer de espejo' de la construcción de un compañero.",
            CategoriaActividad.DOBLE_Y_MITAD, "Pida buscar dos regletas iguales que juntas midan lo mismo que otra y nombrar la relación: doble y mitad."));

    public record PasoPlan(MomentoPedagogico momento, String orientacion, List<String> preguntasGuia,
                           List<String> retosSugeridos) {}

    public record PlanDeClase(String modulo, CategoriaActividad actividad, NivelReto nivel, List<PasoPlan> pasos) {}

    public List<String> preguntasPara(CategoriaActividad actividad) {
        List<String> out = new ArrayList<>(PREGUNTAS_GENERALES);
        out.addAll(PREGUNTAS_POR_ACTIVIDAD.getOrDefault(actividad, List.of()));
        return out;
    }

    public List<Reto<?>> ejemplos(Modulo modulo, CategoriaActividad actividad, NivelReto nivel) {
        return modulo.retos(actividad, nivel).stream().limit(2).toList();
    }

    public PlanDeClase planPara(Modulo modulo, CategoriaActividad actividad, NivelReto nivel) {
        List<String> preguntas = preguntasPara(actividad);
        List<String> retos = modulo.retos(actividad, nivel).stream().map(Reto::id).toList();
        List<String> ejemplos = ejemplos(modulo, actividad, nivel).stream().map(Reto::id).toList();
        List<PasoPlan> pasos = new ArrayList<>();
        for (MomentoPedagogico m : MomentoPedagogico.values()) {
            String orientacion = switch (m) {
                case EXPLORACION_LIBRE -> m.descripcion() + " Las pantallas muestran el lienzo libre (5-8 min).";
                case EXPLORACION_DIRIGIDA -> m.descripcion() + " " + FOCO_EXPLORACION_DIRIGIDA.get(actividad);
                case INTERACCION_CON_LA_APP -> m.descripcion() + " Se asignan los retos del nivel " + nivel.nombre() + ".";
                case TRABAJO_COLABORATIVO -> m.descripcion() + " Organice parejas o tríos en un lienzo compartido.";
                case COMUNICACION_Y_SOCIALIZACION -> m.descripcion() + " Proyecte la galería de creaciones de la clase.";
                case CIERRE_Y_VALORACION -> m.descripcion() + " Revise el resumen de dificultades generado por la app.";
            };
            List<String> sugeridos = switch (m) {
                case EXPLORACION_DIRIGIDA -> ejemplos;
                case INTERACCION_CON_LA_APP -> retos;
                default -> List.of();
            };
            List<String> preguntasMomento = switch (m) {
                case EXPLORACION_LIBRE -> List.of(preguntas.get(0));
                case CIERRE_Y_VALORACION -> List.of("¿Qué aprendiste hoy con las regletas?", "¿Qué fue lo más difícil?",
                        "¿Qué te gustaría construir la próxima vez?");
                default -> preguntas;
            };
            pasos.add(new PasoPlan(m, orientacion, preguntasMomento, sugeridos));
        }
        return new PlanDeClase(modulo.nombre(), actividad, nivel, pasos);
    }
}
