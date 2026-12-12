package com.regletas.modulo.medicion;

import com.regletas.reto.Retroalimentacion;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public record Pregunta(String texto, Integer respuestaNumero, List<String> opciones, String respuestaOpcion,
                       int maximo, String pista) {

    public static Pregunta numero(String texto, int respuesta) { return new Pregunta(texto, respuesta, List.of(), null, 20, null); }
    public static Pregunta automatica(String texto, int maximo) { return new Pregunta(texto, null, List.of(), null, maximo, null); }
    public static Pregunta opciones(String texto, String correcta, String... opciones) {
        return new Pregunta(texto, null, List.of(opciones), correcta, 20, null);
    }

    public Pregunta conMaximo(int m) { return new Pregunta(texto, respuestaNumero, opciones, respuestaOpcion, m, pista); }
    public Pregunta conPista(String p) { return new Pregunta(texto, respuestaNumero, opciones, respuestaOpcion, maximo, p); }

    public boolean conOpciones() { return !opciones.isEmpty(); }

    public Optional<Retroalimentacion> revisar(Integer numero, Set<String> elegidas, boolean construyo, Integer automatica) {
        boolean sinRespuesta = conOpciones() ? elegidas.isEmpty() : numero == null;
        if (sinRespuesta) {
            return Optional.of(Retroalimentacion.casi((construyo ? "¡Muy bien! " : "") + "Ahora responde la pregunta de abajo.", null, Set.of()));
        }
        if (conOpciones()) {
            return elegidas.equals(Set.of(respuestaOpcion)) ? Optional.empty()
                    : Optional.of(Retroalimentacion.otraVez("Esa no es. Observa otra vez el tablero.", pista));
        }
        int correcta = respuestaNumero != null ? respuestaNumero : automatica;
        return numero == correcta ? Optional.empty()
                : Optional.of(Retroalimentacion.otraVez(numero + " no es la respuesta. Cuenta las unidades otra vez.",
                        pista != null ? pista : "Suma el número de cada regleta."));
    }
}
