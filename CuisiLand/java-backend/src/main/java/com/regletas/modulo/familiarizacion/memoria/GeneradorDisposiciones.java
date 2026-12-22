package com.regletas.modulo.familiarizacion.memoria;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Composicion;
import com.regletas.dominio.Regleta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class GeneradorDisposiciones {

    private static final int COLUMNAS = 20;

    private GeneradorDisposiciones() {}

    public static Composicion aleatoria(int piezas, long semilla) {
        Random rnd = new Random(semilla);
        List<ColorRegleta> colores = new ArrayList<>(Arrays.asList(ColorRegleta.values()));
        Collections.shuffle(colores, rnd);
        List<Regleta> out = new ArrayList<>();
        for (int i = 0; i < piezas; i++) {
            ColorRegleta c = colores.get(i);
            out.add(Regleta.horizontal(c, i * 2, rnd.nextInt(COLUMNAS - c.longitud() + 1)));
        }
        return new Composicion(out);
    }

    public static Composicion moverPiezas(Composicion original, int cuantas, int distanciaMinima, long semilla) {
        Random rnd = new Random(semilla);
        List<Regleta> piezas = new ArrayList<>(original.piezas());
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < piezas.size(); i++) indices.add(i);
        Collections.shuffle(indices, rnd);
        for (int k = 0; k < cuantas; k++) {
            int idx = indices.get(k);
            Regleta p = piezas.get(idx);
            int max = COLUMNAS - p.longitud();
            List<Integer> destinos = new ArrayList<>();
            for (int col = 0; col <= max; col++) {
                if (Math.abs(col - p.origen().columna()) >= distanciaMinima) destinos.add(col);
            }
            if (destinos.isEmpty()) {
                for (int col = 0; col <= max; col++) if (col != p.origen().columna()) destinos.add(col);
            }
            int nuevaCol = destinos.get(rnd.nextInt(destinos.size()));
            piezas.set(idx, p.desplazada(0, nuevaCol - p.origen().columna()));
        }
        return new Composicion(piezas);
    }
}
