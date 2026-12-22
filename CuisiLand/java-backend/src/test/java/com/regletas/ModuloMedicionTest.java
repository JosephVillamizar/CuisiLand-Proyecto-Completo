package com.regletas;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Complejidad;
import com.regletas.dominio.Composicion;
import com.regletas.dominio.EjeSimetria;
import com.regletas.dominio.Regleta;
import com.regletas.dominio.linea.AnalizadorLineas;
import com.regletas.dominio.linea.FiguraLinea;
import com.regletas.dominio.linea.Tramo;
import com.regletas.modulo.familiarizacion.Figuras;
import com.regletas.modulo.familiarizacion.ModuloFamiliarizacion;
import com.regletas.modulo.familiarizacion.relaciones.UbicarEnElEspacio;
import com.regletas.modulo.familiarizacion.simetria.ColocarSimetrico;
import com.regletas.modulo.medicion.EstimarYMedir;
import com.regletas.modulo.medicion.ModuloMedicion;
import com.regletas.motor.ServicioRetos;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.Retroalimentacion.Resultado;
import com.regletas.reto.respuesta.RespuestaComposicion;
import com.regletas.reto.respuesta.RespuestaLineas;
import com.regletas.reto.respuesta.RespuestaMedicion;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.regletas.dominio.ColorRegleta.*;
import static org.junit.jupiter.api.Assertions.*;

class ModuloMedicionTest {

    private final ModuloMedicion medicion = new ModuloMedicion();

    @SuppressWarnings("unchecked")
    private <T> T reto(String id) { return (T) medicion.buscar(id).orElseThrow(() -> new AssertionError("No existe " + id)); }

    private static Composicion tren(int fila, int columna, int... largos) {
        Composicion c = Composicion.vacia();
        for (int l : largos) { c = c.agregar(Regleta.horizontal(ColorRegleta.deLongitud(l), fila, columna)); columna += l; }
        return c;
    }

    @Test
    void medicionTiene54RetosY3PorCasilla() {
        assertEquals(54, medicion.retos().size());
        assertEquals(6, medicion.categorias().size());
        for (CategoriaActividad c : medicion.categorias())
            for (NivelReto n : NivelReto.values()) assertEquals(3, medicion.retos(c, n).size(), c + "/" + n);
        Set<String> ids = new HashSet<>();
        medicion.retos().forEach(r -> assertTrue(ids.add(r.id()), r.id()));
    }

    @Test
    void medirElLapizConBlancas() {
        Reto<RespuestaMedicion> r = reto("med-mo-exp-1");
        Composicion seisBlancas = tren(1, 0, 1, 1, 1, 1, 1, 1);
        assertEquals(Resultado.LOGRADO, r.evaluar(RespuestaMedicion.de(seisBlancas, 6)).resultado());
        assertEquals(Resultado.OTRA_VEZ, r.evaluar(RespuestaMedicion.de(seisBlancas, 7)).resultado());
        Retroalimentacion conRoja = r.evaluar(RespuestaMedicion.de(tren(1, 0, 2, 1, 1, 1, 1), 6));
        assertTrue(conRoja.mensaje().contains("solo regletas blancas"), conRoja.mensaje());
        Retroalimentacion corto = r.evaluar(RespuestaMedicion.de(tren(1, 0, 1, 1, 1), 3));
        assertTrue(corto.mensaje().contains("miden 3 unidades"), corto.mensaje());
    }

    @Test
    void distanciaEmpiezaJustoDespuesDelNino() {
        Reto<RespuestaMedicion> r = reto("med-dl-exp-1");
        assertEquals(Resultado.LOGRADO, r.evaluar(RespuestaMedicion.de(tren(2, 1, 6), 6)).resultado());
        Retroalimentacion mal = r.evaluar(RespuestaMedicion.de(tren(2, 0, 6), 6));
        assertTrue(mal.mensaje().contains("después del niño"), mal.mensaje());
    }

    @Test
    void elegirUnidadDiceCuantasRegletas() {
        Reto<RespuestaMedicion> r = reto("med-mo-cre-3");
        Retroalimentacion ok = r.evaluar(RespuestaMedicion.de(tren(1, 0, 6, 6), null));
        assertEquals(Resultado.CREACION_GUARDADA, ok.resultado());
        assertTrue(ok.mensaje().contains("2 verdes oscuras"), ok.mensaje());
    }

    @Test
    void ordenarDeLaMasCortaALaMasLarga() {
        Reto<RespuestaMedicion> r = reto("med-cm-cre-1");
        Composicion bien = tren(0, 0, 2).unir(tren(1, 0, 5)).unir(tren(2, 0, 9));
        assertEquals(Resultado.CREACION_GUARDADA, r.evaluar(RespuestaMedicion.de(bien, null)).resultado());
        Composicion mal = tren(0, 0, 5).unir(tren(1, 0, 2)).unir(tren(2, 0, 9));
        assertEquals(Resultado.CASI, r.evaluar(RespuestaMedicion.de(mal, null)).resultado());
    }

    @Test
    void estimarDaEstrellasSegunLaEdad() {
        EstimarYMedir r = reto("med-es-con-1");
        RespuestaMedicion cerca = new RespuestaMedicion(tren(1, 0, 10, 2), 12, Set.of(), 14);
        assertEquals(3, r.evaluar(cerca, Complejidad.BASICA).estrellas());
        assertEquals(2, r.evaluar(cerca, Complejidad.AVANZADA).estrellas());
        RespuestaMedicion sinEstimar = new RespuestaMedicion(tren(1, 0, 10, 2), 12, Set.of(), null);
        assertEquals(Resultado.CASI, r.evaluar(sinEstimar, Complejidad.BASICA).resultado());
    }

    @Test
    void analizadorDistingueAbiertaCerradaYConRamas() {
        FiguraLinea abierta = AnalizadorLineas.analizar(List.of(Tramo.hz(NARANJA, 2, 2), Tramo.ve(AMARILLA, 12, 2), Tramo.hz(ROJA, 12, 7))).get(0);
        assertTrue(abierta.abierta());
        assertEquals(17, abierta.longitud());
        assertEquals(3, abierta.segmentos());
        FiguraLinea cuadrado = AnalizadorLineas.analizar(List.of(Tramo.hz(ROSADA, 0, 0), Tramo.ve(ROSADA, 4, 0), Tramo.hz(ROSADA, 0, 4), Tramo.ve(ROSADA, 0, 0))).get(0);
        assertTrue(cuadrado.esCuadrado());
        assertEquals(16, cuadrado.longitud());
        assertEquals(4, cuadrado.esquinas());
        FiguraLinea cruz = AnalizadorLineas.analizar(List.of(Tramo.hz(ROSADA, 0, 2), Tramo.ve(ROSADA, 2, 0))).get(0);
        assertTrue(cruz.conRamas());
    }

    @Test
    void poligonoDe12YConstelacion() {
        Reto<RespuestaLineas> p12 = reto("med-pp-con-1");
        List<Tramo> cuadrado3 = List.of(Tramo.hz(VERDE_CLARO, 2, 2), Tramo.ve(VERDE_CLARO, 5, 2), Tramo.hz(VERDE_CLARO, 2, 5), Tramo.ve(VERDE_CLARO, 2, 2));
        assertEquals(Resultado.LOGRADO, p12.evaluar(new RespuestaLineas(cuadrado3, null, null)).resultado());
        Retroalimentacion abierta = p12.evaluar(new RespuestaLineas(cuadrado3.subList(0, 3), null, null));
        assertTrue(abierta.mensaje().contains("abierta"), abierta.mensaje());

        Reto<RespuestaLineas> estrellas = reto("med-lp-exp-3");
        List<Tramo> bien = List.of(Tramo.hz(AMARILLA, 2, 3), Tramo.ve(AMARILLA, 7, 3));
        assertEquals(Resultado.LOGRADO, estrellas.evaluar(new RespuestaLineas(bien, 10, null)).resultado());
        assertEquals(Resultado.CASI, estrellas.evaluar(new RespuestaLineas(List.of(Tramo.hz(AMARILLA, 2, 3)), 10, null)).resultado());
    }

    @Test
    void dosRectangulosDistintosDe20() {
        Reto<RespuestaLineas> r = reto("med-pp-cre-1");
        List<Tramo> a = List.of(Tramo.hz(VERDE_OSCURO, 1, 1), Tramo.ve(ROSADA, 7, 1), Tramo.hz(VERDE_OSCURO, 1, 5), Tramo.ve(ROSADA, 1, 1));
        List<Tramo> b = List.of(Tramo.hz(NEGRA, 10, 1), Tramo.ve(VERDE_CLARO, 17, 1), Tramo.hz(NEGRA, 10, 4), Tramo.ve(VERDE_CLARO, 10, 1));
        List<Tramo> ambos = new java.util.ArrayList<>(a); ambos.addAll(b);
        assertEquals(Resultado.CREACION_GUARDADA, r.evaluar(new RespuestaLineas(ambos, null, null)).resultado());
        List<Tramo> copia = List.of(Tramo.hz(VERDE_OSCURO, 10, 1), Tramo.ve(ROSADA, 16, 1), Tramo.hz(VERDE_OSCURO, 10, 5), Tramo.ve(ROSADA, 10, 1));
        List<Tramo> iguales = new java.util.ArrayList<>(a); iguales.addAll(copia);
        assertTrue(r.evaluar(new RespuestaLineas(iguales, null, null)).mensaje().contains("iguales"));
    }

    @Test
    void ejesHorizontalYDiagonal() {
        EjeSimetria h = EjeSimetria.horizontal(6), d = EjeSimetria.diagonal();
        Regleta nube = Regleta.horizontal(AZUL, 2, 4);
        assertEquals(9, nube.reflejada(h).origen().fila());
        Regleta enDiagonal = Regleta.horizontal(AMARILLA, 0, 2).reflejada(d);
        assertEquals(com.regletas.dominio.Orientacion.VERTICAL, enDiagonal.orientacion());
        assertEquals(2, enDiagonal.origen().fila());
        assertEquals(0, enDiagonal.origen().columna());
        Composicion escalera = Figuras.escaleraDiagonal();
        var reto = new ColocarSimetrico("t", "t", NivelReto.CREADOR, d, escalera, false);
        assertEquals(Resultado.LOGRADO, reto.evaluar(RespuestaComposicion.de(escalera.reflejada(d))).resultado());
        assertTrue(escalera.unir(escalera.reflejada(d)).esSimetrica(d));
    }

    @Test
    void relacionesEspacialesDentroYFuera() {
        @SuppressWarnings("unchecked")
        var r = (Reto<RespuestaMedicion>) new ModuloFamiliarizacion().buscar("fam-er-con-1").orElseThrow();
        Composicion bien = Composicion.de(Regleta.horizontal(ROJA, 5, 10), Regleta.horizontal(AMARILLA, 0, 0));
        assertEquals(Resultado.LOGRADO, r.evaluar(RespuestaMedicion.de(bien, null)).resultado());
        Composicion rojaFuera = Composicion.de(Regleta.horizontal(ROJA, 0, 10), Regleta.horizontal(AMARILLA, 0, 0));
        Retroalimentacion m = r.evaluar(RespuestaMedicion.de(rojaFuera, null));
        assertTrue(m.mensaje().contains("dentro del corral"), m.mensaje());
    }

    @Test
    void relacionRespectoAUnaRegletaDelNino() {
        @SuppressWarnings("unchecked")
        var r = (Reto<RespuestaMedicion>) new ModuloFamiliarizacion().buscar("fam-er-cre-2").orElseThrow();
        Composicion c = Composicion.de(Regleta.horizontal(AZUL, 5, 6), Regleta.horizontal(ROJA, 5, 2),
                Regleta.horizontal(AMARILLA, 2, 7), Regleta.horizontal(VERDE_CLARO, 8, 7));
        assertEquals(Resultado.CREACION_GUARDADA, r.evaluar(RespuestaMedicion.de(c, null)).resultado());
        assertTrue(r instanceof UbicarEnElEspacio);
    }

    @Test
    void laEdadAbreNivelesYCambiaLasPistas() {
        ServicioRetos s = new ServicioRetos(List.of(new ModuloFamiliarizacion(), medicion));
        assertEquals(NivelReto.EXPLORADOR, s.progreso("sofi").nivelMaximo(CategoriaActividad.MEDIR_OBJETOS));
        s.progreso("sofi").cambiarEdad(8);
        assertEquals(NivelReto.CONSTRUCTOR, s.progreso("sofi").nivelMaximo(CategoriaActividad.MEDIR_OBJETOS));
        s.progreso("tomas").cambiarEdad(10);
        assertEquals(NivelReto.CREADOR, s.progreso("tomas").nivelMaximo(CategoriaActividad.POLIGONOS_PERIMETRO));
        assertThrows(IllegalArgumentException.class, () -> s.progreso("x").cambiarEdad(12));

        s.progreso("ana").cambiarEdad(5);
        s.progreso("leo").cambiarEdad(9);
        RespuestaMedicion vacia = RespuestaMedicion.de(Composicion.vacia(), null);
        assertNotNull(s.responder("ana", "med-mo-exp-2", vacia).pista());
        assertNull(s.responder("leo", "med-mo-exp-2", vacia).pista());
        assertNotNull(s.responder("leo", "med-mo-exp-2", vacia).pista());
    }

    @Test
    void cadaPersonajeTraeSuComplejidad() {
        ServicioRetos s = new ServicioRetos(List.of(new ModuloFamiliarizacion(), medicion));
        s.progreso("eva").elegirPersonaje(com.regletas.dominio.Personaje.PIRATA);
        assertEquals(Complejidad.INTERMEDIA, s.progreso("eva").complejidad());
        s.progreso("eva").elegirPersonaje(com.regletas.dominio.Personaje.MAGO);
        assertEquals(Complejidad.MAESTRA, s.progreso("eva").complejidad());
        assertEquals(3, Complejidad.MAESTRA.pistaTras());
        assertEquals(com.regletas.dominio.Personaje.CABALLERO, com.regletas.dominio.Personaje.deEdad(9));
    }

    @Test
    void complejidadPorEdad() {
        assertEquals(Complejidad.BASICA, Complejidad.deEdad(5));
        assertEquals(Complejidad.BASICA, Complejidad.deEdad(6));
        assertEquals(Complejidad.INTERMEDIA, Complejidad.deEdad(7));
        assertEquals(Complejidad.AVANZADA, Complejidad.deEdad(9));
        assertEquals(Complejidad.MAESTRA, Complejidad.deEdad(10));
        assertEquals(15, Complejidad.BASICA.segundosObservacion(10));
    }
}
