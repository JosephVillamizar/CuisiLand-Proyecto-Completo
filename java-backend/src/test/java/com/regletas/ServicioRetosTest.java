package com.regletas;

import com.regletas.modulo.familiarizacion.ModuloFamiliarizacion;
import com.regletas.modulo.medicion.ModuloMedicion;
import com.regletas.modulo.relaciones.ModuloRelaciones;
import com.regletas.motor.ServicioRetos;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class ServicioRetosTest {

    @Test
    void indexaLosRetosDeLosTresModulos() {
        ServicioRetos servicio = new ServicioRetos(List.of(
                new ModuloFamiliarizacion(), new ModuloMedicion(), new ModuloRelaciones()));
        assertEquals(3, servicio.modulos().size());
        assertTrue(servicio.buscar("rel-dm-exp-1").isPresent());
        assertTrue(servicio.buscar("no-existe").isEmpty());
    }

    @Test
    void rechazaRetosConElMismoId() {
        assertThrows(IllegalStateException.class, () -> new ServicioRetos(
                List.of(new ModuloFamiliarizacion(), new ModuloFamiliarizacion())));
    }

    @Test
    void responderUnRetoInexistenteLanzaExcepcion() {
        ServicioRetos servicio = new ServicioRetos(List.of(new ModuloRelaciones()));
        assertThrows(NoSuchElementException.class, () -> servicio.responder("est-1", "no-existe", null));
    }
}
