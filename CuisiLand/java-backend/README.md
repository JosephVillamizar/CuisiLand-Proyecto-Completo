# CuisiLand — Backend Java

Backend en Java 21 con Spring Boot 3.3.5 para CuisiLand, un juego educativo con regletas de Cuisenaire para niños de 5 a 10 años. Este módulo hace tres cosas:

1. Sirve el juego (`../web/CuisiLand.html`) en `http://localhost:8080`.
2. Expone una API REST con el motor de retos (evaluación, progreso, desbloqueo de niveles).
3. Contiene la lógica pedagógica probada con pruebas automáticas (dominio, retos y perfiles).

El juego que usan los niños funciona completo en el navegador y no necesita este servidor. Por eso el backend es el motor de referencia de las reglas pedagógicas; el archivo `CuisiLand.exe` usa el mismo `CuisiLand.html`.

## Requisitos

- Java 21
- Maven 3.9 o superior (o NetBeans / VS Code con soporte para Maven)

## Correr

```
cd java-backend
mvn spring-boot:run
```

Abre `http://localhost:8080`. Ejecútalo desde esta carpeta: la ruta del juego (`file:../web/`) se calcula desde el directorio de trabajo.

## Pruebas

```
mvn test
```

El proyecto tiene 38 pruebas:

| Clase | Pruebas | Qué verifica |
|---|---|---|
| `ModuloFamiliarizacionTest` | 11 | Retos del Módulo 1: patrones, simetría, construcciones y memoria |
| `ModuloMedicionTest` | 15 | Retos del Módulo 2: medición, ordenamiento, estimación y análisis de líneas |
| `ModuloRelacionesTest` | 5 | Retos del Módulo 3: doble y mitad |
| `ServicioRetosTest` | 3 | Catálogo de retos, ids repetidos y retos inexistentes |
| `GestorPerfilesTest` | 4 | Permisos por rol, guardado y carga de perfiles, líneas dañadas |

## Estructura

```
src/main/java/com/regletas/
├── dominio/      Colores, regletas, composiciones, secuencias y simetría (Java puro, inmutable)
├── reto/         Reto<R> (contrato), RetoBase (clase base), NivelReto, CategoriaActividad,
│                 Respuesta (interfaz sellada) y sus implementaciones, Condicion y Condiciones
├── modulo/       Modulo (contrato) y sus tres implementaciones:
│                 familiarizacion/, medicion/, relaciones/
├── motor/        ServicioRetos: evalúa respuestas, registra intentos y progreso
├── perfil/       Perfil (interfaz sellada), Estudiante, Docente, GestorPerfiles, ProgresoEstudiante
├── docente/      MomentoPedagogico, GuiaDocente, SesionDeClase, GestorSesiones
└── api/          AplicacionRegletas (arranque), controladores REST, FiltroSeguridad
```

Todo lo que está fuera de `api/` no depende de Spring, así que se puede probar sin levantar el servidor.

## Decisiones de diseño

- **Reto<R> y RetoBase.** `Reto<R>` es genérico en el tipo de respuesta: un reto de simetría recibe una `RespuestaComposicion` y uno de secuencias recibe una `RespuestaSecuencia`. El compilador impide mezclarlos. `RetoBase` guarda los datos comunes y sus validaciones para que cada reto solo implemente `evaluar`. El servicio guarda todos los retos como `Reto<?>` en un mismo catálogo, y por eso necesita la interfaz.
- **Respuesta sellada.** `Respuesta` solo puede implementarse con las clases listadas en `permits`, así que el conjunto de formas de respuesta está cerrado.
- **Actividades con candado.** `CategoriaActividad.bloqueada()` marca los subtemas del Módulo 3 que aún no tienen retos (componer y descomponer, equivalencias y estimar cálculos). Para abrir uno se quita la marca y se agregan sus retos a `ModuloRelaciones`, sin cambiar el motor.
- **Perfiles y permisos.** `GestorPerfiles` decide qué puede hacer cada rol. Un estudiante puede resolver retos; solo el docente puede gestionar la sesión, ver la guía y desbloquear niveles.

## Persistencia

- Los perfiles se guardan en `datos/perfiles.txt` (propiedad `regletas.perfiles.archivo`). Al arrancar por primera vez se crea un docente de demostración.
- El progreso de los estudiantes y el historial de intentos viven en memoria: se pierden al reiniciar el servidor.
- En el juego, el progreso se guarda en el navegador y se borra al pulsar **Salir**.

## Endpoints principales

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/regletas` | Colores y longitudes de las regletas |
| GET | `/api/modulos` | Módulos disponibles |
| GET | `/api/modulos/{moduloId}/retos` | Retos de un módulo |
| GET | `/api/retos/{retoId}` | Detalle de un reto |
| POST | `/api/retos/{retoId}/respuestas` | Evalúa la respuesta de un estudiante |
| GET | `/api/estudiantes/{id}/progreso` | Progreso del estudiante |
| GET | `/api/docente/momentos` | Momentos pedagógicos de la sesión |
| POST | `/api/docente/sesiones` | Crea una sesión de clase |
| POST | `/api/docente/estudiantes/{id}/desbloquear` | Desbloquea niveles para un estudiante |

El listado completo está en `RetoController.java` y `DocenteController.java`.

## Seguridad

- `FiltroSeguridad` agrega cabeceras de seguridad a cada respuesta: Content-Security-Policy, X-Frame-Options, X-Content-Type-Options, Referrer-Policy y Permissions-Policy.
- Los errores no muestran detalles internos (`server.error.include-*=never`).
- **Limitación conocida:** los endpoints de `/api/docente/**` no tienen autenticación. La clave del modo docente existe solo en el juego (`web/CuisiLand.html`), que es una barrera ligera para niños, no un control de acceso. Para un despliegue con varios docentes, el siguiente paso es Spring Security con inicio de sesión.

## Próximos pasos

1. Conectar el juego web con la API (hoy el juego funciona sin ella).
2. Guardar progreso y sesiones en una base de datos (PostgreSQL con Spring Data JPA).
3. Agregar Spring Security para el modo docente.
4. Completar los tres subtemas con candado del Módulo 3.
