package com.regletas.dominio;

public enum Complejidad {
    BASICA("Básica", "5 y 6 años", 1, 1.5, 1, true, 2),
    INTERMEDIA("Intermedia", "7 y 8 años", 2, 1.0, 2, false, 1),
    AVANZADA("Avanzada", "9 años", 3, 0.75, 2, false, 1),
    MAESTRA("Maestra", "10 años", 3, 0.6, 3, false, 1);

    private final String nombre, edades;
    private final int nivelesAbiertos, pistaTras, toleranciaEstimar;
    private final double factorTiempo;
    private final boolean guiasSimetria;

    Complejidad(String nombre, String edades, int nivelesAbiertos, double factorTiempo, int pistaTras,
                boolean guiasSimetria, int toleranciaEstimar) {
        this.nombre = nombre; this.edades = edades; this.nivelesAbiertos = nivelesAbiertos;
        this.factorTiempo = factorTiempo; this.pistaTras = pistaTras;
        this.guiasSimetria = guiasSimetria; this.toleranciaEstimar = toleranciaEstimar;
    }

    public static Complejidad deEdad(Integer anios) {
        if (anios == null || anios <= 6) return BASICA;
        if (anios <= 8) return INTERMEDIA;
        return anios == 9 ? AVANZADA : MAESTRA;
    }

    public String nombre() { return nombre; }
    public String edades() { return edades; }
    public int nivelesAbiertos() { return nivelesAbiertos; }
    public double factorTiempo() { return factorTiempo; }
    public int pistaTras() { return pistaTras; }
    public boolean guiasSimetria() { return guiasSimetria; }
    public int toleranciaEstimar() { return toleranciaEstimar; }

    public int segundosObservacion(int base) { return (int) Math.round(base * factorTiempo); }

    public int estrellasEstimacion(int estimado, int real) {
        int d = Math.abs(estimado - real);
        return d <= toleranciaEstimar ? 3 : d <= toleranciaEstimar * 2 + 1 ? 2 : 1;
    }
}
