# CuisiLand

CuisiLand is an educational game that teaches math to children aged 5 to 10 using Cuisenaire rods (*regletas*). The game is written in Spanish. Children explore three learning modules through an adventure map, and each completed challenge unlocks the next one.

> Project for *Práctica Empresarial I* (UNAB). The interface and the in-game texts are in Spanish; this summary is in English for reviewers.

## What is included

- **Web game** (`web/CuisiLand.html`): a single self-contained HTML file (about 2.5 MB) with images, fonts and video embedded. It works offline and makes no network requests.
- **Java backend** (`java-backend/`): Java 21 and Spring Boot 3.3.5. It serves the game, exposes a REST API for the challenge engine, and contains the pedagogical rules with 38 automated tests.
- **Desktop program** (`escritorio/`): a Go application that opens the same game in a Windows window using WebView2 (Microsoft Edge), without installation.
- **Documentation** (`docs/`): technical specification, use cases, UML diagrams, mockups, technical manual, operations manual and a validation template.

## Content

| Module | Topic | Challenges |
|---|---|---|
| 1 · Familiarization | Constructions, patterns, visual memory, symmetry, spatial relations | 45 |
| 2 · Measurement | Measuring, comparing, estimating, trains, polygonal lines, perimeter | 54 |
| 3 · Numerical relations | Double and half (open); three more subtopics are locked for future work | 9 |

Each activity has nine challenges in three levels: Explorer, Builder and Creator. There are 108 challenges in total.

## Key design decisions

- **Age-based characters.** Adventurer (5–6), Pirate (7–8), Knight (9) and Wizard (10) set the difficulty.
- **Hints on request only.** The guide character, Draco, gives a hint only when the child presses a button.
- **Teacher mode behind a key.** Students cannot see the solutions or the teacher option. Teachers enter a key to open the guide and the solutions.
- **Privacy by design.** No accounts and no personal data beyond a play name. Progress is stored on the device and is erased when the child presses *Salir* (Exit).

## Requirements

- Java 21 and Maven 3.9+ (backend only)
- Go 1.24+ (Windows desktop program only)
- Any modern browser (to open the web game directly)

## Running it

**Web game only.** Open `web/CuisiLand.html` in a browser. No server is needed.

**Local server with the backend.**

```bash
cd java-backend
mvn spring-boot:run
```

Then open `http://localhost:8080`. Run the command from the `java-backend` folder.

**Backend tests.**

```bash
cd java-backend
mvn test
```

**Windows program.** See `java-backend/README.md` and `escritorio/COMPILAR.txt`. The web file must be copied to `escritorio/web/` before building the program.

## Repository structure

```
web/                 The game (CuisiLand.html) and its original images
java-backend/        Spring Boot backend, tests and API
escritorio/          Windows desktop program (Go)
herramientas/        Helper to generate the teacher key
docs/                Documentation (PDF and Markdown sources)
LEEME.md             Guide in Spanish
```

## Security and limits

- The teacher key is a light barrier. Anyone who reads the code can find the comparison, so it is not access control. The next step for real access control is Spring Security with login over HTTPS.
- The `/api/docente` endpoints have no login yet.
- The game keeps progress in the browser or in `%LOCALAPPDATA%\CuisiLand` (desktop program). The backend keeps student progress in memory.
- The Windows executable has not been tested on every Windows version. It must be regenerated after every change to `web/CuisiLand.html`.

## Documentation

- [Technical specification](docs/documento-tecnico.md): problem, scope, roles, architecture, business rules, functional and non-functional requirements.
- [Use cases and iteration plan](docs/casos-de-uso.md)
- [UML diagrams](docs/uml-clases.pdf)
- [Mockups](docs/mockups.pdf)
- [Technical manual](docs/manual-tecnico.md)
- [Operations manual (backup and restore)](docs/manual-operacion.md)
- [Validation record template](docs/validacion/plantilla-acta-validacion.md)

## Author

Joseph Villamizar · Tecnología en Desarrollo de Software Dual · UNAB
