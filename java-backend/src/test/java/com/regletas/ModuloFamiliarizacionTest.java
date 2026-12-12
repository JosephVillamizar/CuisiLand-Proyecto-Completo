package com.regletas;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Composicion;
import com.regletas.dominio.EjeSimetria;
import com.regletas.dominio.Regleta;
import com.regletas.dominio.Secuencia;
import com.regletas.modulo.familiarizacion.Figuras;
import com.regletas.modulo.familiarizacion.ModuloFamiliarizacion;
import com.regletas.modulo.familiarizacion.patrones.ContinuarSecuencia;
import com.regletas.modulo.familiarizacion.patrones.CorregirErrorSecuencia;
import com.regletas.modulo.familiarizacion.simetria.ColocarSimetrico;
import com.regletas.motor.ServicioRetos;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.Retroalimentacion.Resultado;
import com.regletas.reto.respuesta.RespuestaColor;
import com.regletas.reto.respuesta.RespuestaComposicion;
import com.regletas.reto.respuesta.RespuestaSecuencia;
import com.regletas.reto.respuesta.RespuestaVariasComposiciones;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.regletas.dominio.ColorRegleta.*;
import static org.junit.jupiter.api.Assertions.*;

class ModuloFamiliarizacionTest {

    private final ModuloFamiliarizacion modulo = new ModuloFamiliarizacion();

    @Test
    void cadaCasillaDeLaMatrizTieneAlMenosTresRetos() {
        for (CategoriaActividad c : modulo.categorias()) {
            for (NivelReto n : NivelReto.values()) {
                int total = modulo.retos(c, n).size();
                assertTrue(total >= NivelReto.MINIMO_RETOS_POR_CASILLA, c + "/" + n + " tiene solo " + total);
            }
        }
    }

    @Test
    void losIdsSonUnicos() {
        Set<String> ids = new HashSet<>();
        modulo.retos().forEach(r -> assertTrue(ids.add(r.id()), "Repetido: " + r.id()));
    }

    @Test
    void continuarSecuenciaDeDosColores() {
        var reto = (ContinuarSecuencia) modulo.buscar("fam-pa-exp-1").orElseThrow();
        assertEquals(Resultado.LOGRADO, reto.evaluar(RespuestaSecuencia.de(Secuencia.de(ROJA, AMARILLA))).resultado());
        Retroalimentacion mal = reto.evaluar(RespuestaSecuencia.de(Secuencia.de(AMARILLA, AMARILLA)));
        assertEquals(Resultado.CASI, mal.resultado());
        assertTrue(mal.resaltar().contains("pos-6"));
    }

    @Test
    void reproducirModeloAceptaLaFiguraEnOtraPosicion() {
        @SuppressWarnings("unchecked")
        var reto = (Reto<RespuestaComposicion>) modulo.buscar("fam-cc-con-3").orElseThrow();
        Composicion copia = Figuras.escalera().desplazada(5, 7);
        assertEquals(Resultado.LOGRADO, reto.evaluar(RespuestaComposicion.de(copia)).resultado());
        Composicion incompleta = copia.quitar(copia.piezas().get(0).id());
        assertEquals(Resultado.CASI, reto.evaluar(RespuestaComposicion.de(incompleta)).resultado());
    }

    @Test
    void simetriaDetectaCopiaSinReflejar() {
        EjeSimetria eje = EjeSimetria.vertical(10);
        Composicion mitad = Figuras.mitadEscalonada();
        var reto = new ColocarSimetrico("t", "t", NivelReto.EXPLORADOR, eje, mitad, true);
        assertEquals(Resultado.LOGRADO, reto.evaluar(RespuestaComposicion.de(mitad.reflejada(eje))).resultado());
        Composicion trasladada = mitad.desplazada(0, 6);
        Retroalimentacion r = reto.evaluar(RespuestaComposicion.de(trasladada));
        assertEquals(Resultado.CASI, r.resultado());
        assertTrue(r.mensaje().contains("al revés"), r.mensaje());
    }

    @Test
    void figuraSimetricaCompletaEsSimetrica() {
        EjeSimetria eje = EjeSimetria.vertical(10);
        Composicion m = Figuras.mitadMariposa();
        assertTrue(m.unir(m.reflejada(eje)).esSimetrica(eje));
        assertFalse(m.esSimetrica(eje));

        assertTrue(Composicion.de(Regleta.horizontal(NARANJA, 0, 5)).esSimetrica(eje));
    }

    @Test
    void inferirPatronConUnError() {
        Secuencia s = Secuencia.repetir(List.of(ROJA, AZUL), 8).conCambios(java.util.Map.of(5, ROJA));
        var inf = s.inferirPatron(1).orElseThrow();
        assertEquals(List.of(ROJA, AZUL), inf.nucleo());
        assertEquals(List.of(5), inf.posicionesConError());
    }

    @Test
    void creadorEscondeErrorYGeneraRetoParaCompanero() {
        ServicioRetos servicio = new ServicioRetos(List.of(modulo));
        servicio.progreso("ana").desbloquearTodo();
        Secuencia conError = Secuencia.repetir(List.of(VERDE_CLARO, ROSADA, ROSADA), 9)
                .conCambios(java.util.Map.of(4, VERDE_CLARO));
        Retroalimentacion r = servicio.responder("ana", "fam-pa-cre-4", RespuestaSecuencia.de(conError));
        assertEquals(Resultado.CREACION_GUARDADA, r.resultado());
        assertNotNull(r.retoGeneradoId());

        var retoDeAna = (CorregirErrorSecuencia) servicio.buscar(r.retoGeneradoId()).orElseThrow();
        Secuencia corregida = Secuencia.repetir(List.of(VERDE_CLARO, ROSADA, ROSADA), 9);
        assertEquals(Resultado.LOGRADO,
                servicio.responder("luis", retoDeAna.id(), RespuestaSecuencia.de(corregida)).resultado());
    }

    @Test
    void nivelesSeDesbloqueanConDosLogrosYLasEstrellasBajanConLosIntentos() {
        ServicioRetos servicio = new ServicioRetos(List.of(modulo));

        Retroalimentacion bloqueado = servicio.responder("eva", "fam-pa-con-1", RespuestaSecuencia.de(Secuencia.de(ROJA)));
        assertTrue(bloqueado.mensaje().contains("candado"));

        assertEquals(Resultado.OTRA_VEZ, servicio.responder("eva", "fam-pa-exp-4", new RespuestaColor(AMARILLA)).resultado());
        Retroalimentacion ok = servicio.responder("eva", "fam-pa-exp-4", new RespuestaColor(ROJA));
        assertEquals(2, ok.estrellas());

        servicio.responder("eva", "fam-pa-exp-1", RespuestaSecuencia.de(Secuencia.de(ROJA, AMARILLA)));
        servicio.responder("eva", "fam-pa-exp-5", new RespuestaColor(AMARILLA));
        assertEquals(NivelReto.CONSTRUCTOR, servicio.progreso("eva").nivelMaximo(CategoriaActividad.PATRONES));
        assertEquals(NivelReto.EXPLORADOR, servicio.progreso("eva").nivelMaximo(CategoriaActividad.SIMETRIA));
    }

    @Test
    void variasFormasDelNumeroDiez() {
        @SuppressWarnings("unchecked")
        var reto = (Reto<RespuestaVariasComposiciones>) modulo.buscar("fam-cc-exp-4").orElseThrow();
        Composicion a = Composicion.de(Regleta.horizontal(AMARILLA, 0, 0), Regleta.horizontal(AMARILLA, 0, 5));
        Composicion b = Composicion.de(Regleta.horizontal(NEGRA, 0, 0), Regleta.horizontal(VERDE_CLARO, 0, 7));
        Composicion c = Composicion.de(Regleta.horizontal(NARANJA, 2, 3));
        assertEquals(Resultado.LOGRADO, reto.evaluar(new RespuestaVariasComposiciones(List.of(a, b, c))).resultado());
        Composicion conHueco = Composicion.de(Regleta.horizontal(AMARILLA, 0, 0), Regleta.horizontal(AMARILLA, 0, 6));
        assertEquals(Resultado.CASI, reto.evaluar(new RespuestaVariasComposiciones(List.of(a, conHueco, c))).resultado());
    }

    @Test
    void todasLasRegletasTienenLongitudDeUnoADiez() {
        for (int i = 1; i <= 10; i++) assertEquals(i, ColorRegleta.deLongitud(i).longitud());
    }
}
