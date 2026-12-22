# Manual técnico · CuisiLand

**Versión:** final (diciembre de 2026) · **Para:** quien mantiene, compila o amplía el proyecto.
**Relacionado con:** `documento-tecnico.pdf` (especificación), `manual-operacion.pdf` (respaldo y restauración) y `manual-usuario.pdf` (uso del juego).

## 1. Qué es el proyecto

CuisiLand es un juego educativo con regletas de Cuisenaire para niños de 5 a 10 años. El proyecto tiene tres partes:

| Parte | Carpeta | Tecnología |
|---|---|---|
| Juego | `web/` | HTML, CSS y JavaScript en un solo archivo (`CuisiLand.html`, unos 2,5 MB con imágenes, letras y video incrustados) |
| Backend | `java-backend/` | Java 21, Spring Boot 3.3.5, Maven |
| Programa de escritorio | `escritorio/` | Go 1.24 y go-webview2 (WebView2 de Microsoft Edge) |

## 2. Estructura de carpetas

```
CuisiLand/
├── README.md              Resumen en inglés
├── LEEME.md               Guía en español
├── web/
│   ├── CuisiLand.html         El juego completo (el archivo que se edita)
│   └── imagenes/          Personajes (PNG) y mundos (JPG) originales
├── java-backend/
│   ├── pom.xml
│   ├── README.md          Arquitectura, pruebas y endpoints del backend
│   ├── src/main/java/     Código Java
│   ├── src/main/resources/application.properties
│   └── src/test/java/     Pruebas (38)
├── escritorio/
│   ├── main.go            Programa de escritorio
│   ├── go.mod, go.sum
│   ├── COMPILAR.txt       Pasos para generar CuisiLand.exe
│   └── icono.ico, icono.png, cuisiland.exe.manifest
├── herramientas/
│   └── generar-clave-docente.js   Calcula el valor de la clave del modo Docente
└── docs/                  Documentación del proyecto (PDF y fuentes)
```

## 3. Cómo ejecutar

### 3.1 Solo el juego (sin servidor)

Haz doble clic en `web/CuisiLand.html`. Funciona con o sin internet.

En VS Code, usa clic derecho → **Open with Live Server** sobre `web/CuisiLand.html`.

### 3.2 Backend con servidor local

```bash
cd java-backend
mvn spring-boot:run
```

Abre `http://localhost:8080`.

Ejecútalo **desde la carpeta `java-backend`**. La configuración `spring.web.resources.static-locations=file:../web/` sirve el juego directamente desde `web/`, así que no hay una copia del `CuisiLand.html` dentro del backend.

En NetBeans: File → Open Project → `java-backend` → Run Project (F6).

### 3.3 Programa de escritorio (Windows)

Consulta la sección 6.

## 4. Pruebas

```bash
cd java-backend
mvn test
```

| Clase | Pruebas | Qué verifica |
|---|---|---|
| `ModuloFamiliarizacionTest` | 11 | Retos del Módulo 1 |
| `ModuloMedicionTest` | 15 | Retos del Módulo 2 |
| `ModuloRelacionesTest` | 5 | Retos del Módulo 3 |
| `ServicioRetosTest` | 3 | Catálogo, ids repetidos y retos inexistentes |
| `GestorPerfilesTest` | 4 | Permisos por rol, guardado, carga y líneas dañadas |

Para el juego en el navegador no hay pruebas automáticas dentro del repositorio. Durante el desarrollo se usaron scripts de Playwright que hacen clic en los retos; si quieres incluirlos, agrégalos en una carpeta `pruebas/`.

## 5. Cómo cambiar el juego

Todo el juego está en `web/CuisiLand.html`. Usa Ctrl+F con los nombres de la tabla.

| Nombre | Qué contiene |
|---|---|
| `MODS`, `CATS` | Módulos y actividades. Una actividad con `locked:true` se ve con candado. |
| `RETOS_FAM`, `RETOS_MED`, `RETOS_REL` | Retos de cada módulo. |
| `COMPLEJIDAD`, `PERSONAJES` | Complejidad por edad y personajes. |
| `VIAJE`, `MUNDOS`, `ART_SVG` | Título, paisaje y artefacto de cada actividad. |
| `TIPO_TIP`, `CAT_TIP` | Primera pista de Draco por tipo de reto o por actividad. |
| `OBJETIVOS`, `PREG`, `METODOS` | Textos de la guía del docente. |
| `CLAVE_DOCENTE_HASH` | Valor que se compara con la clave del modo Docente (ver 5.1). |

### 5.1 Cambiar la clave del modo Docente

La clave inicial es `docente2026`. Para cambiarla:

```bash
node herramientas/generar-clave-docente.js "tu nueva clave"
```

El comando imprime una línea como `const CLAVE_DOCENTE_HASH=...;`. Reemplaza la línea equivalente en `web/CuisiLand.html`, por ejemplo:

```js
const CLAVE_DOCENTE_HASH=6558486587039744;
```

Después, copia el archivo al programa de escritorio (sección 6) y comprueba que la clave nueva entre y la anterior no.

> La clave es una barrera ligera. Quien tenga el código puede encontrar la función de comparación. Para control real, usa el backend con inicio de sesión.

### 5.2 Abrir una actividad con candado (Módulo 3)

1. En `web/CuisiLand.html`, busca `CATS` y quita `locked:true` de la actividad (por ejemplo `CD`).
2. Agrega sus 9 retos a `RETOS_REL` con `R('CD', nivel, número, …)`: 3 por nivel.
3. Agrega su mundo en `VIAJE`, su artefacto en `ART_SVG` y sus textos en `OBJETIVOS` y `PREG`.
4. En `java-backend/src/main/java/com/regletas/reto/CategoriaActividad.java`, cambia a `false` el indicador de bloqueo de esa categoría.
5. Agrega los retos en `ModuloRelaciones.java`.
6. Ejecuta `mvn test` y prueba el juego en el navegador.

## 6. Generar CuisiLand.exe (Windows)

El `.exe` lleva el juego **dentro del archivo**. Cada vez que cambies `web/CuisiLand.html`, debes generarlo de nuevo.

1. Instala **Go 1.24 o superior**.
2. Copia el juego a la carpeta del programa de escritorio:

   ```bat
   mkdir escritorio\web
   copy web\CuisiLand.html escritorio\web\CuisiLand.html
   ```

3. Entra a `escritorio` y ejecuta:

   ```bat
   go install github.com/akavel/rsrc@latest
   rsrc -manifest cuisiland.exe.manifest -ico icono.ico -o rsrc_windows_amd64.syso
   set GOOS=windows
   set GOARCH=amd64
   go build -trimpath -ldflags "-s -w -H=windowsgui" -o CuisiLand.exe .
   ```

4. Prueba `CuisiLand.exe`.

La carpeta `escritorio/web/` y el archivo `rsrc_windows_amd64.syso` están en `.gitignore`: no se suben al repositorio.

Para que el programa no muestre la alerta de «Windows protegió su PC» en otros equipos, se recomienda publicarlo en Microsoft Store (gratuito para desarrolladores individuales) o firmar el ejecutable. Hasta entonces, el usuario puede pulsar **Más información → Ejecutar de todas formas**.

## 7. Datos y dónde se guardan

| Dato | Ubicación |
|---|---|
| Progreso del estudiante (web) | Almacenamiento del navegador, clave `cuisiland-v1` |
| Progreso del estudiante (escritorio) | `%LOCALAPPDATA%\CuisiLand` |
| Perfiles del servidor | `java-backend/datos/perfiles.txt` (propiedad `regletas.perfiles.archivo`) |

El progreso se borra con el botón **Salir** (con confirmación).

## 8. Límites y decisiones técnicas

- El juego y el backend comparten reglas, pero el juego no llama a la API. El backend es el motor de referencia y está probado con pruebas automáticas.
- El `CuisiLand.html` está compactado. Esto dificulta leerlo, pero facilita la distribución. Para editar, usa una copia anterior con formato o reformatea el archivo en el editor.
- Los endpoints `/api/docente/**` no tienen inicio de sesión (ver `README.md` del backend).
- Maven necesita acceso a Maven Central para descargar dependencias.

## 9. Flujo de trabajo con Git

- Un commit por tarea, con mensaje claro en español (por ejemplo: `Agrega persistencia de perfiles`).
- Antes de cada entrega: `mvn test`, prueba del juego en el navegador y regeneración del `.exe`.
- No subas `datos/`, `target/`, `escritorio/web/` ni `*.exe` al repositorio. El `.exe` se publica como archivo de la versión (por ejemplo, en GitHub Releases).
