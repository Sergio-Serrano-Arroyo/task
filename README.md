# Task List

Aplicación de consola para gestionar tareas organizadas por proyectos. Partía de un código con obsesión por los tipos primitivos (`long`, `String`, `Map<String, List<Task>>`) y lo he ido refactorizando hacia un modelo de dominio, añadiendo a la vez las nuevas funcionalidades.

## Comandos

- `add project <nombre>`: crea un proyecto.
- `add task <proyecto> <descripción>`: crea una tarea con ID automático.
- `add task <proyecto> --id <ID> <descripción>`: crea una tarea con un ID personalizado.
- `check <ID>` / `uncheck <ID>`: marca o desmarca una tarea.
- `deadline <ID> <fecha>`: asigna una fecha límite (formato `yyyy-MM-dd`).
- `today`: muestra las tareas pendientes cuya fecha límite es hoy.
- `delete <ID>`: elimina una tarea.
- `view by project`: tareas agrupadas por proyecto (sustituye al antiguo `show`).
- `view by date`: tareas agrupadas por fecha de creación.
- `view by deadline`: tareas agrupadas por fecha límite (las que no tienen, al final).
- `help` y `quit`.

El enunciado no decía cómo escribir un ID personalizado, así que elegí la opción `--id` justo después del proyecto. Un ID solo puede tener letras y dígitos, sin espacios ni caracteres especiales.

## Decisiones de modelado

Primero escribí pruebas de sistema que simulan la consola, para asegurarme de que el comportamiento original no se rompía. Después fui refactorizando y, antes de añadir cada funcionalidad nueva, refactoricé la parte que iba a tocar. El historial de commits sigue ese orden: pruebas, refactor y funcionalidad.

Las decisiones principales fueron estas:

- Sustituí los tipos primitivos por objetos de valor, para que el código hable el lenguaje del negocio y las validaciones estén dentro de esos objetos (por ejemplo, que un ID solo tenga letras y dígitos).
- Los métodos del dominio no reciben ni devuelven primitivos. Los primitivos solo aparecen en constructores, variables locales y campos privados. La excepción son los métodos que exige Java (`equals`, `hashCode` y `compareTo`).
- Cuando algo falla (tarea no encontrada, ID repetido...) el dominio lanza excepciones propias en vez de devolver `null` o un `boolean`.
- Cada comando de consola es una clase que implementa `Command`, y cada forma de ver las tareas es una clase que implementa `View`. Así, añadir un comando o una vista nueva es crear una clase y registrarla, sin tocar el resto del código.
- Separé los objetos con comportamiento (como `Task`) de los registros de datos (`TaskRecord`, `Text`), que solo sirven para sacar información hacia fuera y no tienen lógica.
- Los métodos que modifican el estado no devuelven nada, y los que consultan no modifican nada.

## Cómo se ha aislado la capa de infraestructura

El dominio y la aplicación no usan la consola ni nada de `java.io`. Dependen solo de dos interfaces que he definido yo:

- `Report`: dice qué hay que comunicar (un error, un listado...).
- `Calendar`: dice qué día es hoy.

Las implementaciones reales (`ConsoleReport` y `SystemCalendar`) están en el paquete `infrastructure`, que es donde sí se usan `String` y la consola. En esa capa:

- `CommandInterpreter` y las clases de `command` leen el texto escrito por el usuario y lo convierten en objetos del dominio (`new TaskId(texto)`, `new Day(texto)`). Si el texto no es válido, el dominio lanza una excepción y la consola decide qué mensaje mostrar.
- `ConsoleReport` recibe del dominio los registros de datos y los imprime.

Gracias a `Calendar` las pruebas no dependen del día real: usan un calendario falso que siempre devuelve la misma fecha.

## Objetos de valor y entidades principales

**Objetos de valor**

- `TaskId`: identificador de una tarea. Solo acepta letras y dígitos.
- `Description`: descripción de una tarea.
- `ProjectName`: nombre de un proyecto.
- `Day`: una fecha con formato `yyyy-MM-dd`, validada y comparable.
- `Deadline`: la fecha límite de una tarea, que puede no existir. "Sin fecha límite" es un valor más, y se ordena después de cualquier fecha.

**Entidades**

- `Task`: tiene ID, descripción, fecha de creación, fecha límite y estado. Su estado interno está oculto y se cambia con `check()`, `uncheck()` y `assignDeadline()`.
- `Project`: agrupa las tareas de un proyecto.
- `Projects`: conjunto de todos los proyectos. Busca las tareas por ID, genera los IDs automáticos y evita que se repitan.

**Casos de uso y vistas**

- `TaskManager`: realiza las operaciones de la aplicación y avisa de los errores a través de `Report`.
- `ByProjectView`, `ByDateView`, `ByDeadlineView` y `TodayView`: distintas formas de mostrar las tareas.

## Pruebas

- `ApplicationTest`: pruebas de sistema, que escriben comandos en una consola simulada y comprueban la salida completa.
- Pruebas unitarias del dominio (`TaskIdTest`, `DayTest`, `DeadlineTest`, `ProjectsTest` y las de las vistas) y de `TaskManager`, que usa un `Report` falso que solo guarda lo que se le comunica.

Se ejecutan con `mvn test` o desde IntelliJ.