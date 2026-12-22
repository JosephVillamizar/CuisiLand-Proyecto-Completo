package com.regletas.docente;

import java.util.Optional;

public enum MomentoPedagogico {

    EXPLORACION_LIBRE(1, "Exploración libre",
            "El estudiante manipula las regletas y descubre sus posibilidades sin tener que resolver inmediatamente un problema específico.",
            ModoApp.LIENZO_LIBRE),
    EXPLORACION_DIRIGIDA(2, "Exploración dirigida",
            "El maestro plantea preguntas o consignas que orientan la observación y ayudan a centrar la atención en una característica de las piezas o en una relación entre ellas.",
            ModoApp.LIENZO_CON_PREGUNTA),
    INTERACCION_CON_LA_APP(3, "Interacción con la aplicación",
            "El estudiante realiza los retos, observa modelos, organiza piezas, completa secuencias o identifica cambios, según la actividad.",
            ModoApp.RETOS),
    TRABAJO_COLABORATIVO(4, "Trabajo colaborativo",
            "Los estudiantes trabajan juntos para construir figuras, resolver desafíos o crear nuevas propuestas. Se promueve la escucha, la cooperación y la toma de decisiones compartidas.",
            ModoApp.LIENZO_COMPARTIDO),
    COMUNICACION_Y_SOCIALIZACION(5, "Comunicación y socialización",
            "Los estudiantes presentan sus resultados, explican cómo resolvieron el reto y comparten sus construcciones, de forma individual, en parejas o en una producción colectiva.",
            ModoApp.GALERIA),
    CIERRE_Y_VALORACION(6, "Cierre y valoración",
            "El maestro orienta una reflexión sobre los aprendizajes, identifica dificultades y propone nuevas oportunidades de exploración.",
            ModoApp.RESUMEN);

    public enum ModoApp { LIENZO_LIBRE, LIENZO_CON_PREGUNTA, RETOS, LIENZO_COMPARTIDO, GALERIA, RESUMEN }

    private final int orden;
    private final String nombre;
    private final String descripcion;
    private final ModoApp modoApp;

    MomentoPedagogico(int orden, String nombre, String descripcion, ModoApp modoApp) {
        this.orden = orden;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.modoApp = modoApp;
    }

    public int orden() { return orden; }
    public String nombre() { return nombre; }
    public String descripcion() { return descripcion; }
    public ModoApp modoApp() { return modoApp; }

    public Optional<MomentoPedagogico> siguiente() {
        return ordinal() + 1 < values().length ? Optional.of(values()[ordinal() + 1]) : Optional.empty();
    }

    public Optional<MomentoPedagogico> anterior() {
        return ordinal() > 0 ? Optional.of(values()[ordinal() - 1]) : Optional.empty();
    }
}
