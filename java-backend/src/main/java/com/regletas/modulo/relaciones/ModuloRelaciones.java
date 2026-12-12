package com.regletas.modulo.relaciones;

import com.regletas.dominio.Composicion;
import com.regletas.dominio.Regleta;
import com.regletas.modulo.Modulo;
import com.regletas.modulo.medicion.Fila;
import com.regletas.modulo.medicion.MedirYResponder;
import com.regletas.modulo.medicion.Pregunta;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;

import java.util.ArrayList;
import java.util.List;

import static com.regletas.dominio.ColorRegleta.*;
import static com.regletas.reto.CategoriaActividad.DOBLE_Y_MITAD;
import static com.regletas.reto.NivelReto.*;

/**
 * Módulo 3, Relaciones numéricas (doble y mitad, y las actividades previstas para completar el módulo).
 *
 * <p>Hoy contiene un único subtema abierto, «Doble y mitad», con 9 retos en tres niveles. Los demás
 * subtemas están declarados en {@code CategoriaActividad} con el indicador {@code bloqueada()} para
 * completarlos en una versión posterior.</p>
 */
public class ModuloRelaciones implements Modulo {

    public static final String ID = "relaciones";

    private final List<Reto<?>> retos;

    public ModuloRelaciones() {
        List<Reto<?>> r = new ArrayList<>();
        dobleYMitad(r);
        this.retos = List.copyOf(r);
    }

    @Override public String id() { return ID; }
    @Override public int numero() { return 3; }
    @Override public String nombre() { return "Relaciones numéricas"; }
    @Override public String descripcion() {
        return "Doble y mitad, componer y descomponer, equivalencias y estimación de cálculos.";
    }
    @Override public List<Reto<?>> retos() { return retos; }

    private static String id(NivelReto n, int i) { return "rel-dm-" + n.name().toLowerCase().substring(0, 3) + "-" + i; }

    private static Composicion fijas(Regleta... r) { return Composicion.de(r); }

    private static Regleta h(com.regletas.dominio.ColorRegleta c, int fila) { return Regleta.horizontal(c, fila, 0); }

    private static MedirYResponder reto(NivelReto n, int i, String titulo, String consigna, Composicion fijas,
                                        List<Fila> filas, Pregunta pregunta, String fin, String... pistas) {
        return new MedirYResponder(id(n, i), titulo, consigna, n, DOBLE_Y_MITAD, List.of(), fijas, filas, pregunta, false, fin, List.of(pistas));
    }

    private void dobleYMitad(List<Reto<?>> r) {
        r.add(reto(EXPLORADOR, 1, "El doble de la roja",
                "El doble es lo mismo dos veces. Pon dos rojas pegaditas en la fila 3. Luego, en la fila 5, pon UNA regleta que mida lo mismo que las dos rojas juntas.",
                fijas(h(ROJA, 0)), List.of(Fila.de(2).total(4).color(ROJA).cantidad(2), Fila.de(4).total(4).cantidad(1)),
                Pregunta.opciones("¿Qué regleta es el doble de la roja?", "La rosada", "La rosada", "La verde clara", "La amarilla"),
                "2 + 2 = 4: la rosada es el doble de la roja. Esa es la relación 2 a 1: la rosada mide 2 rojas.",
                "Pon una roja y otra roja justo después, sin espacio.", "Busca en la paleta la regleta que mide 4."));
        r.add(reto(EXPLORADOR, 2, "La mitad de la café",
                "Busca dos regletas IGUALES que, juntas, midan lo mismo que la café. Ponlas en la fila 3, desde el borde izquierdo.",
                fijas(h(CAFE, 0)), List.of(Fila.de(2).total(8).cantidad(2).todasDelMismoColor()),
                Pregunta.opciones("¿Qué regleta es la mitad de la café?", "La rosada", "La rosada", "La roja", "La negra"),
                "Dos rosadas forman la café: 4 + 4 = 8. La rosada es la mitad de la café. Esa es la relación 1 a 2.",
                "La café mide 8. ¿Qué número sumado dos veces da 8?", "Prueba con dos regletas del mismo color."));
        r.add(reto(EXPLORADOR, 3, "¿Quién es el doble?",
                "Observa la roja de la fila 1 y la rosada de la fila 3. Si quieres, comprueba poniendo rojas debajo de la rosada.",
                fijas(h(ROJA, 0), h(ROSADA, 2)), List.of(),
                Pregunta.opciones("¿Qué relación hay entre la roja y la rosada?", "La rosada es el doble de la roja",
                        "La rosada es el doble de la roja", "La roja es el doble de la rosada", "Miden lo mismo"),
                "En la rosada caben exactamente 2 rojas: la rosada es el doble de la roja, y la roja es la mitad de la rosada.",
                "Pon dos rojas en la fila 4, debajo de la rosada, y compara dónde terminan."));
        r.add(reto(CONSTRUCTOR, 1, "Parejas del doble",
                "Debajo de cada regleta pon UNA regleta que sea su doble: en la fila 2 el doble de la blanca, en la fila 5 el doble de la verde clara y en la fila 8 el doble de la amarilla.",
                fijas(h(BLANCA, 0), h(VERDE_CLARO, 3), h(AMARILLA, 6)),
                List.of(Fila.de(1).total(2).cantidad(1), Fila.de(4).total(6).cantidad(1), Fila.de(7).total(10).cantidad(1)), null,
                "Roja = 2 blancas, verde oscura = 2 verdes claras y naranja = 2 amarillas. Cada pareja tiene la relación 2 a 1.",
                "El doble de 1 es 2, el doble de 3 es 6 y el doble de 5 es 10."));
        r.add(reto(CONSTRUCTOR, 2, "Parejas de la mitad",
                "Debajo de cada regleta pon UNA regleta que sea su mitad: en la fila 2 la mitad de la rosada, en la fila 5 la mitad de la verde oscura y en la fila 8 la mitad de la naranja.",
                fijas(h(ROSADA, 0), h(VERDE_OSCURO, 3), h(NARANJA, 6)),
                List.of(Fila.de(1).total(2).cantidad(1), Fila.de(4).total(3).cantidad(1), Fila.de(7).total(5).cantidad(1)), null,
                "La roja es la mitad de la rosada, la verde clara de la verde oscura y la amarilla de la naranja. Cada pareja tiene la relación 1 a 2.",
                "La mitad cabe exactamente dos veces en la regleta de arriba.", "La mitad de 4 es 2, la de 6 es 3 y la de 10 es 5."));
        r.add(reto(CONSTRUCTOR, 3, "¿Todas tienen mitad?",
                "Parte la café en dos regletas iguales en la fila 3. Después piensa: ¿todas las regletas se pueden partir así?",
                fijas(h(CAFE, 0)), List.of(Fila.de(2).total(8).cantidad(2).todasDelMismoColor()),
                Pregunta.opciones("¿Cuál de estas regletas NO se puede partir en dos regletas iguales?", "La negra",
                        "La roja", "La negra", "La verde oscura", "La naranja"),
                "La café se parte en dos rosadas: 4 + 4 = 8. La negra mide 7 y no tiene mitad exacta, porque 7 es impar. Solo los pares (2, 4, 6, 8 y 10) se parten en dos regletas iguales.",
                "Prueba a partir cada regleta con dos iguales en la fila 5.", "Los números que se pueden repartir en dos partes iguales se llaman pares."));
        r.add(reto(CREADOR, 1, "El edificio de las mitades",
                "La café es la planta baja del edificio. Cada piso es la mitad del piso de abajo. Construye los pisos en las filas 9, 8 y 7, con UNA regleta cada uno y desde el borde izquierdo.",
                fijas(h(CAFE, 9)), List.of(Fila.de(8).total(4).cantidad(1), Fila.de(7).total(2).cantidad(1), Fila.de(6).total(1).cantidad(1)),
                Pregunta.numero("¿Cuántas blancas caben en la café?", 8),
                "8 → 4 → 2 → 1: cada piso es la mitad del de abajo. Por eso en la café caben 8 blancas: 2 × 2 × 2 = 8.",
                "Empieza por la fila 9: ¿cuál es la mitad de la café?", "Sigue subiendo: la mitad de 4, luego la mitad de 2."));
        r.add(reto(CREADOR, 2, "El doble de la café",
                "Construye en la fila 3 el doble de la café. Ninguna regleta mide tanto: usa un tren de regletas.",
                fijas(h(CAFE, 0)), List.of(Fila.de(2).total(16)),
                Pregunta.numero("¿Cuántas unidades mide el doble de la café?", 16),
                "8 + 8 = 16. Para formar 16 se necesita más de una regleta, por ejemplo una naranja y una verde oscura: 10 + 6 = 16.",
                "Pon dos cafés en la fila 3 y mira cuánto mide el tren.", "También sirve una naranja y una verde oscura."));
        r.add(reto(CREADOR, 3, "El doble del doble",
                "En la fila 3 pon UNA regleta que sea el doble de la verde clara. En la fila 5 construye el doble de esa nueva regleta.",
                fijas(h(VERDE_CLARO, 0)), List.of(Fila.de(2).total(6).cantidad(1), Fila.de(4).total(12)),
                Pregunta.numero("¿Cuántas verdes claras caben en tu tren de la fila 5?", 4),
                "3 → 6 → 12. El doble del doble es 4 veces la regleta: en 12 caben 4 verdes claras.",
                "El doble de 3 es 6.", "El doble de 6 es 12: usa una naranja y una roja, o dos verdes oscuras."));
    }
}
