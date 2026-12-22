package com.regletas.reto.condicion;

import com.regletas.dominio.Composicion;

public interface Condicion {

    String descripcion();

    boolean cumple(Composicion composicion);
}
