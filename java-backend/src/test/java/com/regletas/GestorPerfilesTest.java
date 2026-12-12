package com.regletas;

import com.regletas.perfil.Docente;
import com.regletas.perfil.Estudiante;
import com.regletas.perfil.GestorPerfiles;
import com.regletas.perfil.GestorPerfiles.Accion;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GestorPerfilesTest {

    @Test
    void guardaYCargaLosPerfilesEnUnArchivo() throws IOException {
        Path archivo = Files.createTempDirectory("perfiles").resolve("perfiles.txt");
        GestorPerfiles original = new GestorPerfiles();
        original.registrar(new Docente("doc-1", "Profe Ana"));
        original.registrar(new Estudiante("est-1", "Lucas", "mago", 10));
        original.registrar(new Estudiante("est-2", "Sofía", null, null));
        original.guardar(archivo);

        GestorPerfiles recuperado = new GestorPerfiles();
        assertEquals(3, recuperado.cargar(archivo));
        assertEquals(Optional.of(new Estudiante("est-1", "Lucas", "mago", 10)), recuperado.buscar("est-1"));
        assertEquals(Optional.of(new Estudiante("est-2", "Sofía", null, null)), recuperado.buscar("est-2"));
        assertEquals(Optional.of(new Docente("doc-1", "Profe Ana")), recuperado.buscar("doc-1"));
    }

    @Test
    void lasLineasDanadasSeIgnoranSinImpedirElArranque() throws IOException {
        Path archivo = Files.createTempDirectory("perfiles").resolve("danado.txt");
        List<String> lineas = List.of(
                "ESTUDIANTE\test-9\tNombre\tmago\tdiez",
                "DOCENTE\tdoc-2\tProfe",
                "BASURA",
                "");
        Files.write(archivo, lineas, StandardCharsets.UTF_8);

        GestorPerfiles g = new GestorPerfiles();
        assertEquals(1, g.cargar(archivo));
        assertTrue(g.buscar("doc-2").isPresent());
        assertTrue(g.buscar("est-9").isEmpty());
    }

    @Test
    void cargarUnArchivoInexistenteNoFalla() throws IOException {
        Path inexistente = Path.of("no-existe-" + System.nanoTime() + ".txt");
        assertEquals(0, new GestorPerfiles().cargar(inexistente));
    }

    @Test
    void soloElDocenteGestionaLaSesion() {
        GestorPerfiles g = new GestorPerfiles();
        Docente docente = g.registrar(new Docente("doc-1", "Profe Ana"));
        Estudiante estudiante = g.registrar(new Estudiante("est-1", "Lucas", "mago", 10));

        assertTrue(g.puede(docente, Accion.GESTIONAR_SESION));
        assertFalse(g.puede(estudiante, Accion.GESTIONAR_SESION));
        assertTrue(g.puede(estudiante, Accion.RESOLVER_RETOS));
        assertThrows(SecurityException.class, () -> g.exigir("est-1", Accion.GESTIONAR_SESION));
    }
}
