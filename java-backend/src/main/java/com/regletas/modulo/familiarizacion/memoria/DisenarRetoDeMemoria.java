package com.regletas.modulo.familiarizacion.memoria;

import com.regletas.dominio.Composicion;
import com.regletas.dominio.Regleta;
import com.regletas.reto.CategoriaActividad;
import com.regletas.reto.GeneraRetoParaCompanero;
import com.regletas.reto.MaterialReto;
import com.regletas.reto.NivelReto;
import com.regletas.reto.Reto;
import com.regletas.reto.RetoBase;
import com.regletas.reto.Retroalimentacion;
import com.regletas.reto.respuesta.RespuestaVariasComposiciones;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class DisenarRetoDeMemoria extends RetoBase<RespuestaVariasComposiciones>
        implements GeneraRetoParaCompanero<RespuestaVariasComposiciones> {

    private static final int MAX_CAMBIOS = 3;
    private static final int SEGUNDOS_PARA_COMPANERO = 8;

    private final int minimoPiezas;
    private final MaterialReto material;

    public DisenarRetoDeMemoria(String id, int minimoPiezas) {
        super(id, "Crea un reto de memoria",
                "Arma una disposición (imagen 1). Luego quita UNA regleta o mueve algunas (imagen 2). ¡Un compañero tendrá que descubrirlo!",
                NivelReto.CREADOR, CategoriaActividad.MEMORIA_VISUAL, RespuestaVariasComposiciones.class,
                List.of("Haz cambios que se puedan ver, ¡pero no tan fáciles!"));
        this.minimoPiezas = minimoPiezas;
        this.material = MaterialReto.lienzo().cantidadEsperada(2)
                .condiciones(List.of("Imagen 1 con al menos " + minimoPiezas + " regletas",
                        "Imagen 2: quita una regleta o mueve entre 1 y " + MAX_CAMBIOS))
                .build();
    }

    @Override public MaterialReto material() { return material; }

    private record Cambios(Composicion antes, Composicion despues, Set<String> quitadas, Set<String> nuevas, Set<String> movidas) {}

    private static Cambios analizar(RespuestaVariasComposiciones r) {
        Composicion antes = r.composiciones().get(0), despues = r.composiciones().get(1);
        Set<String> idsAntes = antes.piezas().stream().map(Regleta::id).collect(Collectors.toSet());
        Set<String> idsDespues = despues.piezas().stream().map(Regleta::id).collect(Collectors.toSet());
        Set<String> quitadas = new HashSet<>(idsAntes); quitadas.removeAll(idsDespues);
        Set<String> nuevas = new HashSet<>(idsDespues); nuevas.removeAll(idsAntes);
        Set<String> movidas = new HashSet<>(DetectarCambios.cambiadasEntre(antes, despues));
        movidas.removeAll(nuevas);
        return new Cambios(antes, despues, quitadas, nuevas, movidas);
    }

    @Override
    public Retroalimentacion evaluar(RespuestaVariasComposiciones r) {
        if (r.composiciones().size() != 2) {
            return Retroalimentacion.otraVez("Necesitas dos imágenes: la de antes y la de después.", null);
        }
        Cambios c = analizar(r);
        if (c.antes().cantidad() < minimoPiezas) {
            return Retroalimentacion.casi("Usa al menos " + minimoPiezas + " regletas en la imagen 1.", null, Set.of());
        }
        if (!c.nuevas().isEmpty()) {
            return Retroalimentacion.casi("En la imagen 2 solo puedes mover o quitar regletas, no agregar nuevas.", null, c.nuevas());
        }
        int total = c.quitadas().size() + c.movidas().size();
        if (total == 0) {
            return Retroalimentacion.casi("¡Las dos imágenes son iguales! Cambia algo para tu compañero.", null, Set.of());
        }
        if (!c.quitadas().isEmpty() && (c.quitadas().size() > 1 || !c.movidas().isEmpty())) {
            return Retroalimentacion.casi("Elige un solo tipo de cambio: quitar UNA regleta, o mover regletas.", null, Set.of());
        }
        if (total > MAX_CAMBIOS) {
            return Retroalimentacion.casi("Son muchos cambios. Para que sea justo, haz entre 1 y " + MAX_CAMBIOS + ".", null, c.movidas());
        }
        return Retroalimentacion.creacion("¡Tu reto de memoria está listo para un compañero!");
    }

    @Override
    public Reto<?> crearRetoParaCompanero(RespuestaVariasComposiciones creacion, String autorId) {
        Cambios c = analizar(creacion);
        String id = "companero-" + UUID.randomUUID();
        if (c.quitadas().size() == 1) {
            return new DetectarPiezaDesaparecida(id, NivelReto.CONSTRUCTOR, c.antes(),
                    c.quitadas().iterator().next(), SEGUNDOS_PARA_COMPANERO);
        }
        return new DetectarCambios(id, NivelReto.CONSTRUCTOR, c.antes(), c.despues(), SEGUNDOS_PARA_COMPANERO);
    }
}
