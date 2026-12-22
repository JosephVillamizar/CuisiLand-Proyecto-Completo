package com.regletas;

import com.regletas.dominio.ColorRegleta;
import com.regletas.dominio.Composicion;
import com.regletas.dominio.Regleta;
import com.regletas.modulo.relaciones.ModuloRelaciones;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.Retroalimentacion.Resultado;
import com.regletas.reto.respuesta.RespuestaMedicion;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ModuloRelacionesTest {

    private final ModuloRelaciones relaciones = new ModuloRelaciones();

    @SuppressWarnings("unchecked")
    private <T> T reto(String id) { return (T) relaciones.buscar(id).orElseThrow(() -> new AssertionError("No existe " + id)); }

    private static Composicion tren(Composicion c, int fila, int... largos) {
        int col = 0;
        for (int l : largos) { c = c.agregar(Regleta.horizontal(ColorRegleta.deLongitud(l), fila, col)); col += l; }
        return c;
    }

    private static Composicion tren(int fila, int... largos) { return tren(Composicion.vacia(), fila, largos); }

    @Test
    void relacionesTieneUnaActividadAbiertaConNueveRetos() {
        assertEquals(9, relaciones.retos().size());
        assertEquals(4, relaciones.categorias().size());
        List<CategoriaActividad> abiertas = relaciones.categorias().stream().filter(c -> !c.bloqueada()).toList();
        assertEquals(List.of(CategoriaActividad.DOBLE_Y_MITAD), abiertas);
        for (NivelReto n : NivelReto.values()) assertEquals(3, relaciones.retos(CategoriaActividad.DOBLE_Y_MITAD, n).size(), n.name());
        for (CategoriaActividad c : relaciones.categorias())
            if (c.bloqueada()) assertTrue(relaciones.retos().stream().noneMatch(r -> r.categoria() == c), c.name());
    }

    @Test
    void elDobleDeLaRoja() {
        Reto<RespuestaMedicion> r = reto("rel-dm-exp-1");
        Composicion bien = tren(tren(2, 2, 2), 4, 4);
        assertEquals(Resultado.LOGRADO, r.evaluar(new RespuestaMedicion(bien, null, Set.of("La rosada"), null)).resultado());
        assertEquals(Resultado.OTRA_VEZ, r.evaluar(new RespuestaMedicion(bien, null, Set.of("La amarilla"), null)).resultado());
        Retroalimentacion sinDoble = r.evaluar(new RespuestaMedicion(tren(2, 2, 2), null, Set.of("La rosada"), null));
        assertTrue(sinDoble.mensaje().contains("fila 5"), sinDoble.mensaje());
    }

    @Test
    void laMitadDeLaCafeUsaDosIguales() {
        Reto<RespuestaMedicion> r = reto("rel-dm-exp-2");
        assertEquals(Resultado.LOGRADO, r.evaluar(new RespuestaMedicion(tren(2, 4, 4), null, Set.of("La rosada"), null)).resultado());
        Retroalimentacion distintas = r.evaluar(new RespuestaMedicion(tren(2, 5, 3), null, Set.of("La rosada"), null));
        assertTrue(distintas.mensaje().contains("mismo color"), distintas.mensaje());
    }

    @Test
    void elEdificioDeLasMitades() {
        Reto<RespuestaMedicion> r = reto("rel-dm-cre-1");
        Composicion pisos = tren(tren(tren(8, 4), 7, 2), 6, 1);
        assertEquals(Resultado.LOGRADO, r.evaluar(RespuestaMedicion.de(pisos, 8)).resultado());
        assertEquals(Resultado.OTRA_VEZ, r.evaluar(RespuestaMedicion.de(pisos, 4)).resultado());
        Retroalimentacion mal = r.evaluar(RespuestaMedicion.de(tren(tren(tren(8, 3), 7, 2), 6, 1), 8));
        assertTrue(mal.mensaje().contains("fila 9"), mal.mensaje());
    }

    @Test
    void elDobleDelDobleNecesitaUnTren() {
        Reto<RespuestaMedicion> r = reto("rel-dm-cre-3");
        assertEquals(Resultado.LOGRADO, r.evaluar(RespuestaMedicion.de(tren(tren(2, 6), 4, 10, 2), 4)).resultado());
        assertEquals(Resultado.LOGRADO, r.evaluar(RespuestaMedicion.de(tren(tren(2, 6), 4, 6, 6), 4)).resultado());
        Retroalimentacion corto = r.evaluar(RespuestaMedicion.de(tren(tren(2, 6), 4, 10), 4));
        assertTrue((corto.pista() + " " + corto.mensaje()).contains("Le faltan 2"), corto.mensaje());
    }
}
