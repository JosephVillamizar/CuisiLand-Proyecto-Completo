package com.regletas.reto;

import com.regletas.reto.respuesta.Respuesta;

public interface GeneraRetoParaCompanero<R extends Respuesta> {

    Reto<?> crearRetoParaCompanero(R creacionValida, String autorId);
}
