# CuisiLand: aventuras con regletas de Cuisenaire

Juego educativo para niños de 5 a 10 años: construir, medir y descubrir con regletas.

## Qué trae esta versión

- **Menú CuisiLand:** paisaje de fantasía con velo violeta, título dorado con borde negro y botón verde «Explorar».
- **¿Quién va a jugar?:** al explorar se elige Estudiante o Docente. El estudiante escribe su nombre
  y no ve ninguna opción de docente (así no puede ver las soluciones). En el juego se le llama
  por su personaje y su nombre, por ejemplo «Mago Lucas».
- **Salir:** el botón «Salir» de la cabecera pregunta antes; si se confirma, se borran el nombre,
  las estrellas y las insignias, y se vuelve al menú.
- **Modo docente:** entra con clave (la inicial es `docente2026`; ver «Cambiar la clave del modo Docente»).
  Incluye guía de clase, mapa de retos con todo abierto y, debajo de cada reto, el panel
  «Para el docente: cómo resolverlo» con los pasos, la respuesta, un ejemplo dibujado y el botón
  «Mostrar la solución en el reto» para proyectarla a la clase.
- **Personajes por edad:** Aventurero (5 y 6 años, complejidad básica), Pirata (7 y 8, intermedia),
  Caballero (9, avanzada) y Mago (10, maestra). Al elegirlo se asigna la complejidad.
  Botones «Iniciar aventura» (verde) y «Volver al menú» (rojo).
- **Mapa de aventura:** cada actividad es un camino de juego de mesa sobre un paisaje
  (jungla, playa, barcos piratas, biblioteca, castillo, pantano y cielo con dragones).
  Cada reto superado abre la siguiente casilla y el camino dorado avanza.
- **Cofres y artefactos:** al terminar un camino se abre un cofre con un artefacto misterioso;
  los artefactos son las insignias de la mochila de cada módulo.
- **Final:** al completar los tres módulos aparece el personaje elegido con todas sus insignias.
- **Draco, el dragón guía:** acompaña cada reto a la derecha del tablero. Da pistas solo cuando el niño hace clic en «Dame una pista»; si se equivoca, lo anima y le avisa que tiene una pista lista.
- **Misión y Cómo jugar:** la consigna aparece en letra grande con los colores de las regletas y los números resaltados, y las instrucciones van en tarjetas numeradas.
- **Estilo:** fondo mágico turquesa y morado, títulos con letra de juego dorada (Russo One)
  y textos en Fredoka. Los personajes y paisajes son imágenes incrustadas en el CuisiLand.html.
- Módulo 1 Familiarización (45 retos), Módulo 2 Medición (54 retos) y Módulo 3 Relaciones numéricas
  (9 retos), sin sonidos: 108 retos en total.
- **Módulo 3 Relaciones numéricas:** abierto el mundo «La torre del doble y la mitad» (relaciones 2 a 1 y
  1 a 2, números pares y el edificio de las mitades). Los mundos «Componer y descomponer», «Equivalencias»
  y «Estimar cálculos» aparecen con candado («Próximamente») para completarlos más adelante.

## Carpetas

- `web/CuisiLand.html`: el juego completo en un solo archivo (con las imágenes dentro). Es el que editas.
- `web/imagenes/`: las imágenes originales de los personajes (PNG transparentes) y de los mundos (JPG).
- `java-backend/`: proyecto Java 21 (Maven + Spring Boot 3.3.5). Sirve el juego en http://localhost:8080.
  Tres módulos (`ModuloFamiliarizacion`, `ModuloMedicion`, `ModuloRelaciones`); 38 pruebas automáticas.
  El backend sirve directamente `web/`: no hay una copia del juego dentro de `java-backend`.
- `docs/video-regletas.mp4`: minivideo «¿Por qué cada regleta es un número?».
- `docs/`: documentación del proyecto (especificación, casos de uso, UML, mockups, manuales y plantilla de validación).
- `herramientas/`: utilidades, por ejemplo para calcular la clave del modo Docente.

## Correr

- **Solo el juego:** doble clic en `web/CuisiLand.html` (funciona igual con o sin internet).
- **VS Code:** clic derecho en `web/CuisiLand.html` → «Open with Live Server».
- **NetBeans:** File → Open Project → `java-backend` → Run Project (F6) → http://localhost:8080.


## Seguridad y código

El backend Java tiene Javadoc en las clases principales. El `CuisiLand.html` del juego está compactado y no
lleva comentarios, por decisión de distribución. Se agregaron estas protecciones:

- **Clic derecho e inspección bloqueados** en el juego (F12, Ctrl+U y las combinaciones de herramientas
  de desarrollo). Es un freno para niños curiosos, no para un experto.
- **Datos guardados a prueba de corrupción:** si el progreso guardado en el navegador está dañado o
  manipulado, el juego lo descarta y empieza de cero en lugar de romperse.
- **Cabeceras de seguridad en el backend Java** (`FiltroSeguridad.java`): CSP, X-Frame-Options,
  X-Content-Type-Options, Referrer-Policy y Permissions-Policy. Evitan incrustar el juego en otra
  página y restringen de dónde carga recursos.
- El backend ya no muestra detalles de errores internos (`application.properties`).

Importante: un juego web siempre envía su código al navegador, así que no se puede ocultar por completo.
La seguridad fuerte se logra sirviendo todo por **HTTPS** desde el backend. Para editar el código con
comentarios, usa una de las versiones anteriores del proyecto (los zips que ya descargaste) como referencia.

## Cambiar la clave del modo Docente

La clave inicial es `docente2026`. Para cambiarla:

```
node herramientas/generar-clave-docente.js "tu nueva clave"
```

El comando imprime una línea como `const CLAVE_DOCENTE_HASH=...;`. Reemplaza la línea equivalente en `web/CuisiLand.html`,
compila de nuevo `CuisiLand.exe` (ver `java-backend/README.md` y `escritorio/COMPILAR.txt`) y comprueba que la clave nueva entre.

## Documentación para revisión

La carpeta `docs/` incluye la especificación técnica, los casos de uso, los diagramas UML, los mockups y los manuales.
Los PDF se generan a partir de los archivos `.md`. El manual de operación explica cómo respaldar y restaurar el proyecto.

## Dónde cambiar cosas (busca el nombre con Ctrl+F en `web/CuisiLand.html`)

| Nombre | Qué contiene |
|---|---|
| `MODS`, `CATS` | Los módulos y sus actividades. Una actividad con `locked:true` se ve con candado |
| `RETOS_FAM`, `RETOS_MED`, `RETOS_REL` | Retos de cada módulo |
| `COMPLEJIDAD`, `PERSONAJES` | Complejidad por edad y personajes |
| `VIAJE`, `MUNDOS`, `ART_SVG` | Título, paisaje y artefacto de cada actividad |
| `TIPO_TIP`, `CAT_TIP` | Primera pista de Draco por tipo de reto o por actividad |
| `OBJETIVOS`, `PREG`, `METODOS` | Textos de la guía del docente |
| `CLAVE_DOCENTE_HASH` | Valor de la clave del modo Docente (ver la sección siguiente) |

### Abrir un mundo del Módulo 3 que tiene candado

1. En `CATS`, quita `locked:true` de la actividad (por ejemplo `CD`).
2. Agrega sus 9 retos a `RETOS_REL` con `R('CD',nivel,número,...)`: 3 por nivel.
3. Agrega su mundo en `VIAJE` y su artefacto en `ART_SVG`, y sus textos en `OBJETIVOS` y `PREG`.
4. En Java, quita el `true` de la categoría en `CategoriaActividad` y agrega los retos en `ModuloRelaciones`.
