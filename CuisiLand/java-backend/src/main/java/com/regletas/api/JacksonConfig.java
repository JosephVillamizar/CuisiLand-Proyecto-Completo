package com.regletas.api;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.regletas.reto.respuesta.Respuesta;
import com.regletas.reto.respuesta.RespuestaColaborativa;
import com.regletas.reto.respuesta.RespuestaColor;
import com.regletas.reto.respuesta.RespuestaComposicion;
import com.regletas.reto.respuesta.RespuestaLineas;
import com.regletas.reto.respuesta.RespuestaMedicion;
import com.regletas.reto.respuesta.RespuestaOpcion;
import com.regletas.reto.respuesta.RespuestaSecuencia;
import com.regletas.reto.respuesta.RespuestaSeleccion;
import com.regletas.reto.respuesta.RespuestaVariasComposiciones;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "tipo")
    @JsonSubTypes({
            @JsonSubTypes.Type(value = RespuestaComposicion.class, name = "composicion"),
            @JsonSubTypes.Type(value = RespuestaVariasComposiciones.class, name = "variasComposiciones"),
            @JsonSubTypes.Type(value = RespuestaColaborativa.class, name = "colaborativa"),
            @JsonSubTypes.Type(value = RespuestaSecuencia.class, name = "secuencia"),
            @JsonSubTypes.Type(value = RespuestaColor.class, name = "color"),
            @JsonSubTypes.Type(value = RespuestaOpcion.class, name = "opcion"),
            @JsonSubTypes.Type(value = RespuestaSeleccion.class, name = "seleccion"),
            @JsonSubTypes.Type(value = RespuestaMedicion.class, name = "medicion"),
            @JsonSubTypes.Type(value = RespuestaLineas.class, name = "lineas")
    })
    interface RespuestaMixin {}

    public static String nombreTipo(Class<?> tipoRespuesta) {
        String s = tipoRespuesta.getSimpleName().substring("Respuesta".length());
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    @Bean
    Jackson2ObjectMapperBuilderCustomizer respuestasPolimorficas() {
        return builder -> builder.mixIn(Respuesta.class, RespuestaMixin.class);
    }
}
