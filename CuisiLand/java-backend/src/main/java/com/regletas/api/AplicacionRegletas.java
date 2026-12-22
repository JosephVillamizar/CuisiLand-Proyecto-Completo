package com.regletas.api;

import com.regletas.docente.GestorSesiones;
import com.regletas.docente.GuiaDocente;
import com.regletas.modulo.familiarizacion.ModuloFamiliarizacion;
import com.regletas.modulo.medicion.ModuloMedicion;
import com.regletas.modulo.relaciones.ModuloRelaciones;
import com.regletas.motor.ServicioRetos;
import com.regletas.perfil.Docente;
import com.regletas.perfil.GestorPerfiles;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class AplicacionRegletas {

    public static void main(String[] args) {
        SpringApplication.run(AplicacionRegletas.class, args);
    }

    @Bean
    ServicioRetos servicioRetos() {
        return new ServicioRetos(List.of(new ModuloFamiliarizacion(), new ModuloMedicion(), new ModuloRelaciones()));
    }

    @Bean
    GuiaDocente guiaDocente() { return new GuiaDocente(); }

    @Bean
    GestorSesiones gestorSesiones() { return new GestorSesiones(); }

    @Bean
    GestorPerfiles gestorPerfiles(@Value("${regletas.perfiles.archivo:datos/perfiles.txt}") String archivo)
            throws java.io.IOException {
        GestorPerfiles g = new GestorPerfiles();
        java.nio.file.Path ruta = java.nio.file.Path.of(archivo);
        if (g.cargar(ruta) == 0) {
            g.registrar(new Docente("docente-demo", "Profe Demo"));
            g.guardar(ruta);
        }
        return g;
    }
}
