# 📘 Chuleta de Consultas Complejas JPQL (Spring Data JPA)

> **Regla de oro en JPQL:** se usan los **nombres de las clases y atributos de Java** (respetando mayúsculas/minúsculas), **nunca** los nombres de tablas ni columnas de SQL.

---

## 1. Esqueleto básico y reglas rápidas

```java
@Query("SELECT DISTINCT e FROM Entidad e "
     + "WHERE e.atributo >= :minValor "
     + "  AND e.activo = TRUE "
     + "  AND e.campoOpcional IS NOT NULL "
     + "ORDER BY e.orden1 ASC, e.orden2 DESC")
List<Entidad> findEjemplo(Integer minValor);
```

- **Parámetros:** usa `:nombreParametro` (o `?1`, `?2` posicionales). Si el nombre del parámetro en Java coincide, en Spring Boot 3 funciona directamente; si da error de binding, añade `@Param("nombre")` (comprueba si el enunciado permite tocar la signatura).
- **Booleanos:** `TRUE` / `FALSE` (o `true` / `false`).
- **Nulos:** siempre `IS NULL` o `IS NOT NULL` (nunca `= NULL` ni `<> NULL`).
- **Distinto:** `<>` o `!=`.
- **Evitar repetidos al hacer `JOIN` con colecciones (`@OneToMany` / `@ManyToMany`):** usa `SELECT DISTINCT e`.

---

## 2. Solapamiento de intervalos de fechas/horas (Reservas, citas, turnos)

Dos intervalos `[startA, endA]` y `[startB, endB]` **se solapan** si:
- **Solape estricto** (tocarse en los extremos NO solapa, ej. 08:00–10:00 y 10:00–12:00):
  ```sql
  b.startTime < :to AND b.endTime > :from
  ```
- **Solape inclusivo** (tocarse en los extremos SÍ solapa):
  ```sql
  b.startTime <= :to AND b.endTime >= :from
  ```

### Esqueleto resuelto: Recursos disponibles (sin reserva activa solapada)
```java
@Query("SELECT c FROM Classroom c "
     + "WHERE c.capacity >= :minCapacity "
     + "  AND NOT EXISTS ("
     + "    SELECT b FROM RoomBooking b "
     + "    WHERE b.classroom = c "
     + "      AND b.cancelled = FALSE "
     + "      AND b.startTime < :to "
     + "      AND b.endTime > :from"
     + "  ) "
     + "ORDER BY c.capacity ASC, c.name ASC")
List<Classroom> findAvailableClassrooms(Integer minCapacity, LocalDateTime from, LocalDateTime to);
```

### Variante: Recursos que SÍ tienen al menos una reserva solapada
Cambia `NOT EXISTS` por `EXISTS`.

---

## 3. Cuantificación universal: "ninguno cumple X" / "todos cumplen X"

En JPQL, casi cualquier condición de tipo *"que no tenga ningún..."* o *"que todos sus ... cumplan P"* se resuelve con `NOT EXISTS`:
- **"Ningún hijo cumple P"** → `NOT EXISTS (SELECT h FROM Hijo h WHERE h.padre = p AND P)`
- **"Todos sus hijos cumplen P"** → equivale a *"no existe ningún hijo que NO cumpla P"*:
  `NOT EXISTS (SELECT h FROM Hijo h WHERE h.padre = p AND NOT (P))`
  *(Si además debe tener al menos un hijo, añade `AND EXISTS (SELECT h FROM Hijo h WHERE h.padre = p)`).*

### Ejemplo: Cursos donde TODAS las partidas de práctica han terminado
```java
@Query("SELECT c FROM ChessCourse c "
     + "WHERE c.practiceMatches IS NOT EMPTY "
     + "  AND NOT EXISTS ("
     + "    SELECT m FROM ChessCourse c2 JOIN c2.practiceMatches m "
     + "    WHERE c2 = c AND m.finish IS NULL"
     + "  )")
List<ChessCourse> findCoursesWithAllMatchesFinished();
```

---

## 4. `JOIN` vs `LEFT JOIN` (¡muy importante!)

- **`JOIN` (INNER JOIN):** descarta las entidades que **no** tienen elementos relacionados.
- **`LEFT JOIN`:** mantiene las entidades aunque **no** tengan elementos relacionados (sus campos salen `NULL` y `COUNT(b)` devuelve `0`).

### Ejemplo A: Entidades SIN ninguna relación asociada (`LEFT JOIN ... IS NULL`)
```java
// Aulas que no tienen ninguna reserva registrada
@Query("SELECT c FROM Classroom c "
     + "LEFT JOIN RoomBooking b ON b.classroom = c "
     + "WHERE b IS NULL")
List<Classroom> findClassroomsWithoutAnyBooking();
```
*(También se puede hacer con `NOT EXISTS (SELECT b FROM RoomBooking b WHERE b.classroom = c)`, que suele ser más claro y seguro).*

### Ejemplo B: Contar elementos relacionados incluyendo los que tienen 0 (`LEFT JOIN` + `GROUP BY`)
```java
// Número de reservas no canceladas por aula (incluyendo aulas con 0 reservas)
@Query("SELECT c, COUNT(b) FROM Classroom c "
     + "LEFT JOIN RoomBooking b ON b.classroom = c AND b.cancelled = FALSE "
     + "GROUP BY c "
     + "ORDER BY COUNT(b) DESC, c.name ASC")
List<Object[]> countActiveBookingsPerClassroom();
```
> **Ojo:** en un `LEFT JOIN`, el filtro sobre la tabla derecha (`b.cancelled = FALSE`) va en el **`ON`**, **no** en el `WHERE`. Si lo pones en el `WHERE`, las aulas sin reservas (donde `b` es `NULL`) desaparecen y se convierte en un `INNER JOIN`.

---

## 5. Agregaciones: `GROUP BY` y `HAVING`

- `WHERE` filtra **filas individuales antes** de agrupar.
- `HAVING` filtra **grupos después** de aplicar `COUNT`, `SUM`, `AVG`, `MAX`, `MIN`.

### Esqueleto resuelto: Filtrar por número de ocurrencias o suma
```java
// Profesores que han realizado al menos :minBookings reservas no canceladas
@Query("SELECT b.bookedBy FROM RoomBooking b "
     + "WHERE b.cancelled = FALSE "
     + "GROUP BY b.bookedBy "
     + "HAVING COUNT(b) >= :minBookings "
     + "ORDER BY COUNT(b) DESC")
List<SchoolMember> findActiveTeachers(Long minBookings);
```

### Contar distintos (`COUNT(DISTINCT ...)`)
```java
// Profesores que han reservado al menos 2 aulas distintas
@Query("SELECT b.bookedBy FROM RoomBooking b "
     + "WHERE b.cancelled = FALSE "
     + "GROUP BY b.bookedBy "
     + "HAVING COUNT(DISTINCT b.classroom) >= 2")
List<SchoolMember> findTeachersUsingMultipleClassrooms();
```

### Media / Suma con filtro en `HAVING`
```java
// Cursos cuya media de rating de alumnos supera :minRating
@Query("SELECT c FROM ChessCourse c JOIN c.students s "
     + "GROUP BY c "
     + "HAVING AVG(s.rating) >= :minRating "
     + "ORDER BY AVG(s.rating) DESC")
List<ChessCourse> findHighLevelCourses(Double minRating);
```

---

## 6. `CASE WHEN` para puntuaciones, rankings y conteos condicionales

Muy típico en exámenes de DP1 (fíjate en `ChessCourseRepository` de este proyecto).

### Ejemplo A: Ranking de puntos con `SUM(CASE WHEN ...)`
```java
@Query("SELECT s, SUM(CASE "
     + "  WHEN m.drawAgreed = TRUE THEN 1 "
     + "  WHEN m.resignedBy IS NOT NULL AND m.resignedBy <> s THEN 2 "
     + "  ELSE 0 END) "
     + "FROM ChessCourse c JOIN c.students s JOIN c.practiceMatches m "
     + "WHERE c.id = :courseId "
     + "  AND m.finish IS NOT NULL "
     + "  AND (m.requester = s OR m.acceptor = s) "
     + "GROUP BY s "
     + "ORDER BY 2 DESC")
List<Object[]> findStudentPoints(Integer courseId);
```

### Ejemplo B: Contar cuántos cumplen una condición dentro de un grupo
```java
// Para cada aula: [Classroom, totalReservas, reservasCanceladas]
@Query("SELECT b.classroom, COUNT(b), "
     + "       SUM(CASE WHEN b.cancelled = TRUE THEN 1 ELSE 0 END) "
     + "FROM RoomBooking b "
     + "GROUP BY b.classroom")
List<Object[]> findBookingStatsByClassroom();
```

---

## 7. Subconsultas con `MAX`, `MIN`, `AVG` (Comparar con el máximo o la media)

### Ejemplo A: Entidades por encima de la media
```java
// Aulas con capacidad estrictamente superior a la media de todas las aulas
@Query("SELECT c FROM Classroom c "
     + "WHERE c.capacity > (SELECT AVG(c2.capacity) FROM Classroom c2) "
     + "ORDER BY c.capacity DESC")
List<Classroom> findAboveAverageCapacityClassrooms();
```

### Ejemplo B: Entidad(es) con el valor máximo (gestiona empates automáticamente)
```java
// Aulas con la tarifa por hora más cara
@Query("SELECT c FROM Classroom c "
     + "WHERE c.hourlyRate = (SELECT MAX(c2.hourlyRate) FROM Classroom c2)")
List<Classroom> findMostExpensiveClassrooms();
```

### Ejemplo C: Entidad con el máximo de un `COUNT` (con `>= ALL`)
```java
// Aula(s) con mayor número de reservas no canceladas
@Query("SELECT b.classroom FROM RoomBooking b "
     + "WHERE b.cancelled = FALSE "
     + "GROUP BY b.classroom "
     + "HAVING COUNT(b) >= ALL ("
     + "  SELECT COUNT(b2) FROM RoomBooking b2 "
     + "  WHERE b2.cancelled = FALSE "
     + "  GROUP BY b2.classroom"
     + ")")
List<Classroom> findMostBookedClassrooms();
```

---

## 8. Colecciones en entidades (`MEMBER OF`, `SIZE`, `IS EMPTY`, `IN`)

Cuando una entidad tiene una colección mapeada (ej. `ChessCourse.students` o `ChessCourse.practiceMatches`):

```java
// Cursos en los que está matriculado un alumno concreto
@Query("SELECT c FROM ChessCourse c WHERE :student MEMBER OF c.students")
List<ChessCourse> findCoursesOfStudent(SchoolMember student);

// Cursos que tienen plazas libres (tamaño de la colección < maxStudents)
@Query("SELECT c FROM ChessCourse c WHERE SIZE(c.students) < c.maxStudents")
List<ChessCourse> findCoursesWithFreeSpots();

// Cursos sin ninguna partida de práctica
@Query("SELECT c FROM ChessCourse c WHERE c.practiceMatches IS EMPTY")
List<ChessCourse> findCoursesWithoutMatches();

// Aulas cuyo nombre esté en una lista
@Query("SELECT c FROM Classroom c WHERE c.name IN :names")
List<Classroom> findByNameIn(List<String> names);
```

---

## 9. Cadenas, fechas y nulos (`LIKE`, `LOWER`, `BETWEEN`, `COALESCE`)

```java
// Búsqueda insensible a mayúsculas que contiene un texto
@Query("SELECT c FROM Classroom c "
     + "WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :text, '%'))")
List<Classroom> searchByName(String text);

// Filtro con parámetros opcionales (si el parámetro es null, no filtra por ese campo)
@Query("SELECT c FROM Classroom c "
     + "WHERE (:minCap IS NULL OR c.capacity >= :minCap) "
     + "  AND (:demo IS NULL OR c.demoBoard = :demo)")
List<Classroom> findWithOptionalFilters(Integer minCap, Boolean demo);

// Evitar null en SUM cuando no hay filas (devuelve 0 en lugar de null)
@Query("SELECT COALESCE(SUM(p.type.value), 0) FROM ChessBoard b JOIN b.pieces p "
     + "WHERE b.id = :boardId AND p.captured = FALSE")
Long sumRemainingPieceValue(Integer boardId);
```

---

## 10. Proyecciones directas a DTO (`SELECT new ...`)

Si te piden devolver un DTO directamente desde el repositorio:
1. El DTO debe tener un **constructor público** con los tipos exactos que devuelve el `SELECT`.
2. En JPQL debes poner el **nombre completo del paquete** (`fully qualified name`).

```java
@Query("SELECT new es.us.dp1.g2_26_27.control_check_2.booking.ClassroomSummaryDTO("
     + "  c.name, c.capacity, COUNT(b)) "
     + "FROM Classroom c LEFT JOIN RoomBooking b ON b.classroom = c AND b.cancelled = FALSE "
     + "GROUP BY c.name, c.capacity")
List<ClassroomSummaryDTO> findClassroomSummaries();
```

---

## 11. Top-N resultados

En Hibernate 6 (Spring Boot 3) puedes usar `ORDER BY ... LIMIT :n`, o pasar un `Pageable` (ej. `PageRequest.of(0, 5)`):

```java
// Con Pageable (si la signatura lo recibe)
@Query("SELECT s FROM SchoolMember s ORDER BY s.rating DESC")
List<SchoolMember> findTopPlayers(Pageable pageable);

// Con LIMIT (JPQL / HQL en Hibernate 6)
@Query("SELECT s FROM SchoolMember s ORDER BY s.rating DESC LIMIT 3")
List<SchoolMember> findTop3Players();
```

---

## 12. Checklist rápido antes de dar por buena una `@Query`

1. **¿Coinciden los nombres de entidad y atributos con las clases Java?** (ej. `startTime`, `bookedBy`, `cancelled`, `demoBoard`).
2. **¿Los extremos del intervalo son estrictos (`<` / `>`) o inclusivos (`<=` / `>=`)?** Relee el enunciado.
3. **¿Hay que ignorar cancelados/eliminados/no finalizados?** (`cancelled = FALSE`, `finish IS NOT NULL`).
4. **¿Puede haber filas duplicadas por un `JOIN`?** Si sí, añade `DISTINCT`.
5. **¿Qué pasa con entidades sin relaciones (0 reservas, 0 partidas)?** Usa `NOT EXISTS` o `LEFT JOIN ... ON ...` (nunca `INNER JOIN` si deben aparecer).
6. **¿Qué orden pide el enunciado y qué criterio de desempate?** (`ORDER BY campo1 ASC, campo2 ASC`).
7. **¿Respeta exactamente la signatura del método del repositorio?** No cambies nombre, parámetros ni tipo de retorno.
