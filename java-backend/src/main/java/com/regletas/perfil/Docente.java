package com.regletas.perfil;

public record Docente(String id, String nombre) implements Perfil {
    @Override public Rol rol() { return Rol.DOCENTE; }
}
