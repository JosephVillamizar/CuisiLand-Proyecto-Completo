package com.regletas.modulo.familiarizacion.construcciones;

import com.regletas.dominio.Composicion;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaColaborativa;

import java.util.List;
import java.util.Set;

public class EscenaColaborativa extends RetoBase<RespuestaColaborativa> {

    private final int minimoParticipantes;
    private final MaterialReto material;

    public EscenaColaborativa(String id, String tema, int minimoParticipantes) {
        super(id, "Escena en equipo: " + tema,
                "Con tu equipo, construyan " + tema + ". Cada uno agrega al menos un elemento.",
                NivelReto.CREADOR, CategoriaActividad.CONSTRUCCIONES_CREATIVAS, RespuestaColaborativa.class,
                List.of("Pónganse de acuerdo: ¿quién hace cada parte de la escena?"));
        this.minimoParticipantes = minimoParticipantes;
        this.material = MaterialReto.lienzo().tamano(16, 28).cantidadEsperada(minimoParticipantes).build();
    }

    @Override public MaterialReto material() { return material; }

    @Override
    public Retroalimentacion evaluar(RespuestaColaborativa r) {
        long participantes = r.aportes().values().stream().filter(c -> !c.estaVacia()).count();
        if (participantes == 0) {
            return Retroalimentacion.otraVez("¡El lienzo del equipo está vacío! Empiecen con un elemento cada uno.", null);
        }
        if (participantes < minimoParticipantes) {
            return Retroalimentacion.casi("¡Buen inicio! Faltan aportes: se necesitan al menos "
                    + minimoParticipantes + " compañeros.", null, Set.of());
        }
        Composicion escena = r.aportes().values().stream().reduce(Composicion.vacia(), Composicion::unir);
        if (escena.haySolapamiento()) {
            return Retroalimentacion.casi("Algunas regletas de distintos compañeros quedaron encimadas.",
                    "Hablen entre ustedes para hacer espacio.", escena.idsSolapados());
        }
        if (sinTexto(r.nombreEscena())) {
            return Retroalimentacion.casi("¡Qué escena! ¿Cómo se llama? Elijan un nombre juntos.", null, Set.of());
        }
        return Retroalimentacion.creacion("¡La escena \"" + r.nombreEscena().trim() + "\" quedó lista! La construyeron "
                + participantes + " compañeros.");
    }
}
