package com.regletas.reto;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Composicion;
import com.regletas.dominio.EjeSimetria;
import com.regletas.dominio.Secuencia;
import com.regletas.dominio.linea.Tramo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public record MaterialReto(int filas, int columnas, Set<ColorRegleta> paleta,
                           Composicion modelo, Composicion modificada, Integer segundosObservacion,
                           Secuencia secuencia, List<ColorRegleta> secuenciaConHuecos,
                           EjeSimetria eje, Composicion guia,
                           List<String> condiciones, List<String> opciones, Integer cantidadEsperada,
                           List<ObjetoMedible> objetos, List<Integer> filasMarcadas, String pregunta,
                           boolean tableroDeLineas, List<Tramo> tramosFijos, List<int[]> estrellas) {

    public static final int FILAS_LIENZO = 12;
    public static final int COLUMNAS_LIENZO = 20;

    public record ObjetoMedible(String tipo, String nombre, int fila, int columna, int longitud) {}

    public static Builder lienzo() { return new Builder(); }

    public static final class Builder {
        private int filas = FILAS_LIENZO, columnas = COLUMNAS_LIENZO;
        private Set<ColorRegleta> paleta = EnumSet.allOf(ColorRegleta.class);
        private Composicion modelo, modificada, guia;
        private Integer segundos, cantidad;
        private Secuencia secuencia;
        private List<ColorRegleta> conHuecos;
        private EjeSimetria eje;
        private List<String> condiciones = List.of(), opciones = List.of();
        private List<ObjetoMedible> objetos = List.of();
        private List<Integer> filasMarcadas = List.of();
        private String pregunta;
        private boolean lineas;
        private List<Tramo> tramosFijos = List.of();
        private List<int[]> estrellas = List.of();

        public Builder tamano(int filas, int columnas) { this.filas = filas; this.columnas = columnas; return this; }
        public Builder paleta(Set<ColorRegleta> p) { this.paleta = EnumSet.copyOf(p); return this; }
        public Builder modelo(Composicion c) { this.modelo = c; return this; }
        public Builder modificada(Composicion c) { this.modificada = c; return this; }
        public Builder segundosObservacion(int s) { this.segundos = s; return this; }
        public Builder secuencia(Secuencia s) { this.secuencia = s; return this; }
        public Builder secuenciaConHuecos(List<ColorRegleta> s) {
            this.conHuecos = Collections.unmodifiableList(new ArrayList<>(s));
            return this;
        }
        public Builder eje(EjeSimetria e) {
            this.eje = e;
            if (e != null && e.tipo() == EjeSimetria.Tipo.DIAGONAL) { filas = 12; columnas = 12; }
            return this;
        }
        public Builder guia(Composicion g) { this.guia = g; return this; }
        public Builder condiciones(List<String> c) { this.condiciones = List.copyOf(c); return this; }
        public Builder opciones(List<String> o) { this.opciones = List.copyOf(o); return this; }
        public Builder cantidadEsperada(int n) { this.cantidad = n; return this; }
        public Builder objetos(List<ObjetoMedible> o) { this.objetos = List.copyOf(o); return this; }
        public Builder filasMarcadas(List<Integer> f) { this.filasMarcadas = List.copyOf(f); return this; }
        public Builder pregunta(String p) { this.pregunta = p; return this; }
        public Builder tableroDeLineas(List<Tramo> fijos, List<int[]> estrellas) {
            this.lineas = true; this.tramosFijos = List.copyOf(fijos); this.estrellas = List.copyOf(estrellas); return this;
        }

        public MaterialReto build() {
            return new MaterialReto(filas, columnas, paleta, modelo, modificada, segundos,
                    secuencia, conHuecos, eje, guia, condiciones, opciones, cantidad,
                    objetos, filasMarcadas, pregunta, lineas, tramosFijos, estrellas);
        }
    }
}
