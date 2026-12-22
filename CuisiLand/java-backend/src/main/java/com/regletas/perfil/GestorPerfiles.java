package com.regletas.perfil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registra los perfiles de docentes y estudiantes y decide qué acción puede hacer cada rol.
 *
 * <p>Los perfiles viven en memoria mientras el servidor corre. Para que sobrevivan a un reinicio,
 * {@link #guardar(Path)} escribe un archivo de texto con una línea por perfil (campos separados por
 * tabulador) y {@link #cargar(Path)} lo vuelve a leer al arrancar. Las líneas dañadas se ignoran y no
 * impiden arrancar el servidor.</p>
 */
public class GestorPerfiles {

    /** Acciones que el sistema controla por rol. */
    public enum Accion {
        RESOLVER_RETOS, CREAR_RETOS_PARA_COMPANEROS,
        GESTIONAR_SESION, VER_GUIA_DOCENTE, VER_PROGRESO_DE_LA_CLASE, DESBLOQUEAR_NIVELES
    }

    private static final Map<Perfil.Rol, Set<Accion>> PERMISOS = Map.of(
            Perfil.Rol.ESTUDIANTE, EnumSet.of(Accion.RESOLVER_RETOS, Accion.CREAR_RETOS_PARA_COMPANEROS),
            Perfil.Rol.DOCENTE, EnumSet.allOf(Accion.class));

    private static final String ESTUDIANTE = "ESTUDIANTE";
    private static final String DOCENTE = "DOCENTE";

    private final Map<String, Perfil> perfiles = new ConcurrentHashMap<>();

    /**
     * Agrega un perfil o reemplaza el que tenía el mismo id.
     *
     * @param perfil perfil a registrar
     * @return el mismo perfil, para encadenar llamadas
     */
    public <P extends Perfil> P registrar(P perfil) {
        perfiles.put(perfil.id(), perfil);
        return perfil;
    }

    public Optional<Perfil> buscar(String id) { return Optional.ofNullable(perfiles.get(id)); }

    /**
     * Indica si el rol del perfil tiene permiso para la acción.
     *
     * @param perfil perfil que intenta actuar
     * @param accion acción solicitada
     * @return {@code true} si el rol puede realizar la acción
     */
    public boolean puede(Perfil perfil, Accion accion) { return PERMISOS.get(perfil.rol()).contains(accion); }

    /**
     * Busca el perfil y verifica el permiso; si falla, lanza una excepción.
     *
     * @throws SecurityException si el perfil no existe o su rol no puede realizar la acción
     */
    public Perfil exigir(String perfilId, Accion accion) {
        Perfil p = buscar(perfilId).orElseThrow(() -> new SecurityException("Perfil desconocido: " + perfilId));
        if (!puede(p, accion)) throw new SecurityException("El perfil " + perfilId + " no puede " + accion);
        return p;
    }

    /**
     * Escribe todos los perfiles en un archivo de texto. Primero escribe un archivo temporal y luego lo
     * reemplaza, para que un corte de luz durante la escritura no deje el archivo a medias.
     *
     * @param archivo ruta del archivo de perfiles
     * @throws IOException si no se puede escribir el archivo
     */
    public void guardar(Path archivo) throws IOException {
        Path destino = archivo.toAbsolutePath();
        Path carpeta = destino.getParent();
        if (carpeta != null) Files.createDirectories(carpeta);
        List<String> lineas = new ArrayList<>();
        for (Perfil p : perfiles.values()) lineas.add(serializar(p));
        Path temporal = destino.resolveSibling(destino.getFileName() + ".tmp");
        Files.write(temporal, lineas, StandardCharsets.UTF_8);
        Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Lee los perfiles guardados. Si el archivo no existe, no hace nada y devuelve 0.
     *
     * @param archivo ruta del archivo de perfiles
     * @return cantidad de perfiles cargados correctamente
     * @throws IOException si el archivo existe pero no se puede leer
     */
    public int cargar(Path archivo) throws IOException {
        if (!Files.exists(archivo)) return 0;
        int cargados = 0;
        for (String linea : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
            Optional<Perfil> perfil = deserializar(linea);
            if (perfil.isPresent()) {
                registrar(perfil.get());
                cargados++;
            }
        }
        return cargados;
    }

    static String serializar(Perfil p) {
        if (p instanceof Estudiante e) {
            return String.join("\t", ESTUDIANTE, limpiar(e.id()), limpiar(e.nombre()),
                    limpiar(e.avatar()), e.edad() == null ? "" : e.edad().toString());
        }
        Docente d = (Docente) p;
        return String.join("\t", DOCENTE, limpiar(d.id()), limpiar(d.nombre()));
    }

    static Optional<Perfil> deserializar(String linea) {
        if (linea == null || linea.isBlank()) return Optional.empty();
        String[] c = linea.split("\t", -1);
        try {
            if (c[0].equals(ESTUDIANTE) && c.length == 5 && !c[1].isBlank()) {
                Integer edad = c[4].isEmpty() ? null : Integer.valueOf(c[4]);
                String avatar = c[3].isEmpty() ? null : c[3];
                return Optional.of(new Estudiante(c[1], c[2], avatar, edad));
            }
            if (c[0].equals(DOCENTE) && c.length == 3 && !c[1].isBlank()) {
                return Optional.of(new Docente(c[1], c[2]));
            }
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
        return Optional.empty();
    }

    private static String limpiar(String s) {
        return s == null ? "" : s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }
}
