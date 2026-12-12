# Manual de operación · CuisiLand

**Para:** quien instala, mantiene o recupera CuisiLand.
**Relacionado con:** `documento-tecnico.pdf` (RNF-10) y `manual-tecnico.pdf`.

## 1. Qué datos existen

| Dato | Dónde está | Se respalda | Motivo |
|---|---|---|---|
| Código del juego | `web/CuisiLand.html` dentro del repositorio | Sí | Es el juego completo. |
| Programa de escritorio | `CuisiLand.exe` | Sí | Es la versión de uso en Windows. |
| Progreso de los niños (nombre, estrellas, insignias) | En el equipo: `%LOCALAPPDATA%\CuisiLand` (escritorio) o el almacenamiento del navegador (web) | **No, a propósito** | El botón **Salir** borra este progreso. Es una decisión de privacidad para menores. |
| Perfiles de docentes y estudiantes (servidor) | `java-backend/datos/perfiles.txt` | Sí | Se crean al usar el servidor. Un docente de demostración se genera la primera vez. |
| Código del backend | `java-backend/src/` | Sí, en el repositorio | Motor de retos y pruebas. |

## 2. Cuándo respaldar

- **Antes de cualquier cambio** en `CuisiLand.html`, en el backend o en el `.exe`.
- **Después de cada entrega** o cambio importante.
- **Al menos una vez por semana** mientras el proyecto esté en desarrollo.

## 3. Dónde guardar el respaldo

- **Código:** el repositorio en GitHub es el respaldo principal. Verifica que el último commit esté subido con `git status` y `git log --oneline -1`.
- **Ejecutable y perfiles:** una carpeta en un disco distinto del equipo de trabajo, por ejemplo `D:\respaldo\CuisiLand`, o una memoria USB.

## 4. Cómo respaldar (Windows)

Copia el progreso del escritorio, el ejecutable y los perfiles:

```bat
xcopy "%LOCALAPPDATA%\CuisiLand" D:\respaldo\CuisiLand\progreso /E /I
copy "CuisiLand.exe" D:\respaldo\CuisiLand\
copy "java-backend\datos\perfiles.txt" D:\respaldo\CuisiLand\
```

> Ejecuta estos comandos desde la carpeta del proyecto. Antes de usarlos, comprueba que las rutas existan en tu equipo (`dir "%LOCALAPPDATA%\CuisiLand"`). Si el archivo `perfiles.txt` no existe, el servidor aún no se ha usado y el comando `copy` mostrará un error; eso no es un fallo del respaldo.

Para el código, usa el repositorio:

```bat
git status
git push
```

## 5. Cómo restaurar

### 5.1 Restaurar el código

1. Clona el repositorio en una carpeta nueva: `git clone <enlace-del-repositorio> CuisiLand`.
2. Abre la carpeta `CuisiLand` y revisa que existan `web/CuisiLand.html`, `java-backend/` y `escritorio/`.
3. Para volver a una versión anterior: `git log --oneline` y luego `git checkout <id-del-commit>`.

### 5.2 Restaurar el programa de escritorio

1. Cierra CuisiLand si está abierto.
2. Copia `CuisiLand.exe` desde el respaldo a la carpeta de uso.
3. Abre el programa. Si no abre, instala **Microsoft Edge WebView2 Runtime** (gratuito) y vuelve a intentarlo.

### 5.3 Restaurar el progreso de un equipo

1. Cierra CuisiLand.
2. Copia la carpeta respaldada de vuelta a `%LOCALAPPDATA%\CuisiLand`:

```bat
xcopy D:\respaldo\CuisiLand\progreso "%LOCALAPPDATA%\CuisiLand" /E /I /Y
```

3. Abre CuisiLand y revisa que aparezca el nombre del estudiante.

### 5.4 Restaurar los perfiles del servidor

1. Detén el servidor (Ctrl+C en la consola).
2. Copia el archivo respaldado a `java-backend\datos\perfiles.txt`.
3. Ejecuta de nuevo `mvn spring-boot:run` desde la carpeta `java-backend`.

## 6. Cómo comprobar que la copia sirve

Haz esta prueba en otro equipo, o en una carpeta distinta, sin ayuda de quien escribió el manual:

- [ ] Clonar el repositorio y abrir `web/CuisiLand.html` con doble clic. El menú aparece.
- [ ] Abrir `CuisiLand.exe` (si aplica) y entrar como Estudiante.
- [ ] Entrar al modo Docente con la clave y ver la guía.
- [ ] Ejecutar `mvn test` desde `java-backend` y revisar que las pruebas pasen.

## 7. Qué hacer si algo falla

| Síntoma | Causa probable | Qué hacer |
|---|---|---|
| El juego no abre en el navegador | El archivo no está completo | Vuelve a copiar `web/CuisiLand.html` desde el repositorio. |
| El `.exe` muestra una versión anterior | No se regeneró después de cambiar `CuisiLand.html` | Sigue la sección 6 del manual técnico. |
| El servidor no arranca | Falta Java 21 o Maven | Revisa `java -version` y `mvn -v`. |
| El servidor no encuentra el juego | Se ejecutó fuera de `java-backend` | Ejecuta `mvn spring-boot:run` desde esa carpeta. |
| El docente no puede entrar | La clave cambió o se escribió mal | Revisa la clave con quien administra el juego. |
| Aviso en la consola del navegador: «no se pudo guardar el progreso» | El navegador bloquea el almacenamiento | Permite el almacenamiento local en la configuración del navegador o usa el `.exe`. |
