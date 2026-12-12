package com.regletas.modulo;

import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;

import java.util.List;
import java.util.Optional;

public interface Modulo {

    String id();

    int numero();

    String nombre();

    String descripcion();

    default List<CategoriaActividad> categorias() { return CategoriaActividad.delModulo(id()); }

    List<Reto<?>> retos();

    default List<Reto<?>> retos(CategoriaActividad categoria, NivelReto nivel) {
        return retos().stream()
                .filter(r -> r.categoria() == categoria && r.nivel() == nivel)
                .toList();
    }

    default Optional<Reto<?>> buscar(String retoId) {
        return retos().stream().filter(r -> r.id().equals(retoId)).findFirst();
    }
}
