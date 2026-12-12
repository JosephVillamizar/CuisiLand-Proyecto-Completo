package com.regletas.modulo.medicion;

import com.regletas.dominio.Composicion;
import com.regletas.dominio.Regleta;
import com.regletas.dominio.linea.Tramo;
import com.regletas.modulo.Modulo;
import com.regletas.modulo.medicion.LineaPoligonal.Requisito;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto.ObjetoMedible;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;

import java.util.ArrayList;
import java.util.List;

import static com.regletas.dominio.ColorRegleta.*;
import static com.regletas.reto.CategoriaActividad.*;
import static com.regletas.reto.NivelReto.*;

public class ModuloMedicion implements Modulo {

    public static final String ID = "medicion";

    private final List<Reto<?>> retos;

    public ModuloMedicion() {
        List<Reto<?>> r = new ArrayList<>();
        medirObjetos(r);
        compararMedidas(r);
        estimarMedidas(r);
        distanciaYLongitud(r);
        lineasPoligonales(r);
        poligonosYPerimetro(r);
        this.retos = List.copyOf(r);
    }

    @Override public String id() { return ID; }
    @Override public int numero() { return 2; }
    @Override public String nombre() { return "Medición"; }
    @Override public String descripcion() {
        return "Medir, comparar, estimar, distancias, líneas poligonales y perímetro, siempre en unidades.";
    }
    @Override public List<Reto<?>> retos() { return retos; }

    private static String id(String a, NivelReto n, int i) { return "med-" + a + "-" + n.name().toLowerCase().substring(0, 3) + "-" + i; }

    private static ObjetoMedible obj(String tipo, int fila, int col, int largo, String nombre) { return new ObjetoMedible(tipo, nombre, fila, col, largo); }
    private static List<String> p(String... pistas) { return List.of(pistas); }
    private static MedirYResponder medir(String id, String titulo, String consigna, NivelReto n, CategoriaActividad c,
                                         List<ObjetoMedible> objs, List<Fila> filas, Pregunta preg, String fin, List<String> pistas) {
        return new MedirYResponder(id, titulo, consigna, n, c, objs, null, filas, preg, false, fin, pistas);
    }

    private void medirObjetos(List<Reto<?>> r) {
        String a = "mo";
        r.add(medir(id(a, EXPLORADOR, 1), "Mide el lápiz", "La blanca mide 1 unidad. Pon blancas en la fila 2, debajo del lápiz, desde el borde izquierdo hasta cubrirlo.",
                EXPLORADOR, MEDIR_OBJETOS, List.of(obj("lapiz", 0, 0, 6, "el lápiz")), List.of(Fila.de(1).total(6).color(BLANCA)),
                Pregunta.numero("¿Cuántas unidades mide el lápiz?", 6), "El lápiz mide 6 unidades: le caben 6 blancas. En las regletas de verdad, cada unidad es 1 centímetro.",
                p("Empieza justo debajo de la punta izquierda del lápiz.", "Cuenta las blancas una por una.")));
        r.add(medir(id(a, EXPLORADOR, 2), "Mide la oruga", "Mide la oruga con regletas en la fila 2. Puedes usar las que quieras.",
                EXPLORADOR, MEDIR_OBJETOS, List.of(obj("oruga", 0, 0, 4, "la oruga")), List.of(Fila.de(1).total(4)),
                Pregunta.numero("¿Cuántas unidades mide la oruga?", 4), "La oruga mide 4 unidades, igual que la rosada.", p("Cada bolita de la oruga es 1 unidad.")));
        r.add(medir(id(a, EXPLORADOR, 3), "Una sola regleta", "Busca UNA regleta que mida lo mismo que la serpiente y ponla en la fila 2.",
                EXPLORADOR, MEDIR_OBJETOS, List.of(obj("serpiente", 0, 0, 9, "la serpiente")), List.of(Fila.de(1).total(9).cantidad(1)),
                Pregunta.numero("¿Cuántas unidades mide la serpiente?", 9), "La serpiente mide 9 unidades, igual que la azul.", p("Mira el número que tiene cada regleta de la paleta.")));
        r.add(medir(id(a, CONSTRUCTOR, 1), "La cinta larga", "La cinta es más larga que la naranja. Mídela con regletas en la fila 2.",
                CONSTRUCTOR, MEDIR_OBJETOS, List.of(obj("cinta", 0, 0, 13, "la cinta")), List.of(Fila.de(1).total(13)),
                Pregunta.numero("¿Cuántas unidades mide la cinta?", 13), "La cinta mide 13 unidades: una naranja (10) y 3 unidades más.", p("Empieza con la naranja y completa con otra regleta.")));
        r.add(medir(id(a, CONSTRUCTOR, 2), "Medir con rojas", "Mide el lápiz usando solo rojas en la fila 2.",
                CONSTRUCTOR, MEDIR_OBJETOS, List.of(obj("lapiz", 0, 0, 8, "el lápiz")), List.of(Fila.de(1).total(8).color(ROJA)),
                Pregunta.numero("¿Cuántas rojas usaste?", 4), "El lápiz mide 4 rojas, u 8 unidades. Si la unidad es más grande, el número es más pequeño.", p("Cada roja mide 2 unidades.")));
        r.add(medir(id(a, CONSTRUCTOR, 3), "La serpiente gigante", "Mide la serpiente gigante con regletas en la fila 2.",
                CONSTRUCTOR, MEDIR_OBJETOS, List.of(obj("serpiente", 0, 0, 17, "la serpiente")), List.of(Fila.de(1).total(17)),
                Pregunta.numero("¿Cuántas unidades mide la serpiente?", 17), "La serpiente mide 17 unidades.", p("Mira la regla de números encima del tablero.")));
        r.add(new MedirYResponder(id(a, CREADOR, 1), "Tres regletas distintas", "Mide el lápiz en la fila 2 usando exactamente 3 regletas de colores diferentes.",
                CREADOR, MEDIR_OBJETOS, List.of(obj("lapiz", 0, 0, 9, "el lápiz")), null, List.of(Fila.de(1).total(9).cantidad(3).coloresDistintos()), null, true,
                "¡Mediste 9 unidades con 3 regletas diferentes! Hay muchas formas de hacerlo.", p("Prueba con una blanca, una verde clara y una más.")));
        r.add(medir(id(a, CREADOR, 2), "La unidad cambia", "Ahora la unidad es la roja. Mide la cinta con rojas en la fila 2.",
                CREADOR, MEDIR_OBJETOS, List.of(obj("cinta", 0, 0, 10, "la cinta")), List.of(Fila.de(1).total(10).color(ROJA)),
                Pregunta.numero("Si la unidad es la roja, ¿cuánto mide la cinta?", 5).conPista("Cuenta las rojas, no los cuadritos."),
                "Con la roja como unidad, la cinta mide 5. Con la blanca medía 10.", p("Cuenta las rojas, no los cuadritos.")));
        r.add(new MedirYResponder(id(a, CREADOR, 3), "Elige tu unidad", "Elige una regleta como unidad y mide la oruga con regletas iguales en la fila 2.",
                CREADOR, MEDIR_OBJETOS, List.of(obj("oruga", 0, 0, 12, "la oruga")), null, List.of(Fila.de(1).total(12).todasDelMismoColor()), null, true,
                "Con tu unidad, la oruga mide {c}.", p("Prueba con verdes oscuras, rosadas o verdes claras.")));
    }

    private void compararMedidas(List<Reto<?>> r) {
        String a = "cm";
        r.add(medir(id(a, EXPLORADOR, 1), "¿Cuál es más largo?", "Observa el lápiz y la oruga. Si quieres, mídelos con regletas debajo de cada uno.",
                EXPLORADOR, COMPARAR_MEDIDAS, List.of(obj("lapiz", 0, 0, 7, "el lápiz"), obj("oruga", 2, 0, 4, "la oruga")), List.of(),
                Pregunta.opciones("¿Cuál es más largo?", "El lápiz", "El lápiz", "La oruga", "Miden igual"),
                "El lápiz mide 7 y la oruga 4: el lápiz es más largo.", p("Los dos empiezan en el mismo borde: mira dónde termina cada uno.")));
        r.add(medir(id(a, EXPLORADOR, 2), "Entre los dos", "En la fila 5 pon UNA regleta más larga que la oruga y más corta que el lápiz.",
                EXPLORADOR, COMPARAR_MEDIDAS, List.of(obj("lapiz", 0, 0, 8, "el lápiz"), obj("oruga", 2, 0, 4, "la oruga")),
                List.of(Fila.de(4).cantidad(1).entre(4, 8)), null, "4 < {v} < 8: tu regleta es más larga que la oruga y más corta que el lápiz.",
                p("Puede ser la amarilla, la verde oscura o la negra.")));
        r.add(medir(id(a, EXPLORADOR, 3), "¿Miden igual?", "Observa la cinta y la serpiente. Ojo: no empiezan en el mismo lugar.",
                EXPLORADOR, COMPARAR_MEDIDAS, List.of(obj("cinta", 0, 3, 6, "la cinta"), obj("serpiente", 2, 0, 6, "la serpiente")), List.of(),
                Pregunta.opciones("¿Cómo son la cinta y la serpiente?", "Miden igual", "La cinta es más larga", "La serpiente es más larga", "Miden igual"),
                "Las dos miden 6 unidades. ¡Aunque la cinta empieza más a la derecha, miden igual!", p("Cuenta los cuadritos de cada una.")));
        r.add(medir(id(a, CONSTRUCTOR, 1), "¿Cuánto más largo?", "Mide la serpiente en la fila 2. En la fila 4 mide la oruga y completa hasta igualar a la serpiente.",
                CONSTRUCTOR, COMPARAR_MEDIDAS, List.of(obj("serpiente", 0, 0, 9, "la serpiente"), obj("oruga", 2, 0, 5, "la oruga")),
                List.of(Fila.de(1).total(9), Fila.de(3).total(9).cantidad(2).incluye(5)),
                Pregunta.numero("¿Cuántas unidades más mide la serpiente que la oruga?", 4),
                "La serpiente mide 4 unidades más que la oruga: la rosada es la diferencia.", p("En la fila 4 pon primero la amarilla (5) y después la regleta que falta.")));
        r.add(medir(id(a, CONSTRUCTOR, 2), "El más largo de los tres", "Observa los tres objetos. Si quieres, mídelos con regletas debajo de cada uno.",
                CONSTRUCTOR, COMPARAR_MEDIDAS, List.of(obj("lapiz", 0, 0, 6, "el lápiz"), obj("cinta", 3, 0, 8, "la cinta"), obj("oruga", 6, 0, 5, "la oruga")), List.of(),
                Pregunta.opciones("¿Cuál es el más largo?", "La cinta", "El lápiz", "La cinta", "La oruga"),
                "La cinta (8) es más larga que el lápiz (6) y que la oruga (5).", p("Pon una regleta debajo de cada objeto para comparar.")));
        r.add(medir(id(a, CONSTRUCTOR, 3), "Iguala la medida", "Construye en la fila 2 un tren de 2 regletas que mida lo mismo que la cinta.",
                CONSTRUCTOR, COMPARAR_MEDIDAS, List.of(obj("cinta", 0, 0, 11, "la cinta")), List.of(Fila.de(1).total(11).cantidad(2)), null,
                "Tu tren mide 11 unidades, igual que la cinta.", p("La naranja y una blanca, o la azul y una roja...")));
        r.add(new OrdenarLongitudes(id(a, CREADOR, 1), CREADOR, 3));
        r.add(new MedirYResponder(id(a, CREADOR, 2), "Mayor, menor o igual", "El lápiz mide 7 y la oruga mide 5. ¿Qué símbolo va entre los dos números?",
                CREADOR, COMPARAR_MEDIDAS, List.of(obj("lapiz", 0, 0, 7, "el lápiz"), obj("oruga", 2, 0, 5, "la oruga")), null, List.of(),
                Pregunta.opciones("7  ___  5", ">", ">", "<", "="), false,
                "7 > 5: el lápiz es más largo. La punta del símbolo mira al número menor.", p("El símbolo se abre hacia el número mayor.")));
        r.add(new TrenesIguales(id(a, CREADOR, 3), "Dos caminos iguales", CREADOR, COMPARAR_MEDIDAS, 12, 2, 2));
    }

    private void estimarMedidas(List<Reto<?>> r) {
        String a = "es";
        Object[][] datos = {
                {EXPLORADOR, 1, "Estima el lápiz", "lapiz", "el lápiz", 5, "Imagina cuántas blancas caben."},
                {EXPLORADOR, 2, "Estima la oruga", "oruga", "la oruga", 3, "Compárala con la verde clara."},
                {EXPLORADOR, 3, "Estima la serpiente", "serpiente", "la serpiente", 8, "¿Es más corta o más larga que la naranja (10)?"},
                {CONSTRUCTOR, 1, "Estima la cinta", "cinta", "la cinta", 12, "Piensa en la naranja: mide 10."},
                {CONSTRUCTOR, 2, "Estima el lápiz largo", "lapiz", "el lápiz", 15, "Una naranja y una amarilla juntas miden 15."},
                {CONSTRUCTOR, 3, "Estima la serpiente", "serpiente", "la serpiente", 11, "Es un poquito más larga que la naranja."},
                {CREADOR, 2, "Estima la cinta larga", "cinta", "la cinta", 18, "Casi dos naranjas."},
                {CREADOR, 3, "Estima la oruga gigante", "oruga", "la oruga", 19, "Cuenta las bolitas de 5 en 5."}};
        for (Object[] d : datos) {
            r.add(new EstimarYMedir(id(a, (NivelReto) d[0], (int) d[1]), (String) d[2],
                    "Primero adivina cuánto mide " + d[4] + ". Después mídelo con regletas en la fila 2.", (NivelReto) d[0],
                    obj((String) d[3], 0, 0, (int) d[5], (String) d[4]), null, Fila.de(1).total((int) d[5]), p((String) d[6])));
        }
        r.add(new EstimarYMedir(id(a, CREADOR, 1), "Estima con la naranja",
                "La naranja mide 10. Úsala como referencia para adivinar cuánto mide la serpiente. Luego mídela en la fila 4.", CREADOR,
                obj("serpiente", 2, 0, 16, "la serpiente"), Composicion.de(Regleta.horizontal(NARANJA, 0, 0)), Fila.de(3).total(16),
                p("Compara: ¿cuánto sobresale después de la naranja?")));
    }

    private void distanciaYLongitud(List<Reto<?>> r) {
        String a = "dl";
        String nino = "el niño";
        r.add(medir(id(a, EXPLORADOR, 1), "¿Qué tan lejos está la casa?", "El niño quiere ir a su casa. Llena el camino entre los dos con regletas, pegaditas.",
                EXPLORADOR, DISTANCIA_LONGITUD, List.of(obj("nino", 2, 0, 1, nino), obj("casa", 2, 7, 1, "la casa")), List.of(Fila.de(2).desde(1, nino).total(6)),
                Pregunta.numero("¿A cuántas unidades está la casa del niño?", 6), "La casa está a 6 unidades del niño.", p("Empieza justo al lado del niño y llega hasta la casa.")));
        r.add(medir(id(a, EXPLORADOR, 2), "Hasta el árbol", "Llena el camino desde el niño hasta el árbol.",
                EXPLORADOR, DISTANCIA_LONGITUD, List.of(obj("nino", 4, 2, 1, nino), obj("arbol", 4, 7, 1, "el árbol")), List.of(Fila.de(4).desde(3, nino).total(4)),
                Pregunta.numero("¿A cuántas unidades está el árbol?", 4), "El árbol está a 4 unidades del niño.", p("Entre el niño y el árbol hay 4 cuadritos vacíos.")));
        r.add(medir(id(a, EXPLORADOR, 3), "Con una sola regleta", "Llena el camino hasta la bandera con UNA sola regleta.",
                EXPLORADOR, DISTANCIA_LONGITUD, List.of(obj("nino", 3, 0, 1, nino), obj("bandera", 3, 10, 1, "la bandera")), List.of(Fila.de(3).desde(1, nino).total(9).cantidad(1)),
                Pregunta.numero("¿A cuántas unidades está la bandera?", 9), "La bandera está a 9 unidades, lo que mide la azul.", p("Cuenta los cuadritos vacíos.")));
        r.add(medir(id(a, CONSTRUCTOR, 1), "Un camino largo", "Llena el camino desde el niño hasta la casa.",
                CONSTRUCTOR, DISTANCIA_LONGITUD, List.of(obj("nino", 2, 0, 1, nino), obj("casa", 2, 15, 1, "la casa")), List.of(Fila.de(2).desde(1, nino).total(14)),
                Pregunta.numero("¿A cuántas unidades está la casa?", 14), "La casa está a 14 unidades del niño.", p("Usa una naranja y completa con otra regleta.")));
        r.add(medir(id(a, CONSTRUCTOR, 2), "¿Qué está más cerca?", "Mide la distancia del niño al árbol (fila 2) y del niño a la casa (fila 5).",
                CONSTRUCTOR, DISTANCIA_LONGITUD,
                List.of(obj("nino", 1, 0, 1, nino), obj("arbol", 1, 8, 1, "el árbol"), obj("nino", 4, 0, 1, nino), obj("casa", 4, 6, 1, "la casa")),
                List.of(Fila.de(1).desde(1, nino).total(7), Fila.de(4).desde(1, nino).total(5)),
                Pregunta.opciones("¿Qué está más cerca del niño?", "La casa", "El árbol", "La casa", "Están igual de cerca"),
                "La casa está a 5 unidades y el árbol a 7: la casa está más cerca.", p("La distancia más corta es la que está más cerca.")));
        r.add(medir(id(a, CONSTRUCTOR, 3), "Longitud y distancia",
                "La longitud es lo que mide un objeto. La distancia es el espacio entre dos cosas. Mide el lápiz (fila 2) y la distancia hasta la bandera (fila 4).",
                CONSTRUCTOR, DISTANCIA_LONGITUD, List.of(obj("lapiz", 0, 0, 6, "el lápiz"), obj("nino", 3, 0, 1, nino), obj("bandera", 3, 9, 1, "la bandera")),
                List.of(Fila.de(1).total(6), Fila.de(3).desde(1, nino).total(8)),
                Pregunta.opciones("¿Qué es más grande?", "La distancia hasta la bandera", "La longitud del lápiz", "La distancia hasta la bandera", "Son iguales"),
                "El lápiz mide 6 de longitud y la bandera está a 8 de distancia.", p("Mide las dos cosas con regletas y compara.")));
        r.add(medir(id(a, CREADOR, 1), "A 5 unidades", "Pon la regleta azul en la fila del niño, a 5 unidades de distancia de él.",
                CREADOR, DISTANCIA_LONGITUD, List.of(obj("nino", 3, 0, 1, nino)), List.of(Fila.de(3).desde(6, "5 cuadritos vacíos después de el niño").cantidad(1).color(AZUL)),
                null, "La azul está a 5 unidades del niño: entre ellos caben 5 blancas.", p("Deja 5 cuadritos vacíos después del niño.")));
        r.add(medir(id(a, CREADOR, 2), "La meta lejana", "Llena el camino desde el niño hasta la bandera de la meta.",
                CREADOR, DISTANCIA_LONGITUD, List.of(obj("nino", 2, 0, 1, nino), obj("bandera", 2, 19, 1, "la bandera")), List.of(Fila.de(2).desde(1, nino).total(18)),
                Pregunta.numero("¿A cuántas unidades está la meta?", 18), "La meta está a 18 unidades.", p("Casi dos naranjas.")));
        r.add(medir(id(a, CREADOR, 3), "Dos regletas iguales", "Llena el camino hasta la casa con 2 regletas iguales.",
                CREADOR, DISTANCIA_LONGITUD, List.of(obj("nino", 3, 0, 1, nino), obj("casa", 3, 13, 1, "la casa")), List.of(Fila.de(3).desde(1, nino).total(12).cantidad(2).todasDelMismoColor()),
                Pregunta.numero("¿A cuántas unidades está la casa?", 12), "La casa está a 12 unidades: dos verdes oscuras de 6.", p("Dos regletas iguales que juntas midan 12.")));
    }

    private static LineaPoligonal linea(String id, String titulo, String consigna, NivelReto n, CategoriaActividad c, List<Tramo> fijos,
                                        List<int[]> estrellas, boolean cerrar, Requisito req, Pregunta preg, boolean sinConstruir, boolean crea,
                                        String fin, List<String> pistas) {
        return new LineaPoligonal(id, titulo, consigna, n, c, fijos, estrellas, cerrar, req, preg, sinConstruir, crea, fin, pistas);
    }

    private void lineasPoligonales(List<Reto<?>> r) {
        String a = "lp";
        CategoriaActividad c = LINEAS_POLIGONALES;
        r.add(linea(id(a, EXPLORADOR, 1), "Cuenta la línea", "Esta línea poligonal está hecha con una naranja (10), una amarilla (5) y una roja (2). ¿Cuánto mide en total?",
                EXPLORADOR, c, List.of(Tramo.hz(NARANJA, 2, 2), Tramo.ve(AMARILLA, 12, 2), Tramo.hz(ROJA, 12, 7)), List.of(), false, null,
                Pregunta.numero("¿Cuántas unidades mide la línea?", 17), true, false,
                "10 + 5 + 2 = 17 unidades. Una línea poligonal está hecha de segmentos rectos unidos por sus puntas.", p("Mira el número que tiene cada regleta.")));
        r.add(linea(id(a, EXPLORADOR, 2), "¿Abierta o cerrada?", "Observa la línea poligonal. ¿Su final se junta con su principio?",
                EXPLORADOR, c, List.of(Tramo.hz(AMARILLA, 4, 3), Tramo.ve(VERDE_CLARO, 9, 3), Tramo.hz(AMARILLA, 4, 6), Tramo.ve(VERDE_CLARO, 4, 3)),
                List.of(), false, null, Pregunta.opciones("¿Cómo es esta línea poligonal?", "Cerrada", "Abierta", "Cerrada"), true, false,
                "Es cerrada: el final se junta con el principio. Las líneas poligonales cerradas se llaman polígonos.", p("Recorre la línea con el dedo: ¿vuelves al punto de partida?")));
        r.add(linea(id(a, EXPLORADOR, 3), "Une las estrellas", "Une las estrellas en orden (1, 2 y 3) con regletas sobre las líneas de la cuadrícula.",
                EXPLORADOR, c, List.of(), List.of(new int[]{2, 3}, new int[]{7, 3}, new int[]{7, 8}), false, null,
                Pregunta.numero("¿Cuántas unidades mide tu línea?", 10), false, false,
                "De la estrella 1 a la 2 hay 5 unidades y de la 2 a la 3 otras 5: la línea mide 10.", p("Las regletas van sobre las líneas, de punto a punto.")));
        r.add(linea(id(a, CONSTRUCTOR, 1), "La constelación del cazador", "Une las 4 estrellas en orden con regletas sobre las líneas.",
                CONSTRUCTOR, c, List.of(), List.of(new int[]{1, 2}, new int[]{11, 2}, new int[]{11, 6}, new int[]{16, 6}), false, null,
                Pregunta.numero("¿Cuántas unidades mide la constelación?", 19), false, false, "10 + 4 + 5 = 19 unidades.", p("Entre la estrella 1 y la 2 cabe una naranja.")));
        r.add(linea(id(a, CONSTRUCTOR, 2), "Línea de 10, 5 y 2", "Construye una línea poligonal abierta con una naranja, una amarilla y una roja, unidas por sus puntas.",
                CONSTRUCTOR, c, List.of(), List.of(), false, Requisito.lineaAbierta().usa(10, 5, 2),
                Pregunta.numero("¿Cuántas unidades mide tu línea?", 17), false, false, "10 + 5 + 2 = 17 unidades.", p("La punta de una regleta debe tocar la punta de la siguiente.")));
        r.add(linea(id(a, CONSTRUCTOR, 3), "Cuenta de 5 en 5", "Esta línea está hecha solo con amarillas. ¿Cuánto mide?",
                CONSTRUCTOR, c, List.of(Tramo.hz(AMARILLA, 2, 2), Tramo.ve(AMARILLA, 7, 2), Tramo.hz(AMARILLA, 7, 7), Tramo.ve(AMARILLA, 12, 7)),
                List.of(), false, null, Pregunta.numero("¿Cuántas unidades mide la línea?", 20), true, false, "5, 10, 15, 20: la línea mide 20 unidades.", p("Cuenta de 5 en 5.")));
        r.add(linea(id(a, CREADOR, 1), "Línea abierta de 15", "Construye una línea poligonal abierta que mida 15 unidades y tenga al menos 3 segmentos.",
                CREADOR, c, List.of(), List.of(), false, Requisito.lineaAbierta().total(15).minSegmentos(3), null, false, true,
                "¡Tu línea abierta mide 15 unidades!", p("Cada vez que la línea dobla, empieza un segmento nuevo.")));
        r.add(linea(id(a, CREADOR, 2), "Constelación cerrada", "Une las estrellas en orden y vuelve a la primera para cerrar la figura.",
                CREADOR, c, List.of(), List.of(new int[]{2, 2}, new int[]{10, 2}, new int[]{10, 7}, new int[]{2, 7}), true, null,
                Pregunta.numero("¿Cuánto mide el contorno de la constelación?", 26).conMaximo(40), false, false,
                "8 + 5 + 8 + 5 = 26 unidades. Al cerrar la línea formaste un rectángulo.", p("Después de la estrella 4, vuelve a la 1.")));
        r.add(linea(id(a, CREADOR, 3), "Tu constelación", "Inventa tu constelación: una línea abierta con exactamente 4 segmentos. Luego di cuánto mide.",
                CREADOR, c, List.of(), List.of(), false, Requisito.lineaAbierta().segmentos(4),
                Pregunta.automatica("¿Cuántas unidades mide tu constelación?", 40), false, true, "Tu constelación mide {t} unidades.", p("Haz 3 vueltas: así tendrás 4 segmentos.")));
    }

    private void poligonosYPerimetro(List<Reto<?>> r) {
        String a = "pp";
        CategoriaActividad c = POLIGONOS_PERIMETRO;
        r.add(linea(id(a, EXPLORADOR, 1), "El contorno del cuadrado",
                "El contorno es la línea que rodea una figura. El perímetro es cuánto mide el contorno. ¿Cuánto mide el contorno de este cuadrado?",
                EXPLORADOR, c, List.of(Tramo.hz(ROSADA, 3, 3), Tramo.ve(ROSADA, 7, 3), Tramo.hz(ROSADA, 3, 7), Tramo.ve(ROSADA, 3, 3)), List.of(), false, null,
                Pregunta.numero("¿Cuántas unidades mide el contorno?", 16), true, false, "4 + 4 + 4 + 4 = 16 unidades. Ese es el perímetro del cuadrado.",
                p("Recorre el contorno con el dedo y suma cada lado.")));
        r.add(linea(id(a, EXPLORADOR, 2), "El contorno del rectángulo", "¿Cuánto mide el contorno de este rectángulo?",
                EXPLORADOR, c, List.of(Tramo.hz(VERDE_OSCURO, 2, 4), Tramo.ve(VERDE_CLARO, 8, 4), Tramo.hz(VERDE_OSCURO, 2, 7), Tramo.ve(VERDE_CLARO, 2, 4)), List.of(), false, null,
                Pregunta.numero("¿Cuántas unidades mide el contorno?", 18), true, false, "6 + 3 + 6 + 3 = 18 unidades.", p("Dos lados miden 6 y dos lados miden 3.")));
        r.add(linea(id(a, EXPLORADOR, 3), "Cierra el cuadrado", "Al cuadrado le falta un lado. Ponlo para cerrar el contorno.",
                EXPLORADOR, c, List.of(Tramo.hz(AMARILLA, 4, 2), Tramo.ve(AMARILLA, 9, 2), Tramo.hz(AMARILLA, 4, 7)), List.of(), false, Requisito.poligono().forma("cuadrado"),
                Pregunta.numero("¿Cuánto mide el contorno ahora?", 20), false, false, "¡Cerraste el cuadrado! Su contorno mide 20 unidades.",
                p("Falta el lado izquierdo: una amarilla en Ve (vertical).")));
        r.add(linea(id(a, CONSTRUCTOR, 1), "Un polígono de 12", "Crea un polígono (una línea cerrada) de 12 unidades. Cada unidad es el lado de un cuadrito, igual que una regleta blanca.",
                CONSTRUCTOR, c, List.of(), List.of(), false, Requisito.poligono().total(12), null, false, false, "¡Tu polígono tiene un perímetro de 12 unidades!", p("Un cuadrado de lado 3 mide 12.")));
        r.add(linea(id(a, CONSTRUCTOR, 2), "Un cuadrado de 16", "Crea un cuadrado cuyo contorno mida 16 unidades.",
                CONSTRUCTOR, c, List.of(), List.of(), false, Requisito.poligono().total(16).forma("cuadrado"), null, false, false, "4 lados de 4 unidades: perímetro 16.", p("Cada lado mide 4: usa rosadas.")));
        r.add(linea(id(a, CONSTRUCTOR, 3), "Un rectángulo de 14", "Crea un rectángulo (que no sea cuadrado) con un contorno de 14 unidades.",
                CONSTRUCTOR, c, List.of(), List.of(), false, Requisito.poligono().total(14).forma("rectangulo"), null, false, false,
                "¡Tu rectángulo tiene un perímetro de 14 unidades!", p("Prueba con lados de 4 y de 3.")));
        r.add(linea(id(a, CREADOR, 1), "Dos rectángulos de 20", "Crea dos rectángulos diferentes, separados, cada uno con un contorno de 20 unidades.",
                CREADOR, c, List.of(), List.of(), false, Requisito.poligono().total(20).forma("rect4").varias(2, true), null, false, true,
                "¡Dos rectángulos distintos con el mismo perímetro: 20 unidades!", p("Uno de 6 por 4 y otro de 7 por 3, por ejemplo.")));
        r.add(linea(id(a, CREADOR, 2), "Un polígono de 6 lados", "Crea un polígono de 6 lados con un contorno de 24 unidades.",
                CREADOR, c, List.of(), List.of(), false, Requisito.poligono().total(24).lados(6), null, false, true,
                "¡Tu polígono de 6 lados mide 24 unidades de contorno!", p("Una figura en forma de L tiene 6 lados.")));
        r.add(linea(id(a, CREADOR, 3), "Inventa tu polígono", "Crea el polígono que quieras y di cuánto mide su contorno.",
                CREADOR, c, List.of(), List.of(), false, Requisito.poligono(),
                Pregunta.automatica("¿Cuántas unidades mide el contorno de tu polígono?", 40), false, true,
                "El contorno de tu polígono mide {t} unidades.", p("Cuenta el valor de cada regleta del contorno.")));
    }
}
