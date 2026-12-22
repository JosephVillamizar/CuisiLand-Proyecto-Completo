package com.regletas.modulo.familiarizacion;

import com.regletas.dominio.Caja;
import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Composicion;
import com.regletas.dominio.EjeSimetria;
import com.regletas.dominio.Relacion;
import com.regletas.dominio.Secuencia;
import com.regletas.modulo.comun.PreguntaConOpciones;
import com.regletas.modulo.familiarizacion.relaciones.UbicarEnElEspacio;
import com.regletas.modulo.familiarizacion.relaciones.UbicarEnElEspacio.Referencia;
import com.regletas.modulo.familiarizacion.relaciones.UbicarEnElEspacio.Tarea;
import com.regletas.modulo.Modulo;
import com.regletas.modulo.familiarizacion.comun.ReflexionGuiada;
import com.regletas.modulo.familiarizacion.construcciones.ComposicionConCondiciones;
import com.regletas.modulo.familiarizacion.construcciones.ConstruccionLibre;
import com.regletas.modulo.familiarizacion.construcciones.EscenaColaborativa;
import com.regletas.modulo.familiarizacion.construcciones.ReproducirModelo;
import com.regletas.modulo.familiarizacion.construcciones.VariasFormasMismaIdea;
import com.regletas.modulo.familiarizacion.memoria.DetectarCambios;
import com.regletas.modulo.familiarizacion.memoria.DetectarPiezaDesaparecida;
import com.regletas.modulo.familiarizacion.memoria.DisenarRetoDeMemoria;
import com.regletas.modulo.familiarizacion.memoria.ReconstruirConfiguracion;
import com.regletas.modulo.familiarizacion.patrones.CompletarSecuencia;
import com.regletas.modulo.familiarizacion.patrones.ContinuarSecuencia;
import com.regletas.modulo.familiarizacion.patrones.CorregirErrorSecuencia;
import com.regletas.modulo.familiarizacion.patrones.IdentificarRegularidad;
import com.regletas.modulo.familiarizacion.patrones.InventarPatron;
import com.regletas.modulo.familiarizacion.patrones.SecuenciaConErrorParaCompanero;
import com.regletas.modulo.familiarizacion.patrones.SeleccionarSiguientePieza;
import com.regletas.modulo.familiarizacion.simetria.ColocarSimetrico;
import com.regletas.modulo.familiarizacion.simetria.CorregirErrorSimetria;
import com.regletas.modulo.familiarizacion.simetria.DisenarFiguraSimetrica;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.regletas.dominio.ColorRegleta.*;
import static com.regletas.modulo.familiarizacion.memoria.GeneradorDisposiciones.aleatoria;
import static com.regletas.modulo.familiarizacion.memoria.GeneradorDisposiciones.moverPiezas;
import static com.regletas.reto.NivelReto.*;
import static com.regletas.reto.condicion.Condiciones.*;

public class ModuloFamiliarizacion implements Modulo {

    public static final String ID = "familiarizacion";

    private final List<Reto<?>> retos;

    public ModuloFamiliarizacion() {
        List<Reto<?>> r = new ArrayList<>();
        construccionesCreativas(r);
        patrones(r);
        memoriaVisual(r);
        simetria(r);
        relacionesEspaciales(r);
        this.retos = List.copyOf(r);
    }

    @Override public String id() { return ID; }
    @Override public int numero() { return 1; }
    @Override public String nombre() { return "Familiarización"; }
    @Override public String descripcion() {
        return "Primer contacto con las regletas: construir, descubrir patrones, observar y recordar, jugar con el espejo y ubicar en el espacio.";
    }
    @Override public List<Reto<?>> retos() { return retos; }

    private static String id(String actividad, NivelReto nivel, int n) {
        return "fam-" + actividad + "-" + nivel.name().toLowerCase().substring(0, 3) + "-" + n;
    }

    private void construccionesCreativas(List<Reto<?>> r) {
        String a = "cc";

        r.add(new ConstruccionLibre(id(a, EXPLORADOR, 1), "lo que imagines", 1));
        r.add(new ConstruccionLibre(id(a, EXPLORADOR, 2), "un animal", 3));
        r.add(new ConstruccionLibre(id(a, EXPLORADOR, 3), "tu casa", 4));
        r.add(new VariasFormasMismaIdea(id(a, EXPLORADOR, 4), "el número 10", 3, trenDeLongitud(10)));
        r.add(new VariasFormasMismaIdea(id(a, EXPLORADOR, 5), "el número 7", 3, trenDeLongitud(7)));
        r.add(new VariasFormasMismaIdea(id(a, EXPLORADOR, 6), "una flor", 2, null));

        r.add(new ReproducirModelo(id(a, CONSTRUCTOR, 1), "la casa", Figuras.casa()));
        r.add(new ReproducirModelo(id(a, CONSTRUCTOR, 2), "el tren", Figuras.tren()));
        r.add(new ReproducirModelo(id(a, CONSTRUCTOR, 3), "la escalera", Figuras.escalera()));
        r.add(new ComposicionConCondiciones(id(a, CONSTRUCTOR, 4), "Figura con 4 regletas", CONSTRUCTOR,
                List.of(cantidadExactaDePiezas(4))));
        r.add(new ComposicionConCondiciones(id(a, CONSTRUCTOR, 5), "Solo rojas y verdes", CONSTRUCTOR,
                List.of(soloColores(ROJA, VERDE_CLARO))));
        r.add(new ComposicionConCondiciones(id(a, CONSTRUCTOR, 6), "Figura que mide 15", CONSTRUCTOR,
                List.of(longitudTotal(15))));

        r.add(new ComposicionConCondiciones(id(a, CREADOR, 1), "Diseño de 6 piezas", CREADOR,
                List.of(cantidadExactaDePiezas(6), minimoColoresDistintos(3), sinRegletasEncimadas())));
        r.add(new ComposicionConCondiciones(id(a, CREADOR, 2), "Diseño naranja de 20", CREADOR,
                List.of(incluyeColor(NARANJA), longitudTotal(20), sinRegletasEncimadas())));
        r.add(new ComposicionConCondiciones(id(a, CREADOR, 3), "Diseño en Hz y Ve", CREADOR,
                List.of(minimoDePiezas(5), conHorizontalesYVerticales(), soloColores(ROJA, AMARILLA, AZUL, BLANCA))));
        r.add(new EscenaColaborativa(id(a, CREADOR, 4), "una granja", 2));
        r.add(new EscenaColaborativa(id(a, CREADOR, 5), "un parque de diversiones", 3));
    }

    private void patrones(List<Reto<?>> r) {
        String a = "pa";

        r.add(new ContinuarSecuencia(id(a, EXPLORADOR, 1), "Tren rojo y amarillo", EXPLORADOR,
                Secuencia.repetir(List.of(ROJA, AMARILLA), 6), 2));
        r.add(new ContinuarSecuencia(id(a, EXPLORADOR, 2), "Tren de parejas", EXPLORADOR,
                Secuencia.repetir(List.of(VERDE_CLARO, VERDE_CLARO, AZUL, AZUL), 8), 2));
        r.add(new ContinuarSecuencia(id(a, EXPLORADOR, 3), "Tren rosado y blanco", EXPLORADOR,
                Secuencia.repetir(List.of(ROSADA, BLANCA, BLANCA), 6), 3));
        r.add(new SeleccionarSiguientePieza(id(a, EXPLORADOR, 4),
                Secuencia.repetir(List.of(NARANJA, ROJA), 5), List.of(ROJA, NARANJA, AMARILLA)));
        r.add(new SeleccionarSiguientePieza(id(a, EXPLORADOR, 5),
                Secuencia.repetir(List.of(AMARILLA, VERDE_OSCURO, VERDE_OSCURO), 6), List.of(VERDE_OSCURO, NEGRA, AMARILLA)));
        r.add(new IdentificarRegularidad(id(a, EXPLORADOR, 6), EXPLORADOR,
                Secuencia.repetir(List.of(ROJA, VERDE_CLARO), 6)));

        r.add(new CompletarSecuencia(id(a, CONSTRUCTOR, 1),
                Secuencia.repetir(List.of(ROJA, AMARILLA, AZUL), 9), Set.of(2, 4, 7)));
        r.add(new CompletarSecuencia(id(a, CONSTRUCTOR, 2),
                Secuencia.repetir(List.of(BLANCA, BLANCA, ROSADA, NEGRA), 12), Set.of(1, 6, 10, 11)));
        r.add(CorregirErrorSecuencia.conErroresEn(id(a, CONSTRUCTOR, 3),
                Secuencia.repetir(List.of(ROJA, VERDE_CLARO), 8), Map.of(5, ROJA)));
        r.add(CorregirErrorSecuencia.conErroresEn(id(a, CONSTRUCTOR, 4),
                Secuencia.repetir(List.of(AMARILLA, AMARILLA, AZUL), 9), Map.of(2, AMARILLA, 7, AZUL)));
        r.add(new IdentificarRegularidad(id(a, CONSTRUCTOR, 5), CONSTRUCTOR,
                Secuencia.repetir(List.of(NARANJA, BLANCA, BLANCA, ROSADA), 8)));

        r.add(new InventarPatron(id(a, CREADOR, 1), 2, 2));
        r.add(new InventarPatron(id(a, CREADOR, 2), 3, 2));
        r.add(new InventarPatron(id(a, CREADOR, 3), 2, 3));
        r.add(new SecuenciaConErrorParaCompanero(id(a, CREADOR, 4), "Esconde un error", 2));
        r.add(new SecuenciaConErrorParaCompanero(id(a, CREADOR, 5), "Reto detective para tu equipo", 3));
    }

    private void memoriaVisual(List<Reto<?>> r) {
        String a = "mv";

        for (int i = 0; i < 3; i++) {
            Composicion d = aleatoria(3 + i, 11 + i);
            r.add(new DetectarPiezaDesaparecida(id(a, EXPLORADOR, i + 1), EXPLORADOR, d, d.piezas().get(1).id(), 10));
        }
        for (int i = 0; i < 2; i++) {
            Composicion d = aleatoria(4, 21 + i);
            r.add(new DetectarCambios(id(a, EXPLORADOR, i + 4), EXPLORADOR, d, moverPiezas(d, 1, 4, 21 + i), 10));
        }

        int[][] cambios = {{5, 2}, {5, 2}, {6, 3}};
        for (int i = 0; i < cambios.length; i++) {
            Composicion d = aleatoria(cambios[i][0], 31 + i);
            r.add(new DetectarCambios(id(a, CONSTRUCTOR, i + 1), CONSTRUCTOR, d,
                    moverPiezas(d, cambios[i][1], 3, 31 + i), 8));
        }
        r.add(new ReconstruirConfiguracion(id(a, CONSTRUCTOR, 4), CONSTRUCTOR, Figuras.escalera(), 12));
        r.add(new ReconstruirConfiguracion(id(a, CONSTRUCTOR, 5), CONSTRUCTOR, aleatoria(4, 42), 12));

        r.add(new DisenarRetoDeMemoria(id(a, CREADOR, 1), 4));
        r.add(new DisenarRetoDeMemoria(id(a, CREADOR, 2), 6));
        r.add(new ReconstruirConfiguracion(id(a, CREADOR, 3), CREADOR, aleatoria(6, 51), 8));
        r.add(new ReconstruirConfiguracion(id(a, CREADOR, 4), CREADOR, Figuras.casa(), 10));
        r.add(new ReflexionGuiada(id(a, CREADOR, 5), CategoriaActividad.MEMORIA_VISUAL,
                "¿Qué hiciste para recordar las regletas?",
                List.of("Conté las regletas", "Me fijé en los colores", "Inventé una historia",
                        "Me fijé en dónde estaba cada una", "Cerré los ojos y la imaginé")));
    }

    private void simetria(List<Reto<?>> r) {
        String a = "si";
        EjeSimetria v = EjeSimetria.vertical(10), h = EjeSimetria.horizontal(6), d = EjeSimetria.diagonal();

        r.add(new ColocarSimetrico(id(a, EXPLORADOR, 1), "Espejo amarillo", EXPLORADOR, v,
                Composicion.de(com.regletas.dominio.Regleta.horizontal(AMARILLA, 3, 3)), true));
        r.add(new ColocarSimetrico(id(a, EXPLORADOR, 2), "La mariposa", EXPLORADOR, v, Figuras.mariposa(), true));
        r.add(new ColocarSimetrico(id(a, EXPLORADOR, 3), "La nube en el lago", EXPLORADOR, h, Figuras.nube(), true));
        r.add(new ColocarSimetrico(id(a, EXPLORADOR, 4), "Completa la bandera", EXPLORADOR, v, Figuras.mitadBandera(), true));
        r.add(new ColocarSimetrico(id(a, EXPLORADOR, 5), "Completa la escalera", EXPLORADOR, v, Figuras.mitadEscalonada(), true));

        r.add(new ColocarSimetrico(id(a, CONSTRUCTOR, 1), "El gato", CONSTRUCTOR, v, Figuras.gato(), false));
        r.add(new ColocarSimetrico(id(a, CONSTRUCTOR, 2), "El árbol en el lago", CONSTRUCTOR, h, Figuras.arbolConSol(), false));
        r.add(CorregirErrorSimetria.desdeMitad(id(a, CONSTRUCTOR, 3), v, Figuras.cohete(), 1));
        r.add(new ColocarSimetrico(id(a, CONSTRUCTOR, 4), "Completa el robot", CONSTRUCTOR, v, Figuras.mitadRobot(), false));
        r.add(CorregirErrorSimetria.desdeMitad(id(a, CONSTRUCTOR, 5), v, Figuras.mitadArbol(), 0, 2));

        r.add(new ColocarSimetrico(id(a, CREADOR, 1), "Espejo diagonal", CREADOR, d, Figuras.escaleraDiagonal(), false));
        r.add(new DisenarFiguraSimetrica(id(a, CREADOR, 2), "Tu animal simétrico", v,
                List.of(minimoDePiezas(6), minimoColoresDistintos(3))));
        r.add(new DisenarFiguraSimetrica(id(a, CREADOR, 3), "Diseño en diagonal", d, List.of(minimoDePiezas(4))));
        r.add(new DisenarFiguraSimetrica(id(a, CREADOR, 4), "Espejo de arriba a abajo", h, List.of()));
        r.add(new ReflexionGuiada(id(a, CREADOR, 5), CategoriaActividad.SIMETRIA,
                "¿Cómo sabes que tu figura es simétrica?",
                List.of("Cada regleta tiene su pareja", "Conté los cuadritos hasta la línea",
                        "Doblé la figura en mi imaginación", "Los dos lados tienen los mismos colores")));
    }

    private void relacionesEspaciales(List<Reto<?>> r) {
        String a = "er";
        Caja corral = new Caja(3, 8, 8, 15);
        Referencia elCorral = Referencia.caja(corral, "el corral");
        Composicion escenaCorral = Figuras.corral();

        r.add(new UbicarEnElEspacio(id(a, EXPLORADOR, 1), "A la izquierda",
                "Pon una regleta roja a la izquierda de la azul, a la misma altura.", EXPLORADOR,
                Composicion.de(com.regletas.dominio.Regleta.horizontal(AZUL, 5, 9)),
                List.of(new Tarea(ROJA, Relacion.IZQUIERDA, Referencia.fija(0, "la azul"))), false,
                "¡La roja está a la izquierda de la azul!", List.of("A la misma altura significa en la misma fila.")));
        r.add(new UbicarEnElEspacio(id(a, EXPLORADOR, 2), "Arriba y abajo",
                "Pon una amarilla arriba de la naranja y una verde clara abajo de la naranja.", EXPLORADOR,
                Composicion.de(com.regletas.dominio.Regleta.horizontal(NARANJA, 5, 5)),
                List.of(new Tarea(AMARILLA, Relacion.ARRIBA, Referencia.fija(0, "la naranja")),
                        new Tarea(VERDE_CLARO, Relacion.ABAJO, Referencia.fija(0, "la naranja"))), false,
                "¡Cada regleta está en su lugar!", List.of("Arriba es hacia el techo; abajo, hacia el piso.")));
        r.add(new PreguntaConOpciones(id(a, EXPLORADOR, 3), "¿Dónde está?", EXPLORADOR, CategoriaActividad.RELACIONES_ESPACIALES,
                Composicion.de(com.regletas.dominio.Regleta.horizontal(NARANJA, 6, 5), com.regletas.dominio.Regleta.horizontal(VERDE_OSCURO, 2, 7)),
                "¿Dónde está la verde oscura?",
                List.of("Arriba de la naranja", "Abajo de la naranja", "A la izquierda de la naranja", "A la derecha de la naranja"),
                Set.of("Arriba de la naranja"), "La verde oscura está arriba de la naranja.", List.of("¿Está más cerca del techo o del piso?")));

        r.add(new UbicarEnElEspacio(id(a, CONSTRUCTOR, 1), "Dentro y fuera",
                "El corral es la cerca café y rosada. Pon una roja dentro del corral y una amarilla fuera.", CONSTRUCTOR,
                escenaCorral, List.of(new Tarea(ROJA, Relacion.DENTRO, elCorral), new Tarea(AMARILLA, Relacion.FUERA, elCorral)), false,
                "¡Cada regleta está en su lugar!", List.of("Dentro es en el espacio rodeado por la cerca, sin tocarla.")));
        r.add(new UbicarEnElEspacio(id(a, CONSTRUCTOR, 2), "Izquierda y derecha",
                "Pon una rosada a la izquierda de la negra y una azul a su derecha.", CONSTRUCTOR,
                Composicion.de(com.regletas.dominio.Regleta.vertical(NEGRA, 3, 9)),
                List.of(new Tarea(ROSADA, Relacion.IZQUIERDA, Referencia.fija(0, "la negra")),
                        new Tarea(AZUL, Relacion.DERECHA, Referencia.fija(0, "la negra"))), false,
                "¡Cada regleta está en su lugar!", List.of("La negra está en Ve: pon las otras a la altura de alguna parte de ella.")));
        r.add(new PreguntaConOpciones(id(a, CONSTRUCTOR, 3), "¿Dentro o fuera?", CONSTRUCTOR, CategoriaActividad.RELACIONES_ESPACIALES,
                escenaCorral.agregar(com.regletas.dominio.Regleta.horizontal(ROJA, 5, 10)).agregar(com.regletas.dominio.Regleta.horizontal(AMARILLA, 0, 2)),
                "¿Dónde está la roja?", List.of("Dentro del corral", "Fuera del corral"), Set.of("Dentro del corral"),
                "La roja está dentro del corral: la cerca la rodea.", List.of("¿La cerca rodea a la roja?")));

        r.add(new UbicarEnElEspacio(id(a, CREADOR, 1), "La granja",
                "Arma la granja: un sol (amarilla) arriba del corral, un árbol (verde oscura) a su derecha, un perro (roja) dentro y una piedra (blanca) a su izquierda.",
                CREADOR, escenaCorral,
                List.of(new Tarea(AMARILLA, Relacion.ARRIBA, elCorral), new Tarea(VERDE_OSCURO, Relacion.DERECHA, elCorral),
                        new Tarea(ROJA, Relacion.DENTRO, elCorral), new Tarea(BLANCA, Relacion.IZQUIERDA, elCorral)), true,
                "¡Tu granja quedó lista y cada cosa está en su lugar!", List.of("El árbol puede ir en Ve si no cabe en Hz.")));
        r.add(new UbicarEnElEspacio(id(a, CREADOR, 2), "Sigue las pistas",
                "Pon una azul donde quieras. Luego una roja a su izquierda, una amarilla arriba de ella y una verde clara abajo.",
                CREADOR, Composicion.vacia(),
                List.of(new Tarea(AZUL, null, null),
                        new Tarea(ROJA, Relacion.IZQUIERDA, Referencia.delNino(AZUL, "la azul")),
                        new Tarea(AMARILLA, Relacion.ARRIBA, Referencia.delNino(AZUL, "la azul")),
                        new Tarea(VERDE_CLARO, Relacion.ABAJO, Referencia.delNino(AZUL, "la azul"))), true,
                "¡Seguiste todas las pistas!", List.of("Pon la azul en el centro del tablero para que quepa todo.")));
        r.add(new PreguntaConOpciones(id(a, CREADOR, 3), "Frases verdaderas", CREADOR, CategoriaActividad.RELACIONES_ESPACIALES,
                escenaCorral.agregar(com.regletas.dominio.Regleta.horizontal(ROJA, 5, 10))
                        .agregar(com.regletas.dominio.Regleta.horizontal(AMARILLA, 1, 9))
                        .agregar(com.regletas.dominio.Regleta.vertical(NEGRA, 4, 17)),
                "Marca TODAS las frases verdaderas.",
                List.of("La roja está dentro del corral", "La amarilla está dentro del corral", "La amarilla está arriba del corral",
                        "La negra está a la izquierda del corral", "La negra está a la derecha del corral"),
                Set.of("La roja está dentro del corral", "La amarilla está arriba del corral", "La negra está a la derecha del corral"),
                "¡Encontraste las 3 frases verdaderas!", List.of("Revisa cada frase mirando el tablero.")));
    }
}
