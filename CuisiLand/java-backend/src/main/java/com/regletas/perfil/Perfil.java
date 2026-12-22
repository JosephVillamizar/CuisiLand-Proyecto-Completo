package com.regletas.perfil;

public sealed interface Perfil permits Estudiante, Docente {

    enum Rol { ESTUDIANTE, DOCENTE }

    String id();

    String nombre();

    Rol rol();
}
