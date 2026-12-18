# 🧩 Control Check 2 - DP1 2026-2027 - G2

> ### ⚠️ You can find the [English version here](README.en.md)

## 🧾 Descripción General

En este control trabajaremos con la aplicación de gestión de una escuela de ajedrez, a la que añadiremos la gestión de las reservas de sus aulas. La escuela organiza su actividad docente en torno a la clase `ChessCourse`, que representa un curso impartido por un profesor (`teacher`) a un grupo de dos o más alumnos (`students`) entre una fecha de inicio (`startDate`) y una de fin (`endDate`), con un número máximo de plazas (`maxStudents`). Cada miembro de la escuela (`SchoolMember`), ya sea profesor o alumno, se identifica mediante un nombre de usuario (`username`) y una contraseña (`password`) y dispone de una puntuación o `rating` que refleja su nivel de juego. En cada curso se juegan una serie de partidas de práctica entre sus alumnos (`practiceMatches`), representadas mediante la clase `ChessMatch`, cuyo estado se recoge en un tablero (`ChessBoard`) formado por un conjunto de piezas (`Piece`).

La novedad de este control son las aulas de la escuela, representadas mediante la clase `Classroom`. Cada aula tiene un nombre (`name`), una capacidad máxima de personas (`capacity`), una tarifa por hora en euros (`hourlyRate`) y un indicador de si dispone de tablero mural de demostración (`demoBoard`). Los profesores reservan las aulas mediante la clase `RoomBooking`: cada reserva corresponde a un aula (`classroom`), la realiza un miembro de la escuela (`bookedBy`), tiene un instante de inicio (`startTime`) y otro de fin (`endTime`) y un indicador de si ha sido cancelada (`cancelled`). Una reserva puede estar asociada a un curso (`course`) o no estarlo, por ejemplo, cuando el aula se reserva para una reunión o una sesión de análisis libre.

El diagrama UML que describe las clases y relaciones con las que vamos a trabajar es el siguiente:

```mermaid
---
config:
  layout: elk
  look: neo
---
classDiagram
direction LR
class SchoolMember {
  +String username
  +String password
  +Integer rating
}
class ChessMatch {
  +LocalDateTime start
  +LocalDateTime finish
  +Long turnDuration
  +Boolean drawAgreed
}
class ChessBoard {
  +Boolean whiteTurn
  +LocalDateTime currentTurnStart
  +Boolean jaque
}
class Piece {
  +PieceColor color
  +Boolean captured
}
class Position {
  +Integer x
  +Integer y
}
class PieceColor {
<<enumeration>>
  WHITE
  BLACK
}
class PieceType {
  +String name
  +Integer value
}
class ChessCourse {
  +String title
  +LocalDate startDate
  +LocalDate endDate
  +Integer maxStudents
}
class Classroom {
  +String name
  +Integer capacity
  +Double hourlyRate
  +Boolean demoBoard
}
class RoomBooking {
  +LocalDateTime startTime
  +LocalDateTime endTime
  +Boolean cancelled
}


ChessCourse "0..n" --> "1" SchoolMember : teacher
ChessCourse "0..n" --> "2..n" SchoolMember : students
ChessCourse "0..n" --> "0..n" ChessMatch : practiceMatches
RoomBooking "0..n" --> "1" Classroom : classroom
RoomBooking "0..n" --> "1" SchoolMember : bookedBy
RoomBooking "0..n" --> "0..1" ChessCourse : course
ChessMatch "0..n" --> "1" SchoolMember : requester
ChessMatch "0..n" --> "1" SchoolMember : acceptor
ChessMatch "0..n" --> "0..1" SchoolMember : resignedBy
ChessMatch "1" *--> "1" ChessBoard
ChessBoard "1" *--> "0..n" Piece
Piece "1" --> "1" Position : position
Piece "0..n" --> "1" PieceType : type

style Classroom stroke:blue,color:blue
style RoomBooking stroke:blue,color:blue
style ChessMatch stroke:blue,color:blue
style ChessBoard stroke:blue,color:blue
style Piece stroke:blue,color:blue
style Position stroke:blue,color:blue
style PieceColor stroke:blue,color:blue
style PieceType stroke:blue,color:blue
style SchoolMember stroke:blue,color:blue
style ChessCourse stroke:blue,color:blue
```

En este control **todas las clases del diagrama se proporcionan ya mapeadas** como entidades JPA, incluyendo sus atributos y relaciones, y el script de inicialización de la base de datos ya contiene datos de ejemplo de todas ellas.

---

## 🧪 Instrucciones

La primera tarea en este control será clonar este repositorio. Si está utilizando los ordenadores del aula, tendrá que autenticarse con GitHub. En Enseñanza Virtual se incluye un documento de ayuda que explica cómo configurar la autenticación. A continuación, deberá importar el proyecto en su entorno de desarrollo preferido y comenzar a trabajar en los ejercicios que se detallan más abajo.

La funcionalidad implementada en cada uno de los ejercicios será validada mediante pruebas unitarias. Las pruebas de backend pueden ejecutarse desde su IDE o utilizando:

```bash
./mvnw test
```

Los Tests 1 y 4 valen **2 puntos** cada uno, y los Tests 2 y 3 valen **3 puntos** cada uno. El número de casos de prueba varía de un ejercicio a otro. Su nota en cada ejercicio dependerá del porcentaje de tests de dicho ejercicio que pasan (no fallan). Por ejemplo, si pasan el 50% de los tests de un ejercicio, su nota en el ejercicio será la mitad de sus puntos.

### 📤 Envío

La entrega de este control se realizará en **dos pasos**:

1. **Suba la actividad en la plataforma EV asociada al control, proporcionando como texto la URL de su repositorio personal.** Puede hacerlo al inicio de la sesión.
2. **Realice un único `git push` a su repositorio individual** (el que contiene este documento) una vez que haya completado todos los ejercicios.

Recuerde que **debe hacer `push` de su trabajo antes de cerrar sesión en el ordenador y abandonar el aula**; de lo contrario, su intento será calificado como no entregado.

### ⚠️ Notas importantes

1. **No cambie los nombres de las clases, los nombres de los métodos, los tipos de retorno ni los parámetros** que se indican en el enunciado. Las pruebas dependen de que las firmas sean exactamente las mismas.
2. **No modifique las pruebas unitarias** (salvo la clase de pruebas que se le pide escribir en el Test 3). Cualquier cambio local en las pruebas será ignorado; su repositorio se volverá a evaluar desde cero.
3. Mientras los ejercicios no estén completos, **algunas pruebas fallarán**; esto es lo esperado.
4. **El uso de Git forma parte de la evaluación.** No se permite pedir ayuda sobre el uso de Git o GitHub.
5. Los proyectos que **no compilen o no arranquen** Spring recibirán **0 puntos**.
6. Los ejercicios son **independientes**: puede resolverlos en cualquier orden. Es recomendable realizar un commit cada vez que se resuelva un ejercicio.
7. **La nota que muestra GitHub durante el control es provisional.** Los puntos del Test 2 aparecen como pendientes y se califican después del cierre del control.

---

# Política de uso de IA

En este repositorio no está permitido el uso de herramientas de inteligencia artificial generativa, asistentes de programación, chatbots basados en modelos de lenguaje, o agentes autónomos, salvo que el profesorado lo autorice explícitamente para una actividad concreta. Únicamente se permite el uso de herramientas de autocompletado asistido por IA basado en GitHub Copilot.

Esta restricción incluye, entre otras herramientas, el chat y los agentes de GitHub Copilot, ChatGPT, Claude, Gemini, Codeium, Tabnine, Continue, Cursor, Windsurf, Cline, Roo Code y modelos de lenguaje ejecutados localmente.

El alumnado debe ser capaz de producir, comprender, explicar, depurar y justificar todo el código entregado. El profesorado podrá solicitar una explicación oral, una modificación en directo o la reproducción supervisada de cualquier parte del trabajo entregado.

---

## 🧩 Test 1 – Consulta de las aulas disponibles (2 puntos)

Modifique la consulta personalizada asociada al método `findAvailableClassrooms` del repositorio `ClassroomRepository` (alojado en el paquete `es.us.dp1.g2_26_27.control_check_2.booking`), sin modificar su signatura:

```java
List<Classroom> findAvailableClassrooms(Integer minCapacity, LocalDateTime from, LocalDateTime to)
```

La consulta debe devolver las aulas que están **disponibles** durante el intervalo que empieza en `from` y termina en `to`. Un aula está disponible si se cumplen todas estas condiciones:

- Su capacidad (`capacity`) es **mayor o igual** que `minCapacity`.
- No tiene ninguna reserva **no cancelada** que se **solape** con el intervalo. Una reserva se solapa con el intervalo si empieza antes de `to` y termina después de `from`. Por tanto, una reserva que termina exactamente en `from`, o que empieza exactamente en `to`, **no** se solapa con el intervalo.
  Se tienen en cuenta tanto los solapes **totales** como los **parciales**. Por ejemplo, con un intervalo de 10:00 a 12:00, se solapan con él:
  - una reserva de 9:00 a 10:30, que empieza antes del intervalo y termina dentro de él;
  - una reserva de 11:30 a 13:00, que empieza dentro del intervalo y termina después de él;
  - una reserva de 10:30 a 11:00, que está contenida en el intervalo;
  - una reserva de 9:00 a 13:00, que contiene el intervalo completo.
- Las reservas canceladas (`cancelled` es verdadero) y las reservas de otras aulas no se tienen en cuenta.

Las aulas deben devolverse ordenadas por capacidad de menor a mayor y, en caso de empate, por nombre (`name`) en orden alfabético.

Por ejemplo, supongamos estas aulas y reservas, todas del mismo día:

| Aula | Capacidad | Reservas |
|---|---|---|
| `Capablanca` | 12 | 10:00 – 12:00 |
| `Tal` | 6 | — |
| `Polgar` | 20 | 08:00 – 10:00 |
| `Kasparov` | 8 | 11:00 – 13:00 (cancelada) |
| `Fischer` | 10 | 11:30 – 12:30 y 15:00 – 16:00 |

Entonces `findAvailableClassrooms(8, <ese día a las 10:00>, <ese día a las 12:00>)` debe devolver las aulas `Kasparov` y `Polgar`, en ese orden: `Capablanca` y `Fischer` tienen una reserva que se solapa con el intervalo, `Tal` no tiene capacidad suficiente, la reserva de `Polgar` termina justo cuando empieza el intervalo y la de `Kasparov` está cancelada.

> Nota: para comprobar que un aula no tiene ninguna reserva que cumpla una condición puede usar en JPQL una subconsulta con `NOT EXISTS (SELECT ... FROM RoomBooking b WHERE ...)`.

---

## 🧩 Test 2 – Diseño del planificador semanal de aulas (3 puntos)

Para organizar el horario semanal de las aulas, la escuela usa un planificador en el que los profesores reservan franjas de una hora. Para ello se proporcionan, en el paquete `es.us.dp1.g2_26_27.control_check_2.booking.planner`, las siguientes clases:

- `Slot`: una franja semanal de una hora en un aula. Por ejemplo, `new Slot("Capablanca", DayOfWeek.MONDAY, 10)` es la franja del aula `Capablanca` los lunes de 10:00 a 11:00. Su método `toString()` devuelve, por ejemplo, `Capablanca/MONDAY/10`.
- `Timetable`: el horario, que guarda qué profesor ha reservado cada franja. Ya está implementada y ofrece los métodos `teacherAt(slot)` (el profesor que ha reservado la franja, o `null` si está libre), `isBooked(slot)`, `assign(slot, teacher)` y `release(slot)`. Estos métodos no comprueban si la franja está libre o reservada: por ejemplo, `assign` sustituye al profesor de una franja que ya estaba reservada.
- `WeeklyPlanner`: el planificador. Debe implementar sus métodos públicos sin cambiar su signatura. Sus métodos `whoBooked` y `bookedSlots`, que permiten consultar el horario, ya están implementados.

### Requisito – Operaciones que se pueden deshacer y rehacer

El planificador ofrece tres operaciones sobre el horario:

| Operación | Efecto | Precondiciones | Descripción en el historial |
|---|---|---|---|
| `book(slot, teacher)` | reserva la franja `slot` para el profesor `teacher` | `slot` debe estar libre | `book Capablanca/MONDAY/10 teacher1` |
| `cancel(slot)` | libera la franja `slot` | `slot` debe estar reservada | `cancel Capablanca/MONDAY/10` |
| `move(from, to)` | traslada la reserva de la franja `from` a la franja `to`, para el mismo profesor | `from` debe estar reservada y `to` debe estar libre | `move Capablanca/MONDAY/10 -> Tal/FRIDAY/18` |

Si no se cumple la precondición de una operación, debe lanzarse una `IllegalStateException` sin cambiar nada.

Además, el planificador debe permitir:

- **Deshacer** (`undo()`) la última operación realizada que no se haya deshecho, dejando el horario como estaba antes de ella. Por ejemplo, al deshacer una cancelación, la franja vuelve a estar reservada por el mismo profesor que la tenía.
- **Rehacer** (`redo()`) la última operación deshecha. Cuando se realiza una operación nueva, ya no se puede rehacer ninguna de las operaciones deshechas anteriormente.
- Consultar el **historial** (`getHistory()`): la lista de las descripciones de las operaciones realizadas y no deshechas, de la más antigua a la más reciente, con el formato de la tabla anterior.

Si no hay ninguna operación que deshacer o rehacer, `undo()` y `redo()` deben lanzar una `IllegalStateException`. Las operaciones rechazadas (es decir, las que lanzan una excepción) no se registran en el historial ni impiden rehacer las operaciones deshechas.

> **Atención:** también debe implementar la regla de que una operación nueva impide rehacer las operaciones deshechas anteriormente, y de que una operación rechazada no lo impide. Se comprueba en un test aparte, `test2NewOperationDiscardsTheOperationsUndone`, que puntúa por separado (véase más abajo cómo se evalúa el ejercicio).

Por ejemplo, siendo `A = Capablanca/MONDAY/10`, `B = Capablanca/MONDAY/11` y `C = Tal/FRIDAY/18` tres franjas libres, tras `book(A, "teacher1")`, `book(B, "teacher2")`, `move(A, C)` y `cancel(B)`, el historial es:

```
book Capablanca/MONDAY/10 teacher1
book Capablanca/MONDAY/11 teacher2
move Capablanca/MONDAY/10 -> Tal/FRIDAY/18
cancel Capablanca/MONDAY/11
```

Una llamada a `undo()` vuelve a reservar `B` para `teacher2`; otra llamada a `undo()` devuelve la reserva de `teacher1` de `C` a `A`, y el historial queda solo con las dos primeras líneas. Una llamada a `redo()` vuelve a trasladar la reserva a `C` y añade de nuevo la línea `move ...` al historial.

Está previsto que en el futuro se añadan operaciones nuevas (por ejemplo, intercambiar dos reservas) y que estas también se puedan deshacer y rehacer. Esos cambios deben poder hacerse sin modificar el código de las demás operaciones ni el mecanismo de deshacer y rehacer de `WeeklyPlanner`.

### Qué se pide

Decida cuál de los patrones de diseño vistos en clase es el más adecuado, aplíquelo e implemente la funcionalidad. Puede crear todas las clases e interfaces que necesite en el paquete `es.us.dp1.g2_26_27.control_check_2.booking.planner`. **Debe declarar su decisión** con las anotaciones de la librería [jpatterns](https://github.com/gii-is-DP1/jpatterns/blob/master/docs/es/README.md) (paquete `org.jpatterns.gof`, ya incluida en el proyecto):

- Anote `WeeklyPlanner` con la anotación del rol que desempeña en el patrón elegido (`@XxxPattern.Yyy`). Si desempeña varios roles, basta con anotar uno de ellos.
- Anote cada clase o interfaz que añada con el rol que desempeña en el patrón. No use enumerados, clases anónimas ni expresiones lambda para ellas.

El ejercicio se evalúa así:

- **Requisito previo: comportamiento.** Los tests usan solo los métodos públicos de `WeeklyPlanner` y comprueban que las operaciones, deshacer, rehacer y el historial funcionan como se ha descrito, sea cual sea el diseño. **Si no funcionan correctamente, su nota es 0**, aunque el diseño sea el adecuado. La regla de que una operación nueva impide rehacer las operaciones deshechas no forma parte de este requisito previo.
- Si el requisito previo se cumple, su nota se reparte así:
  - **Operación nueva y rehacer (20%)**: una operación nueva impide rehacer las operaciones deshechas anteriormente, y una operación rechazada no lo impide. Lo comprueba el test `test2NewOperationDiscardsTheOperationsUndone`, que se le proporciona.
  - **Decisión (40%)**: el patrón declarado es el adecuado para el requisito. `WeeklyPlanner` está anotado con un rol de ese patrón y tiene un atributo cuyo tipo es el tipo abstracto, o una colección (o un array) de elementos de ese tipo, y al menos una clase anotada con el rol concreto implementa o extiende ese tipo abstracto.
  - **Aplicación del patrón (40%)**: los tests localizan sus clases a partir de las anotaciones (no de sus nombres) y comprueban que cada una desempeña realmente su rol en el patrón. Esta parte solo puntúa si el patrón elegido es el adecuado.

**El fichero `Test2.java` que se le proporciona contiene solo los tests de comportamiento.** La decisión y la aplicación del patrón se evalúan con tests adicionales que no se le proporcionan y que sustituirán a `Test2.java` al corregir. Por tanto, antes de entregar solo podrá comprobar que el comportamiento es correcto: que pasen los tests de `Test2.java` no significa que su diseño sea el adecuado.

---

## 🧩 Test 3 – Pruebas de un algoritmo de cálculo del precio de una reserva (3 puntos)

Las reservas de las aulas se facturan a los profesores externos que imparten cursos en la escuela. En este ejercicio crearemos un conjunto de casos de prueba que permitan comprobar que el algoritmo que calcula el precio de una reserva funciona correctamente.

La interfaz del algoritmo es `BookingPriceCalculator`, que se encuentra en el paquete `es.us.dp1.g2_26_27.control_check_2.booking.pricing`. El método que realiza el cálculo tiene la siguiente signatura:

```java
double price(double hourlyRate, LocalDateTime start, LocalDateTime end) throws InvalidBookingException
```

Recibe la tarifa por hora del aula (`hourlyRate`) y los instantes de inicio (`start`) y fin (`end`) de la reserva, y devuelve su precio:

- Se cobra **cada hora empezada** a la tarifa por hora: una reserva de 2 horas cuesta 2 horas, pero una de 1 hora y 30 minutos también cuesta 2 horas.
- Las reservas que empiezan en **sábado o domingo** tienen un **recargo del 50%**.
- Las reservas en las que se cobran **4 horas o más** tienen un **descuento del 20%** sobre el total.
- Si `end` no es posterior a `start` (incluido el caso en que la reserva empieza y termina en el mismo instante), o si la reserva no empieza y termina el mismo día, el algoritmo debe lanzar una excepción de tipo `InvalidBookingException`.

Por ejemplo, con una tarifa de `20.0` euros por hora, una reserva del miércoles `2026-12-16` de 10:00 a 11:30 cuesta `40.0`; una reserva del sábado `2026-12-19` de 10:00 a 11:00 cuesta `30.0`; y una reserva del miércoles `2026-12-16` de 9:00 a 13:00 cuesta `64.0`. Una reserva del miércoles `2026-12-16` de 12:00 a 10:00, o de 10:00 a 10:00 (empieza y termina en el mismo instante), lanza una `InvalidBookingException`.

Se proporcionan varias implementaciones del algoritmo. Modifique la clase de pruebas `BookingPriceCalculatorTest`, que se encuentra en la carpeta `src/test/java/es/us/dp1/g2_26_27/control_check_2/pricing`, y especifique tantos métodos con casos de prueba como considere necesarios para validar el correcto funcionamiento del algoritmo. La clase tiene un atributo de tipo `BookingPriceCalculator` llamado `calculator`: use dicho atributo como sujeto bajo prueba en todos sus métodos de prueba.

Su implementación del test no debe usar mocks, ni anotaciones de pruebas de Spring (`@DataJpaTest`, `@SpringBootTest`, etc.), ni tests parametrizados, y todos los métodos anotados con `@Test` deben ser sin parámetros. Para las comprobaciones, use los métodos de aserción de JUnit (`assertEquals`, `assertThrows`, etc.) y no la instrucción `assert` de Java.

---

## 🧩 Test 4 – Agenda de un aula en la API (2 puntos)

Se desea ofrecer a los clientes de la API la agenda de un aula, cuya estructura es distinta a la del modelo: en lugar de los objetos `RoomBooking` completos, la agenda contiene solo las reservas vigentes del aula, con el nombre de usuario del profesor y el título del curso, e incluye un dato calculado, el número total de horas reservadas.

Cree un método en el controlador `ClassroomController` (alojado en el paquete `es.us.dp1.g2_26_27.control_check_2.booking`) que responda a peticiones tipo GET en la URL:

```
http://localhost:8080/api/v1/classrooms/X/agenda
```

donde X es el id del aula. La respuesta debe ser un objeto JSON con exactamente los siguientes atributos:

| Atributo | Valor |
|---|---|
| `classroom` | El nombre del aula |
| `capacity` | La capacidad del aula |
| `bookings` | La lista de las reservas **no canceladas** del aula, **ordenadas por su instante de inicio** de la más temprana a la más tardía. Cada reserva es un objeto JSON con exactamente los atributos `start` (instante de inicio), `end` (instante de fin), `teacher` (nombre de usuario de quien la realizó) y `course` (título del curso, o `null` si la reserva no está asociada a ningún curso) |
| `bookedHours` | El número total de horas de las reservas no canceladas del aula, con decimales (por ejemplo, una reserva de 10:00 a 11:30 cuenta 1.5 horas) |

Por ejemplo, para el aula con id 1 de los datos de ejemplo, la API debe devolver:

```json
{
  "classroom": "Capablanca",
  "capacity": 12,
  "bookings": [
    { "start": "2026-12-12T09:00:00", "end": "2026-12-12T10:00:00", "teacher": "teacher1", "course": "Openings for beginners" },
    { "start": "2026-12-14T10:00:00", "end": "2026-12-14T12:00:00", "teacher": "teacher1", "course": "Openings for beginners" },
    { "start": "2026-12-15T16:00:00", "end": "2026-12-15T19:30:00", "teacher": "teacher2", "course": null }
  ],
  "bookedHours": 6.5
}
```

La respuesta no debe incluir ningún otro dato del aula o de las reservas (como sus ids, la tarifa por hora o el indicador de cancelación). Además, la signatura del método debe declarar un tipo de respuesta concreto: no se admite devolver una entidad, un tipo cuyos atributos referencien entidades (como `SchoolMember`, `ChessCourse` o `RoomBooking`), ni una estructura genérica construida a mano, como un `Map`, un `String` o un `JsonNode`. Puede crear en el paquete `es.us.dp1.g2_26_27.control_check_2.booking` todas las clases que necesite. Si no existe un aula con el id indicado, se debe devolver el código de estado **404 (NOT_FOUND)**. Los métodos `findById` y `findBookings` de `ClassroomService` permiten obtener el aula y todas sus reservas (incluidas las canceladas); `findById` lanza la excepción `ResourceNotFoundException`, que se traduce automáticamente en ese código de estado.
