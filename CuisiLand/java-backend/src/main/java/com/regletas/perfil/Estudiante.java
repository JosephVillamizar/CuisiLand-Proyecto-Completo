package com.regletas.perfil;

public record Estudiante(String id, String nombre, String avatar, Integer edad) implements Perfil {
    public com.regletas.dominio.Complejidad complejidad() { return com.regletas.dominio.Complejidad.deEdad(edad); }
    @Override public Rol rol() { return Rol.ESTUDIANTE; }
}
