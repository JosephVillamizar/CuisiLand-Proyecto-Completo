# Casos de uso y plan de iteración · CuisiLand

**Estudiante:** Joseph Villamizar · **Práctica Empresarial I (18005)** · diciembre de 2026

Cada caso de uso se enlaza con los requisitos funcionales del documento técnico (RF-xx).

## 1. Actores

| Actor | Descripción |
|---|---|
| **Estudiante** | Niño de 5 a 10 años que juega la aventura. |
| **Docente** | Persona que guía la clase. Entra con clave. |
| **Sistema** | El juego (`CuisiLand.html`) y el motor de retos (backend Java). |

## 2. Diagrama de flujo general

```
Menú ─► Explorar ─► ¿Quién va a jugar?
                      ├─► Estudiante ─► Nombre ─► Personaje (edad) ─► Mapa ─► Reto ─► Cofre ─► Insignias
                      │                                                                  └─► Final
                      └─► Docente ─► Clave ─► Guía de clase / Mapa completo / Solución de cada reto
```

## 3. Casos de uso

### UC-01 · Elegir rol

| Campo | Detalle |
|---|---|
| Actor | Estudiante o Docente |
| Precondición | El juego está abierto en el menú. |
| Flujo principal | 1. El usuario pulsa **Explorar**. 2. Elige **Estudiante** o **Docente**. 3. Si elige Estudiante, pasa a escribir su nombre. |
| Flujos alternos | 2a. Si elige **Docente**, aparece el campo de clave (UC-08). |
| Requisitos | RF-01 |

### UC-02 · Escribir el nombre de juego

| Campo | Detalle |
|---|---|
| Actor | Estudiante |
| Flujo principal | 1. Escribe su nombre. 2. Pulsa **Continuar**. 3. El juego lo muestra con el personaje, por ejemplo «Mago Lucas». |
| Flujos alternos | 1a. Si el campo está vacío, el juego no avanza. |
| Requisitos | RF-02 |

### UC-03 · Elegir personaje según la edad

| Campo | Detalle |
|---|---|
| Actor | Estudiante |
| Flujo principal | 1. Elige Aventurero (5 y 6 años), Pirata (7 y 8), Caballero (9) o Mago (10). 2. El personaje asigna la complejidad de los retos. 3. Pulsa **Iniciar aventura**. |
| Flujos alternos | 3a. **Volver al menú** regresa sin cambios. |
| Requisitos | RF-03 |

### UC-04 · Recorrer el mapa de aventura

| Campo | Detalle |
|---|---|
| Actor | Estudiante |
| Flujo principal | 1. Elige un mundo (módulo). 2. Ve el camino de casillas. 3. Pulsa la casilla abierta. |
| Flujos alternos | 3a. Las casillas bloqueadas no se pueden abrir. 3b. Las actividades con candado muestran «Próximamente». |
| Requisitos | RF-04, RF-15 |

### UC-05 · Resolver un reto

| Campo | Detalle |
|---|---|
| Actor | Estudiante |
| Precondición | La casilla está abierta. |
| Flujo principal | 1. Lee la misión. 2. Arrastra las regletas al área de trabajo. 3. Pulsa **¡Listo!**. 4. Recibe retroalimentación y estrellas. 5. La siguiente casilla se abre. |
| Flujos alternos | 3a. Si la respuesta no es correcta, el juego lo indica sin mostrar la solución. 3b. Draco da una pista solo si el niño la pide (UC-06). |
| Requisitos | RF-05, RF-06, RF-08 |

### UC-06 · Pedir una pista a Draco

| Campo | Detalle |
|---|---|
| Actor | Estudiante |
| Flujo principal | 1. Pulsa **Dame una pista**. 2. Draco muestra la primera pista de la actividad o del reto. 3. Puede pedir **Otra pista**. |
| Flujos alternos | 1a. Si el niño no pulsa nada, no aparece ninguna pista. |
| Requisitos | RF-07 |

### UC-07 · Ganar artefactos e insignias

| Campo | Detalle |
|---|---|
| Actor | Estudiante |
| Flujo principal | 1. Supera todas las casillas de un camino. 2. Se abre un cofre con un artefacto misterioso. 3. El artefacto se guarda en la mochila del módulo. |
| Requisitos | RF-09 |

### UC-08 · Entrar al modo Docente

| Campo | Detalle |
|---|---|
| Actor | Docente |
| Flujo principal | 1. Elige **Docente**. 2. Escribe la clave. 3. Pulsa **Entrar** (o Enter). |
| Flujos alternos | 2a. Si la clave es incorrecta, el juego muestra «Clave incorrecta» y deja el campo vacío. |
| Requisitos | RF-01, RNF-01 |

### UC-09 · Ver la guía de clase y la solución de un reto

| Campo | Detalle |
|---|---|
| Actor | Docente |
| Flujo principal | 1. Abre la **Guía docente**. 2. Ve los momentos pedagógicos, objetivos y preguntas. 3. En el mapa, abre un reto y revisa el panel **Para el docente: cómo resolverlo**. |
| Requisitos | RF-11 |

### UC-10 · Crear un reto para un compañero

| Campo | Detalle |
|---|---|
| Actor | Estudiante en nivel Creador |
| Flujo principal | 1. Resuelve un reto del nivel Creador con una construcción propia. 2. El sistema guarda la construcción como nuevo reto para un compañero. |
| Requisitos | RF-12 |

### UC-11 · Salir del juego

| Campo | Detalle |
|---|---|
| Actor | Estudiante o Docente |
| Flujo principal | 1. Pulsa **Salir**. 2. El juego pide confirmación y explica que el progreso no se guardará. 3. Si confirma, borra nombre, estrellas e insignias y vuelve al menú. |
| Flujos alternos | 2a. Si cancela, sigue jugando sin cambios. |
| Requisitos | RF-10 |

### UC-12 · Completar la aventura

| Campo | Detalle |
|---|---|
| Actor | Estudiante |
| Flujo principal | 1. Completa los tres módulos. 2. Aparece la pantalla final con el personaje y sus insignias. |
| Requisitos | RF-09 |

## 4. Plan de la primera iteración

**Alcance de la primera iteración:** menú, elección de rol, nombre, personaje, mapa del Módulo 1 y motor de evaluación de retos. Los módulos 2 y 3 y el modo Docente se agregaron en iteraciones posteriores.

| Iteración | Entregable | Casos de uso | Estado |
|---|---|---|---|
| 1 · Base | Menú, rol, nombre, mapa y primeros retos del Módulo 1 | UC-01 a UC-05 | [Completar: fecha de cierre según el informe de la semana] |
| 2 · Ciclo de aprendizaje | Pistas de Draco, estrellas, cofres e insignias | UC-06, UC-07, UC-11 | [Completar] |
| 3 · Medición y docente | Módulo 2 y modo Docente con clave | UC-08, UC-09 | [Completar] |
| 4 · Cierre | Módulo 3 (Doble y mitad), pantalla final, programa de escritorio y documentación | UC-10, UC-12 | [Completar] |

El avance semanal está en los informes de desempeño (semanas 1 a 6).

## 5. Trazabilidad

| Caso de uso | Requisitos |
|---|---|
| UC-01 | RF-01 |
| UC-02 | RF-02 |
| UC-03 | RF-03 |
| UC-04 | RF-04, RF-15 |
| UC-05 | RF-05, RF-06, RF-08 |
| UC-06 | RF-07 |
| UC-07 | RF-09 |
| UC-08 | RF-01, RNF-01 |
| UC-09 | RF-11 |
| UC-10 | RF-12 |
| UC-11 | RF-10 |
| UC-12 | RF-09 |
