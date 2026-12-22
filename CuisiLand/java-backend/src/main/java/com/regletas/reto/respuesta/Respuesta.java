package com.regletas.reto.respuesta;

/**
 * Lo que entrega el estudiante para resolver un reto.
 *
 * <p>Es una interfaz sellada: solo las clases listadas en {@code permits} pueden implementarla. Así, el
 * conjunto de formas de respuesta está cerrado y el compilador puede verificar que todas se manejan.</p>
 */
public sealed interface Respuesta permits RespuestaComposicion, RespuestaVariasComposiciones,
        RespuestaColaborativa, RespuestaSecuencia, RespuestaColor, RespuestaOpcion, RespuestaSeleccion,
        RespuestaMedicion, RespuestaLineas {
}
