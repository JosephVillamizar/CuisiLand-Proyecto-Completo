# Documento técnico final · CuisiLand

**Proyecto:** CuisiLand: aventuras con regletas de Cuisenaire, juego educativo para niños de 5 a 10 años
**Práctica:** Práctica Empresarial I (18005) · Tecnología en Desarrollo de Software Dual · UNAB
**Estudiante:** Joseph Villamizar
**Versión:** final (diciembre de 2026)

> **Nota para el estudiante.** Antes de entregar, reemplaza cada `[Completar: …]` con el dato real (fecha, medio y referencia del acta o correo). Los requisitos deben ser los que realmente guiaron el desarrollo y que puedas validar con la empresa; no los agregues como lista inventada.

---

## 1. Especificación del sistema

### 1.1 Problema

Los niños de 5 a 10 años necesitan practicar la relación entre cantidad, longitud y número. Las regletas de Cuisenaire permiten esa práctica con material físico, pero en el aula no siempre hay suficientes juegos, el docente no tiene forma de mostrar la solución de cada reto sin revelarla al niño y el material no se puede usar en casa. CuisiLand lleva el material a la pantalla como un juego de aventura.

### 1.2 Alcance

**Incluye:**

- Juego web de aventura con tres módulos y 108 retos, en tres niveles (Explorador, Constructor y Creador).
- Doce actividades abiertas (mundos de nueve casillas) y tres con candado para completar en una versión posterior.
- Modo Docente protegido con clave, con guía de clase y solución de cada reto.
- Programa de escritorio para Windows (`CuisiLand.exe`) que abre el mismo juego sin instalación ni internet.
- Backend Java (Spring Boot) con el motor de retos, perfiles y pruebas automáticas.

**No incluye (fuera de alcance de esta versión):**

- Cuentas de usuario ni inicio de sesión para estudiantes.
- Sincronización del progreso entre equipos.
- Sonido ni voz (decisión de diseño: los niños leen las pistas en pantalla).
- Estadísticas de la clase en tiempo real.

### 1.3 Roles de usuario

| Rol | Quién | Qué puede hacer | Qué no puede hacer |
|---|---|---|---|
| **Estudiante** | Niño de 5 a 10 años | Escribir su nombre de juego, elegir personaje según su edad, resolver retos, pedir pistas a Draco, abrir cofres, ver sus insignias y salir del juego | Ver las soluciones, cambiar a modo Docente, ver el progreso de otros |
| **Docente** | Docente o practicante que guía la clase | Entrar con clave, ver la guía de clase, ver la solución de cada reto y abrir todos los mundos | Editar retos desde el juego (los retos se editan en el código) |

### 1.4 Solución propuesta

CuisiLand es un juego que se abre de tres formas, con el mismo código:

1. **Navegador:** doble clic en `web/CuisiLand.html`. Todo el juego (imágenes, letras y video) está dentro del archivo.
2. **Programa de escritorio:** `CuisiLand.exe`, que abre el mismo `CuisiLand.html` en una ventana propia con WebView2 (Microsoft Edge).
3. **Servidor local:** `mvn spring-boot:run` en `java-backend/`, que sirve el juego en `http://localhost:8080` y expone la API del motor de retos.

El juego que usan los niños no depende de la API: el backend es el motor de referencia de las reglas pedagógicas y está probado con pruebas automáticas.

### 1.5 Arquitectura

```
┌────────────────────────────┐   ┌────────────────────────────┐
│ web/CuisiLand.html             │   │ escritorio/main.go         │
│ Juego completo (HTML, CSS, │   │ Ventana WebView2 que abre  │
│ JavaScript, imágenes)      │◄──┤ el mismo CuisiLand.html        │
└────────────────────────────┘   └────────────────────────────┘
        ▲ se sirve también desde
┌───────┴────────────────────────────────────────────────────┐
│ java-backend/  (Java 21 · Spring Boot 3.3.5)               │
│  api/       controladores REST, cabeceras de seguridad     │
│  motor/     ServicioRetos: evalúa, registra intentos       │
│  modulo/    Familiarización · Medición · Relaciones        │
│  reto/      Reto<R>, RetoBase, Respuesta, Condicion        │
│  perfil/    Perfil, Estudiante, Docente, GestorPerfiles    │
│  dominio/   regletas, composiciones, simetría (Java puro)  │
└────────────────────────────────────────────────────────────┘
```

Los diagramas de clases están en `uml-clases.pdf`.

### 1.6 Reglas del negocio

| ID | Regla |
|---|---|
| RN-01 | Cada actividad tiene 9 retos: 3 por nivel (Explorador, Constructor, Creador). |
| RN-02 | Un nivel se abre al superar dos retos del nivel anterior. |
| RN-03 | Cada casilla se abre al superar la casilla anterior del mismo mundo. |
| RN-04 | Las estrellas bajan a medida que aumentan los intentos. Un logro en el primer intento vale más que uno tras varios. |
| RN-05 | La complejidad depende de la edad: Aventurero (5 y 6 años, básica), Pirata (7 y 8, intermedia), Caballero (9, avanzada) y Mago (10, maestra). |
| RN-06 | Draco da pistas solo cuando el niño pulsa «Dame una pista». Nunca aparecen pistas automáticamente. |
| RN-07 | El estudiante no ve soluciones ni la opción de modo Docente. |
| RN-08 | Al pulsar **Salir** se pide confirmación y, si se confirma, se borran el nombre, las estrellas y las insignias del equipo. |
| RN-09 | Las actividades con candado aparecen como «Próximamente» y no se pueden jugar. |

---

## 2. Requisitos funcionales

Cada requisito indica su origen, el rol que lo usa y el archivo donde se cumple. Los archivos del juego están en `web/CuisiLand.html` (buscar el nombre de la función con Ctrl+F); los del backend, en `java-backend/src/main/java/com/regletas/`.

| ID | Requisito | Origen | Rol | Dónde se cumple |
|---|---|---|---|---|
| RF-01 | El usuario elige entre Estudiante y Docente. El Docente entra solo con clave. | Decisión del equipo sobre control del modo Docente. [Completar: fecha y referencia] | Estudiante, Docente | `CuisiLand.html`: `renderRol`, `entrarDocente`, `CLAVE_DOCENTE_HASH` |
| RF-02 | El estudiante escribe su nombre, que se muestra en el juego como «Mago Lucas». | Retroalimentación del jefe inmediato. [Completar: fecha y acta] | Estudiante | `CuisiLand.html`: vista `nombre`, `quien()` |
| RF-03 | El estudiante elige personaje según su edad (Aventurero, Pirata, Caballero, Mago), y el personaje asigna la complejidad. | Retroalimentación del jefe inmediato. [Completar] | Estudiante | `CuisiLand.html`: `PERSONAJES`, `COMPLEJIDAD`; `perfil/Estudiante.java` (`complejidad()`), `dominio/Complejidad.java` |
| RF-04 | El mapa muestra cada actividad como un camino de juego de mesa. Cada casilla superada abre la siguiente. | Retroalimentación del jefe inmediato. [Completar] | Estudiante | `CuisiLand.html`: `VIAJE`, `MUNDOS`, `renderHome`; `perfil/ProgresoEstudiante.java` (`puedeIntentar`) |
| RF-05 | Cada reto muestra su misión, los materiales (regletas), el área de trabajo y el botón de verificar. | Retroalimentación del jefe inmediato. [Completar] | Estudiante | `CuisiLand.html`: función `R(...)` y vista `reto`; `reto/RetoBase.java` |
| RF-06 | El sistema evalúa la respuesta y devuelve retroalimentación sin revelar la solución. | Requisito funcional central del motor. [Completar] | Estudiante | `motor/ServicioRetos.java` (`responder`); `CuisiLand.html`: `evaluar` |
| RF-07 | Draco da una pista solo cuando el niño pulsa «Dame una pista». | Instrucción del estudiante con el jefe inmediato. [Completar] | Estudiante | `CuisiLand.html`: `showPista`, `TIPO_TIP`, `CAT_TIP`; `reto/Reto.java` (`pistas()`) |
| RF-08 | Se asignan estrellas y se registra el logro; dos logros abren el siguiente nivel. | Decisión de diseño pedagógico. [Completar] | Estudiante | `perfil/ProgresoEstudiante.java` (`registrarLogro`); `CuisiLand.html`: `save`, `updateStars` |
| RF-09 | Al terminar un camino se abre un cofre con un artefacto, que se guarda en la mochila del módulo. Al completar los tres módulos aparece la pantalla final con el personaje. | Retroalimentación del jefe inmediato (artefactos e insignias). [Completar] | Estudiante | `CuisiLand.html`: `ART_SVG`, `renderFinal`, `mochila` |
| RF-10 | El botón Salir pide confirmación y, si se confirma, borra nombre, estrellas e insignias. | Instrucción del estudiante con el jefe inmediato. [Completar] | Estudiante | `CuisiLand.html`: botón `Salir` y su confirmación |
| RF-11 | El modo Docente muestra la guía de clase (momentos pedagógicos, objetivos y preguntas) y, debajo de cada reto, la solución. | Retroalimentación del jefe inmediato (modo docente). [Completar] | Docente | `docente/GuiaDocente.java`, `docente/MomentoPedagogico.java`; `CuisiLand.html`: `panelDocente`, `renderDocente` |
| RF-12 | Un estudiante en nivel Creador puede crear un reto para un compañero. | Requisito del motor de retos. [Completar] | Estudiante | `motor/ServicioRetos.java` (`generarRetoParaCompanero`), `reto/GeneraRetoParaCompanero.java` |
| RF-13 | El Módulo 2 permite medir, comparar, estimar, formar trenes y analizar líneas poligonales. | Plan de contenidos del proyecto. [Completar] | Estudiante | `modulo/medicion/` (54 retos) |
| RF-14 | El Módulo 3 presenta la actividad «Doble y mitad» con 9 retos. | Plan de contenidos del proyecto. [Completar] | Estudiante | `modulo/relaciones/ModuloRelaciones.java` (9 retos) |
| RF-15 | Las actividades pendientes del Módulo 3 se muestran con candado. | Plan de iteración (ver casos de uso). [Completar] | Estudiante, Docente | `CuisiLand.html`: `CATS` (`locked:true`); `reto/CategoriaActividad.java` (`bloqueada()`) |
| RF-16 | Los perfiles de docentes y estudiantes se guardan en un archivo y se cargan al arrancar el servidor. | Mejora técnica de persistencia (revisión del código). | Sistema | `perfil/GestorPerfiles.java` (`guardar`, `cargar`); `api/AplicacionRegletas.java` |
| RF-17 | Solo el docente puede gestionar la sesión, ver la guía y desbloquear niveles. | Control de permisos por rol. | Sistema | `perfil/GestorPerfiles.java` (`puede`, `exigir`) |

---

## 3. Requisitos no funcionales

| ID | Requisito | Cómo se cumple | Cómo se verificó |
|---|---|---|---|
| RNF-01 · Seguridad | El modo Docente no debe abrirse sin clave; la clave no se guarda en texto plano. | La clave se compara con un valor calculado (función cyrb53). Es una barrera ligera: quien conozca el código puede encontrar la función. | Prueba en navegador: clave incorrecta no entra; clave correcta entra; sin errores de JavaScript. |
| RNF-02 · Seguridad del servidor | El servidor agrega cabeceras de seguridad y no muestra detalles internos de error. | `FiltroSeguridad` agrega CSP, X-Frame-Options, X-Content-Type-Options, Referrer-Policy y Permissions-Policy. `application.properties` oculta mensajes y pilas de error. | Revisión del código. [Completar: prueba con `curl -I http://localhost:8080`] |
| RNF-03 · Privacidad de menores | No se piden datos personales, no hay cuentas, no hay publicidad ni enlaces externos, y el progreso se borra al salir. | El estudiante solo escribe el nombre de juego. El progreso se guarda en el equipo (navegador o `%LOCALAPPDATA%\CuisiLand`) y se borra con Salir. El juego no hace peticiones de red: `CuisiLand.html` no contiene llamadas `fetch` ni recursos externos. Las fuentes van incrustadas. | Búsqueda en el código: 0 llamadas `fetch`. Revisión de recursos externos. |
| RNF-04 · Disponibilidad sin internet | El juego debe funcionar sin conexión. | `CuisiLand.html` es autocontenido (unos 2,5 MB) y `CuisiLand.exe` lo lleva embebido. | Diseño verificado. [Completar: prueba en un equipo con el wifi apagado] |
| RNF-05 · Usabilidad | Lenguaje claro, uso con mouse, sin sonidos, pistas bajo demanda, letra legible y personajes por edad. | Textos cortos en español, botones grandes, pistas solo al pulsar, instrucciones en tarjetas numeradas. | Pruebas automatizadas de navegador que hacen clic en los 108 retos: sin fallas y sin errores de JavaScript durante el desarrollo. [Completar: prueba con usuarios reales si la hay] |
| RNF-06 · Robustez | Si el progreso guardado está dañado, el juego no se rompe. | `datosSeguros` descarta datos inválidos. Si el navegador no puede guardar, se registra un aviso en la consola (`console.warn`) y el juego sigue. | Revisión del código. Los perfiles con líneas dañadas se ignoran (`GestorPerfilesTest`). |
| RNF-07 · Rendimiento | El juego debe cargar sin esperas largas en un equipo escolar. | Todo viene en un solo archivo local y no hay consultas a la red. El guardado tiene un límite de 400 000 caracteres. | [Completar: tiempo de carga medido en el equipo de la escuela] |
| RNF-08 · Compatibilidad | Funcionar en Windows 10 y 11, y en navegadores modernos. | El `.exe` usa WebView2 (Microsoft Edge). Si WebView2 no está, abre el juego en el navegador predeterminado. | [Completar: prueba en Windows real] |
| RNF-09 · Mantenibilidad | Código organizado, documentado y con pruebas. | Paquetes por responsabilidad, Javadoc en las clases clave, README del backend, 38 pruebas Java y manual técnico. | `mvn test` (38 pruebas). |
| RNF-10 · Copias de seguridad | Poder restaurar el juego, el código y los perfiles. | Ver `manual-operacion.pdf`: respaldo del repositorio, del `.exe` y de `datos/perfiles.txt`. | Restauración siguiendo el manual en otro equipo. [Completar] |

---

## 4. Metodología

Se trabajó en ciclos semanales e incrementales. Cada semana se entregó un informe de desempeño con las actividades, los avances y las observaciones. La retroalimentación del jefe inmediato se incorporó en cada ciclo; por ejemplo, el rediseño visual y pedagógico (personajes por edad, mapa de aventura y pistas bajo demanda) llegó en una revisión y se aplicó en la versión final.

Para verificar cada cambio se usaron:

- **Pruebas automáticas del backend** con JUnit 5 (`mvn test`).
- **Pruebas de navegador** con Playwright: hacen clic real en cada reto y revisan errores de JavaScript.
- **Revisión manual** de las pantallas en distintas resoluciones.

El control de versiones se organiza en commits pequeños por tarea (ver la sección 9 del manual técnico). [Completar: enlace al repositorio y resumen de commits por tarea.]

---

## 5. Resultados

| Indicador | Resultado |
|---|---|
| Módulos | 3 (Familiarización, Medición y Relaciones numéricas) |
| Retos | 108 (45 + 54 + 9) |
| Actividades abiertas / con candado | 12 / 3 |
| Pruebas Java | 38 (11 + 15 + 5 + 3 + 4) |
| Retos probados con clics en el navegador | 108, sin fallas ni errores de JavaScript |
| Clases Java que heredan de `RetoBase` | 27 |
| Tipos de respuesta (`Respuesta`) | 9 |
| Tamaño del juego | ~2,5 MB en un solo archivo |

---

## 6. Conclusiones

- CuisiLand cumple el alcance acordado: tres módulos, 108 retos, modo Docente protegido y programa de escritorio.
- La separación entre el dominio (Java puro), el motor de retos y la interfaz permite probar las reglas pedagógicas sin levantar el servidor.
- La decisión de dejar el juego en un solo archivo facilita la instalación y el uso sin internet, pero hace más difícil leer y mantener el código del juego; por eso el backend concentra la documentación y las pruebas.

### 6.1 Limitaciones conocidas

- La clave del modo Docente es una barrera ligera: el código del juego se envía al navegador. La protección fuerte requiere servir el juego por HTTPS con inicio de sesión (Spring Security).
- Los endpoints `/api/docente/**` no tienen inicio de sesión. Un despliegue con varios docentes debe agregarlo.
- El progreso de los estudiantes vive en el equipo y se borra al salir, por diseño. El backend no guarda progreso en una base de datos.
- El `.exe` debe regenerarse en Windows cada vez que cambie `CuisiLand.html` (ver el manual técnico).
- [Completar: resultados de la prueba en un Windows real y con niños, si se hizo.]

---

## 7. Uso de inteligencia artificial

[Completar y revisar este apartado: describe tu propia revisión.]

**Herramienta usada:** Claude (Anthropic), en conversaciones de desarrollo.

**Para qué se usó:**

- Escribir y modificar código del juego (`web/CuisiLand.html`) y del backend (Java).
- Redactar borradores de documentación: este documento, el manual técnico, el manual de operación y los casos de uso.
- Generar scripts de prueba en Playwright y de edición de imágenes.

**Cómo se revisó lo generado:**

- Cada cambio se ejecutó en el navegador o con las pruebas. Por ejemplo, el flujo de la clave del modo Docente se probó con clics reales: clave incorrecta, clave correcta y revisión de errores de JavaScript.
- Las pruebas Java se corrieron con un ejecutor mínimo porque Maven no tenía acceso a sus dependencias en el entorno de trabajo. [Completar: resultado de `mvn test` en tu equipo.]
- Las decisiones de diseño (reglas pedagógicas, nombres, tono de los textos y requisitos) las tomó el estudiante con la retroalimentación del jefe inmediato.

**Qué no se delegó:** la validación con la empresa, la elección de los requisitos y la entrega.

---

## 8. Evidencia de validación con el cliente

La evidencia se guarda en `docs/validacion/`. Usa la plantilla `plantilla-acta-validacion.md`, con la fecha, quién aprobó, qué se aprobó y qué requisito cubre. [Completar: enlaces a las actas o correos reales.]

## 9. Anexos

- `casos-de-uso.pdf`: actores, casos de uso y plan de iteración.
- `mockups.pdf`: capturas de las pantallas.
- `uml-clases.pdf`: diagrama general de paquetes y diagrama de clases de detalle.
- `manual-usuario.pdf`, `manual-tecnico.pdf` y `manual-operacion.pdf`.
