package com.regletas.modulo.medicion;

import com.regletas.dominio.Composicion;
import com.regletas.dominio.Orientacion;
import com.regletas.dominio.Regleta;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaMedicion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class TrenesIguales extends RetoBase<RespuestaMedicion> {

    private final int total, cuantos, minimoRegletas;
    private final MaterialReto material;

    public TrenesIguales(String id, String titulo, NivelReto nivel, CategoriaActividad cat, int total, int cuantos, int minimoRegletas) {
        super(id, titulo, "Construye " + cuantos + " trenes diferentes, de " + minimoRegletas + " o más regletas, que midan "
                + total + " unidades. Uno por fila.", nivel, cat, RespuestaMedicion.class, List.of("Usa colores distintos en cada tren."));
        this.total = total; this.cuantos = cuantos; this.minimoRegletas = minimoRegletas;
        this.material = MaterialReto.lienzo().cantidadEsperada(cuantos).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaMedicion r) {
        Composicion c = r.composicion();
        if (c.estaVacia()) return Retroalimentacion.otraVez("Arrastra regletas al tablero para armar tu primer tren.", null);
        Set<String> ve = c.piezas().stream().filter(p -> p.longitud() > 1 && p.orientacion() == Orientacion.VERTICAL)
                .map(Regleta::id).collect(Collectors.toSet());
        if (!ve.isEmpty()) return Retroalimentacion.casi("Los trenes van en Hz (horizontal). Haz clic en las regletas que parpadean para girarlas.", null, ve);
        Map<Integer, List<Regleta>> porFila = new TreeMap<>();
        c.piezas().forEach(p -> porFila.computeIfAbsent(p.origen().fila(), k -> new ArrayList<>()).add(p));
        Map<String, Set<String>> vistos = new HashMap<>();
        for (List<Regleta> tren : porFila.values()) {
            tren.sort(Comparator.comparingInt(p -> p.origen().columna()));
            Set<String> ids = tren.stream().map(Regleta::id).collect(Collectors.toSet());
            for (int i = 1; i < tren.size(); i++) {
                if (tren.get(i).origen().columna() != tren.get(i - 1).origen().columna() + tren.get(i - 1).longitud()) {
                    return Retroalimentacion.casi("Las regletas de un tren van pegaditas, sin espacios.", null, ids);
                }
            }
            int medida = tren.stream().mapToInt(Regleta::longitud).sum();
            if (medida != total) {
                return Retroalimentacion.casi("Este tren mide " + medida + " unidades. Tiene que medir " + total + ".",
                        medida < total ? "Le faltan " + (total - medida) + "." : "Le sobran " + (medida - total) + ".", ids);
            }
            if (tren.size() < minimoRegletas) return Retroalimentacion.casi("Un tren de una sola regleta no vale: usa al menos " + minimoRegletas + ".", null, ids);
            String clave = tren.stream().map(Regleta::longitud).sorted().map(String::valueOf).collect(Collectors.joining("+"));
            if (vistos.containsKey(clave)) {
                Set<String> ambos = new java.util.HashSet<>(ids); ambos.addAll(vistos.get(clave));
                return Retroalimentacion.casi("Dos trenes usan las mismas regletas. ¡Busca otra combinación!",
                        "3 + 4 y 4 + 3 usan las mismas regletas: cuentan como uno solo.", ambos);
            }
            vistos.put(clave, ids);
        }
        if (vistos.size() < cuantos) return Retroalimentacion.casi("¡Vas muy bien! Llevas " + vistos.size() + " de " + cuantos + " trenes diferentes.", null, Set.of());
        return Retroalimentacion.creacion("¡" + cuantos + " trenes diferentes con la misma medida: " + total + " unidades!");
    }
}
