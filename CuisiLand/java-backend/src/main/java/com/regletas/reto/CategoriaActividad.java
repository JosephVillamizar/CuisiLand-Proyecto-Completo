package com.regletas.reto;

import java.util.Arrays;
import java.util.List;

public enum CategoriaActividad {
    CONSTRUCCIONES_CREATIVAS("familiarizacion", "Construcciones Creativas", "Construir, nombrar y combinar"),
    PATRONES("familiarizacion", "Patrones", "Descubrir lo que se repite"),
    MEMORIA_VISUAL("familiarizacion", "Memoria Visual", "Observar y recordar"),
    SIMETRIA("familiarizacion", "Simetría", "Espejos vertical, horizontal y diagonal"),
    RELACIONES_ESPACIALES("familiarizacion", "Relaciones espaciales", "Izquierda, derecha, arriba, abajo, dentro y fuera"),

    MEDIR_OBJETOS("medicion", "Medir objetos", "¿Cuántas unidades mide?"),
    COMPARAR_MEDIDAS("medicion", "Comparar medidas", "Más largo, más corto o igual"),
    ESTIMAR_MEDIDAS("medicion", "Estimar medidas", "Primero adivino, después mido"),
    DISTANCIA_LONGITUD("medicion", "Distancia y longitud", "¿Qué tan lejos está?"),
    LINEAS_POLIGONALES("medicion", "Líneas poligonales", "Líneas abiertas, cerradas y constelaciones"),
    POLIGONOS_PERIMETRO("medicion", "Polígonos y perímetro", "El contorno de una figura"),

    DOBLE_Y_MITAD("relaciones", "Doble y mitad", "Relaciones 2 a 1 y 1 a 2"),
    COMPONER_DESCOMPONER("relaciones", "Componer y descomponer", "Formar un número de muchas maneras", true),
    EQUIVALENCIAS("relaciones", "Equivalencias", "Trenes distintos que valen lo mismo", true),
    ESTIMAR_CALCULOS("relaciones", "Estimar cálculos", "Calcular a ojo antes de sumar", true);

    private final String modulo;
    private final String nombre;
    private final String descripcion;
    private final boolean bloqueada;

    CategoriaActividad(String modulo, String nombre, String descripcion) {
        this(modulo, nombre, descripcion, false);
    }

    CategoriaActividad(String modulo, String nombre, String descripcion, boolean bloqueada) {
        this.modulo = modulo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.bloqueada = bloqueada;
    }

    public String modulo() { return modulo; }
    public String nombre() { return nombre; }
    public String descripcion() { return descripcion; }
    public boolean bloqueada() { return bloqueada; }

    public static List<CategoriaActividad> delModulo(String moduloId) {
        return Arrays.stream(values()).filter(c -> c.modulo.equals(moduloId)).toList();
    }
}
