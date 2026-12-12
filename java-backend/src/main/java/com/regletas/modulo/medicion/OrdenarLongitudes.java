package com.regletas.modulo.medicion;

import com.regletas.dominio.Composicion;
import com.regletas.dominio.Regleta;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaMedicion;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class OrdenarLongitudes extends RetoBase<RespuestaMedicion> {

    private final List<Fila> filas;
    private final MaterialReto material;

    public OrdenarLongitudes(String id, NivelReto nivel, int cuantas) {
        super(id, "De la más corta a la más larga",
                "Pon UNA regleta en cada fila (1, 2 y 3), desde el borde izquierdo, de la más corta a la más larga.",
                nivel, CategoriaActividad.COMPARAR_MEDIDAS, RespuestaMedicion.class, List.of("Compara dónde termina cada regleta."));
        List<Fila> f = new ArrayList<>();
        for (int i = 0; i < cuantas; i++) f.add(Fila.de(i).cantidad(1));
        this.filas = List.copyOf(f);
        this.material = MaterialReto.lienzo().filasMarcadas(filas.stream().map(Fila::fila).toList()).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaMedicion r) {
        Optional<Retroalimentacion> f = Fila.revisarTodas(filas, r.composicion(), Composicion.vacia());
        if (f.isPresent()) return f.get();
        List<Regleta> rs = filas.stream().map(x -> x.regletasEn(r.composicion()).get(0)).toList();
        for (int i = 1; i < rs.size(); i++) {
            if (rs.get(i).longitud() <= rs.get(i - 1).longitud()) {
                Set<String> ids = Set.of(rs.get(i).id(), rs.get(i - 1).id());
                return Retroalimentacion.casi(rs.get(i).longitud() == rs.get(i - 1).longitud()
                        ? "Las filas " + i + " y " + (i + 1) + " miden igual. Cada una debe ser más larga que la anterior."
                        : "La fila " + (i + 1) + " es más corta que la fila " + i + ". Ordénalas de la más corta a la más larga.", null, ids);
            }
        }
        return Retroalimentacion.creacion(rs.stream().map(x -> String.valueOf(x.longitud())).collect(Collectors.joining(" < "))
                + ": ¡Tus regletas van de la más corta a la más larga!");
    }
}
