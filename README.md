# Task List: del código obsesionado con primitivos a un modelo de dominio

Aplicación de consola para gestionar tareas por proyectos. El punto de partida
usaba `long`, `String`, `Map<String, List<Task>>` y la consola por todas partes.
El proyecto se ha evolucionado con ciclos *pruebas → refactorización → funcionalidad*
(el historial de commits los refleja) hasta tener un dominio expresivo y aislado de la entrada/salida.

## Cómo ejecutarlo

```
./run                 # empaqueta y arranca la aplicación
mvn test              # ejecuta las pruebas
```

## Comandos

| Comando | Descripción |
|---|---|
| `add project <nombre>` | Crea un proyecto |
| `add task <proyecto> <descripción>` | Crea una tarea con ID secuencial (1, 2, 3...) |
| `add task <proyecto> --id <ID> <descripción>` | Crea una tarea con un ID personalizado |
| `check <ID>` / `uncheck <ID>` | Marca o desmarca una tarea |
| `deadline <ID> <fecha>` | Asigna una fecha límite (formato `yyyy-MM-dd`) |
| `today` | Tareas pendientes cuya fecha límite es hoy |
| `delete <ID>` | Elimina la tarea |
| `view by project` | Tareas agrupadas por proyecto (antiguo `show`) |
| `view by date` | Tareas agrupadas por fecha de creación (de más antigua a más reciente) |
| `view by deadline` | Tareas agrupadas por fecha límite; las que no tienen, al final |
| `help` / `quit` | Ayuda / salir |

Decisiones sobre la especificación:

- **Sintaxis del ID personalizado**: el enunciado no la fija; se ha elegido `--id <ID>` justo
  después del proyecto. Un ID solo admite letras y dígitos (`[A-Za-z0-9]+`): sin espacios ni
  caracteres especiales. Los IDs son únicos en toda la aplicación. Los IDs secuenciales saltan los que ya
  estén ocupados por uno personalizado y no se reutilizan al borrar una tarea.
- **`show` desaparece**: `view by project` lo sustituye con el mismo formato de salida.
- **Dentro de cada grupo** de `view by date` y `view by deadline`, las tareas salen por proyecto y orden de alta.
- **Errores de entrada** (ID o fecha inválidos, argumentos que faltan, vista desconocida)
  se informan por consola en lugar de lanzar una excepción.

## Arquitectura

```
com.codurance.training.tasks
├── TaskList                 punto de entrada (monta las piezas y ejecuta el bucle de lectura)
├── domain                   modelo de negocio, sin primitivos en sus métodos
│   ├── TaskId, Description, ProjectName, Day, Deadline   objetos de valor
│   ├── Task, Project, Projects                           entidades / colección raíz
│   ├── Calendar                                          abstracción del tiempo (puerto)
│   └── view  View, ByProjectView, ByDateView, ByDeadlineView, TodayView
├── application              casos de uso
│   ├── TaskManager          comandos y consultas del negocio
│   └── Report               puerto de salida (lo que el negocio necesita contar)
├── record                   registros de datos (DTO) para salir hacia la infraestructura
└── infrastructure           consola y reloj del sistema (aquí sí hay primitivos)
    ├── CommandInterpreter, ViewCatalog, ConsoleReport, ConsoleMessages, SystemCalendar
    └── command              un objeto Command por comando de consola
```

### Cómo se ha aislado la infraestructura

- El dominio y la aplicación **no importan nada de `java.io`** ni conocen la consola. Dependen de
  dos abstracciones propias: `Report` (qué hay que comunicar) y `Calendar` (qué día es hoy).
  `ConsoleReport` y `SystemCalendar` las implementan en `infrastructure` (inversión de dependencias).
- Toda la conversión de texto a dominio se hace en la capa de consola: los comandos reciben `String`,
  construyen objetos de valor (`new TaskId(texto)`, `new Day(texto)`) y llaman a `TaskManager`.
  Los textos inválidos lanzan `InvalidTaskIdException` o `InvalidDayException`, y la consola decide el mensaje.
- Hacia fuera, el dominio entrega registros inmutables de solo lectura (`TaskRecord`, `SectionRecord`,
  `ListingRecord`, `Text`) que `ConsoleReport` imprime. Esos registros no tienen lógica de negocio.

### Regla de la frontera de primitivos

Ningún método del dominio ni de la aplicación recibe o devuelve un primitivo ni una colección estándar:
estos solo aparecen como parámetros de constructores, variables locales o campos privados
(por ejemplo `Projects.lastId`, `Task.done` o el `Map` interno de `Project`). Las únicas excepciones son los
métodos exigidos por el lenguaje (`equals`, `hashCode`, `compareTo`). Las colecciones se exponen como
tipos del dominio (`Projects` y `Project` implementan `Iterable`). Los datos salen como objeto `Text` o como
registro, y los casos de "no encontrado" o "duplicado" se comunican con excepciones de dominio
(`TaskNotFoundException`, `ProjectNotFoundException`, `DuplicateTaskIdException`) en lugar de devolver
`null` o `boolean`.

### Objetos de valor y entidades identificadas

- **`TaskId`**: valida el formato (letras y dígitos) y es la clave de identidad.
- **`Description`, `ProjectName`**: encapsulan los textos del negocio, con igualdad por valor.
- **`Day`**: fecha con formato ISO validado, comparable.
- **`Deadline`**: fecha límite opcional. "Sin fecha límite" es un valor del propio concepto, se ordena
  después de cualquier fecha y se iguala por valor.
- **`Task`**: entidad con identificador, descripción, fecha de creación, fecha límite y estado. Oculta su estado:
  se manipula con `check()`, `uncheck()` y `assignDeadline(...)`.
- **`Project` / `Projects`**: `Project` agrupa tareas; `Projects` es la raíz del agregado y localiza tareas por ID
  en todos los proyectos, genera los IDs secuenciales y garantiza que no se repitan.

### Principios aplicados

- **Separación entre objetos y registros**: `Task` o `Day` tienen comportamiento y no exponen primitivos;
  `TaskRecord` o `Text` son estructuras de datos sin lógica.
- **CQS**: los métodos de `TaskManager` que cambian el estado no devuelven nada; las consultas
  (`View.arrange`, `Task.deadline`) no modifican nada.
- **Abierto/cerrado**: añadir una forma de visualizar tareas es crear una clase que implemente `View` y
  registrarla en `ViewCatalog`. Añadir un comando es crear un `Command` y registrarlo en `CommandInterpreter`.
  No hay que tocar la lógica existente.
- **Responsabilidad única**: leer líneas (`TaskList`), interpretar comandos (`CommandInterpreter` y `command`),
  casos de uso (`TaskManager`), reglas del negocio (`domain`) y presentación (`ConsoleReport`) están separados.
- **Inversión de dependencias y segregación de interfaces**: `Report` y `Calendar` son interfaces pequeñas
  definidas por el negocio.

## Pruebas

- `ApplicationTest`: **pruebas de sistema** por consola (entrada y salida de texto completas, con un calendario
  fijo). Se escribieron antes de refactorizar y fijan el comportamiento original; después se ampliaron con cada
  funcionalidad.
- Pruebas unitarias rápidas y aisladas del dominio (`TaskIdTest`, `DayTest`, `DeadlineTest`, `ProjectsTest`,
  vistas) y de la aplicación (`TaskManagerTest`, con un `Report` que solo registra lo que se le pide comunicar).

## Historial de trabajo

1. Importación del proyecto base y refactor mínimo para poder inyectar entrada/salida.
2. **Pruebas de sistema** que fijan el comportamiento actual.
3. **Refactor**: modelo de dominio sin primitivos + infraestructura aislada; pruebas unitarias.
4. **Refactor**: comandos de consola como objetos `Command`.
5. **Funcionalidades**, cada una con su refactor previo cuando hacía falta: `deadline` → `today` →
   IDs personalizables → `delete` → fecha de creación → `view by project/date/deadline`.
