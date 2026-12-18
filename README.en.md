# 🧩 Control Check 2 - DP1 2026-2027 - G2

> ### ⚠️ Puede encontrar la [versión en español aquí](README.md)

## 🧾 General Description

In this control check we will work on the application that manages a chess school, to which we will add the management of the bookings of its classrooms. The school organises its teaching around the `ChessCourse` class, which represents a course taught by a teacher (`teacher`) to a group of two or more students (`students`) between a start date (`startDate`) and an end date (`endDate`), with a maximum number of seats (`maxStudents`). Each member of the school (`SchoolMember`), either a teacher or a student, is identified by a user name (`username`) and a password (`password`) and has a `rating` that reflects their playing level. In each course, a series of practice matches are played among its students (`practiceMatches`), represented by the `ChessMatch` class, whose state is kept in a board (`ChessBoard`) made up of a set of pieces (`Piece`).

The novelty of this control check are the classrooms of the school, represented by the `Classroom` class. Each classroom has a name (`name`), a maximum capacity of people (`capacity`), an hourly rate in euros (`hourlyRate`) and a flag that tells whether it has a demonstration wall board (`demoBoard`). Teachers book the classrooms through the `RoomBooking` class: each booking corresponds to a classroom (`classroom`), is made by a member of the school (`bookedBy`), has a start instant (`startTime`) and an end instant (`endTime`) and a flag that tells whether it has been cancelled (`cancelled`). A booking may be associated with a course (`course`) or not, for instance, when the classroom is booked for a meeting or a free analysis session.

The UML diagram describing the classes and relationships we are going to work with is the following:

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
In this control check **all the classes of the diagram are already mapped** as JPA entities, including their attributes and relationships, and the database initialisation script already contains sample data for all of them.

---

## 🧪 Instructions

The first task in this control check is to clone this repository. If you are using the classroom computers, you will need to authenticate with GitHub. A help document on Enseñanza Virtual explains how to set up the authentication. Then, import the project into your preferred development environment and start working on the exercises detailed below.

The functionality implemented in each exercise will be validated with unit tests. The backend tests can be run from your IDE or using:

```bash
./mvnw test
```

Tests 1 and 4 are worth **2 points** each, and Tests 2 and 3 are worth **3 points** each. The number of test cases varies from one exercise to another. Your grade in each exercise depends on the percentage of the tests of that exercise that pass (do not fail). For example, if 50% of the tests of an exercise pass, your grade in that exercise will be half of its points.

### 📤 Submission

Submission for this control check will be done in **two steps**:

1. **Upload the activity on the EV platform associated with the control check, providing the URL of your personal repository as text.** You can do this at the start of the session.
2. **Make a single `git push` to your individual repository** (the one containing this document) once you have completed all the exercises.

Remember that you **must `push` your work before logging off the computer and leaving the classroom**; otherwise, your attempt will be graded as not submitted.

### ⚠️ Important notes

1. **Do not change the names of the classes, the names of the methods, the return types or the parameters** given in the statement. The tests depend on the signatures being exactly the same.
2. **Do not modify the unit tests** (except for the test class you are asked to write in Test 3). Any local change in the tests will be ignored; your repository will be evaluated again from scratch.
3. While the exercises are not complete, **some tests will fail**; this is expected.
4. **The use of Git is part of the assessment.** You are not allowed to ask for help on how to use Git or GitHub.
5. Projects that **do not compile or do not start** Spring will get **0 points**.
6. The exercises are **independent**: you can solve them in any order. It is advisable to make a commit each time you solve an exercise.
7. **The grade shown by GitHub during the control check is provisional.** The points of Test 2 appear as pending and are graded after the control check closes.

---

# AI usage policy

For this repository, the use of generative AI tools, coding assistants, LLM-based chatbots, or autonomous agents is not allowed unless explicitly authorised by the teaching staff for a specific activity. Only AI-assisted code completion based on GitHub Copilot is allowed.

This restriction includes, but is not limited to, GitHub Copilot chat and agents, ChatGPT, Claude, Gemini, Codeium, Tabnine, Continue, Cursor, Windsurf, Cline, Roo Code, and local LLMs.

Students are expected to produce, understand, explain, debug, and justify all submitted code. The teaching staff may request an oral explanation, live modification, or supervised reproduction of any part of the submitted work.

---

## 🧩 Test 1 – Query of the available classrooms (2 points)

Modify the custom query associated with the method `findAvailableClassrooms` of the repository `ClassroomRepository` (located in the package `es.us.dp1.g2_26_27.control_check_2.booking`), without modifying its signature:

```java
List<Classroom> findAvailableClassrooms(Integer minCapacity, LocalDateTime from, LocalDateTime to)
```

The query must return the classrooms that are **available** during the interval that starts at `from` and ends at `to`. A classroom is available if all these conditions hold:

- Its capacity (`capacity`) is **greater than or equal to** `minCapacity`.
- It has no **non-cancelled** booking that **overlaps** the interval. A booking overlaps the interval if it starts before `to` and ends after `from`. Therefore, a booking that ends exactly at `from`, or that starts exactly at `to`, does **not** overlap the interval.
  Both **total** and **partial** overlaps count. For example, with an interval from 10:00 to 12:00, these bookings overlap it:
  - a booking from 9:00 to 10:30, which starts before the interval and ends inside it;
  - a booking from 11:30 to 13:00, which starts inside the interval and ends after it;
  - a booking from 10:30 to 11:00, which lies inside the interval;
  - a booking from 9:00 to 13:00, which contains the whole interval.
- Cancelled bookings (`cancelled` is true) and the bookings of other classrooms are not taken into account.

The classrooms must be returned sorted by capacity from lowest to highest and, in case of a tie, by name (`name`) in alphabetical order.

For example, let us assume these classrooms and bookings, all of them on the same day:

| Classroom | Capacity | Bookings |
|---|---|---|
| `Capablanca` | 12 | 10:00 – 12:00 |
| `Tal` | 6 | — |
| `Polgar` | 20 | 08:00 – 10:00 |
| `Kasparov` | 8 | 11:00 – 13:00 (cancelled) |
| `Fischer` | 10 | 11:30 – 12:30 and 15:00 – 16:00 |

Then `findAvailableClassrooms(8, <that day at 10:00>, <that day at 12:00>)` must return the classrooms `Kasparov` and `Polgar`, in that order: `Capablanca` and `Fischer` have a booking that overlaps the interval, `Tal` does not have enough capacity, the booking of `Polgar` ends just when the interval starts and the one of `Kasparov` is cancelled.

> Note: to check that a classroom has no booking that meets a condition you can use in JPQL a subquery with `NOT EXISTS (SELECT ... FROM RoomBooking b WHERE ...)`.

---

## 🧩 Test 2 – Design of the weekly planner of the classrooms (3 points)

To organise the weekly timetable of the classrooms, the school uses a planner in which teachers book one-hour slots. To that end, the following classes are provided in the package `es.us.dp1.g2_26_27.control_check_2.booking.planner`:

- `Slot`: a weekly one-hour slot in a classroom. For example, `new Slot("Capablanca", DayOfWeek.MONDAY, 10)` is the slot of the classroom `Capablanca` on Mondays from 10:00 to 11:00. Its method `toString()` returns, for example, `Capablanca/MONDAY/10`.
- `Timetable`: the timetable, which keeps which teacher has booked each slot. It is already implemented and offers the methods `teacherAt(slot)` (the teacher that has booked the slot, or `null` if it is free), `isBooked(slot)`, `assign(slot, teacher)` and `release(slot)`. These methods do not check whether the slot is free or booked: for example, `assign` replaces the teacher of a slot that was already booked.
- `WeeklyPlanner`: the planner. You must implement its public methods without changing their signatures. Its methods `whoBooked` and `bookedSlots`, which allow querying the timetable, are already implemented.

### Requirement – Operations that can be undone and redone

The planner offers three operations on the timetable:

| Operation | Effect | Preconditions | Description in the history |
|---|---|---|---|
| `book(slot, teacher)` | books the slot `slot` for the teacher `teacher` | `slot` must be free | `book Capablanca/MONDAY/10 teacher1` |
| `cancel(slot)` | frees the slot `slot` | `slot` must be booked | `cancel Capablanca/MONDAY/10` |
| `move(from, to)` | moves the booking of the slot `from` to the slot `to`, for the same teacher | `from` must be booked and `to` must be free | `move Capablanca/MONDAY/10 -> Tal/FRIDAY/18` |

If the precondition of an operation does not hold, an `IllegalStateException` must be thrown without changing anything. There is no need to handle `null` arguments.

In addition, the planner must allow:

- **Undoing** (`undo()`) the last operation performed that has not been undone, leaving the timetable as it was before it. For example, when a cancellation is undone, the slot is booked again by the same teacher that had it.
- **Redoing** (`redo()`) the last operation undone. When a new operation is performed, none of the operations undone before can be redone any more.
- Querying the **history** (`getHistory()`): the list of the descriptions of the operations performed and not undone, from the oldest to the most recent one, with the format of the table above.

If there is no operation to undo or redo, `undo()` and `redo()` must throw an `IllegalStateException`. Rejected operations are not recorded in the history and do not prevent redoing the operations undone.

> **Note:** you must also implement the rule that a new operation prevents redoing the operations undone before, and that a rejected operation does not. It is checked in a separate test, `test2NewOperationDiscardsTheOperationsUndone`, which is graded separately (see below how the exercise is graded).

For example, being `A = Capablanca/MONDAY/10`, `B = Capablanca/MONDAY/11` and `C = Tal/FRIDAY/18` three free slots, after `book(A, "teacher1")`, `book(B, "teacher2")`, `move(A, C)` and `cancel(B)`, the history is:

```
book Capablanca/MONDAY/10 teacher1
book Capablanca/MONDAY/11 teacher2
move Capablanca/MONDAY/10 -> Tal/FRIDAY/18
cancel Capablanca/MONDAY/11
```

A call to `undo()` books `B` again for `teacher2`; another call to `undo()` moves the booking of `teacher1` back from `C` to `A`, and the history keeps only its first two lines. A call to `redo()` moves the booking to `C` again and adds the line `move ...` back to the history.

New operations are expected to be added in the future (for example, swapping two bookings), and they must also be possible to undo and redo. Those changes must be possible without modifying the code of the other operations or the undo and redo mechanism of `WeeklyPlanner`.

### What you are asked to do

Decide which of the design patterns seen in class is the most suitable one, apply it and implement the functionality. You can create all the classes and interfaces you need in the package `es.us.dp1.g2_26_27.control_check_2.booking.planner`. **You must declare your decision** with the annotations of the [jpatterns](https://github.com/gii-is-DP1/jpatterns/blob/master/docs/en/README.md) library (package `org.jpatterns.gof`, already included in the project):

- Annotate `WeeklyPlanner` with the annotation of the role it plays in the chosen pattern (`@XxxPattern.Yyy`). If it plays several roles, annotating one of them is enough.
- Annotate each class or interface you add with the role it plays in the pattern. Do not use enumerations, anonymous classes or lambda expressions for them.

The exercise is graded as follows:

- **Prerequisite: behaviour.** The tests only use the public methods of `WeeklyPlanner` and check that the operations, undo, redo and the history work as described, whatever the design. **If they do not work correctly, your grade is 0**, even if the design is the right one. The rule that a new operation prevents redoing the operations undone is not part of this prerequisite.
- If the prerequisite is met, your grade is split as follows:
  - **New operation and redo (20%)**: a new operation prevents redoing the operations undone before, and a rejected operation does not. It is checked by the `test2NewOperationDiscardsTheOperationsUndone` test, which is provided to you.
  - **Decision (40%)**: the declared pattern is the suitable one for the requirement. `WeeklyPlanner` is annotated with a role of that pattern and has an attribute whose type is the abstract type, or a collection (or an array) of elements of that type, and at least one class annotated with the concrete role implements or extends that abstract type.
  - **Application of the pattern (40%)**: the tests locate your classes from the annotations (not from their names) and check that each one really plays its role in the pattern. This part only scores if the chosen pattern is the suitable one.

**The `Test2.java` file provided to you only contains the behaviour tests.** The decision and the application of the pattern are graded with additional tests that are not provided to you and that will replace `Test2.java` when grading. Therefore, before submitting you will only be able to check that the behaviour is correct: the tests of `Test2.java` passing does not mean that your design is the suitable one.

---

## 🧩 Test 3 – Tests of an algorithm that computes the price of a booking (3 points)

The bookings of the classrooms are invoiced to the external teachers that teach courses at the school. In this exercise we will create a set of test cases to check that the algorithm that computes the price of a booking works correctly.

The interface of the algorithm is `BookingPriceCalculator`, located in the package `es.us.dp1.g2_26_27.control_check_2.booking.pricing`. The method that performs the computation has the following signature:

```java
double price(double hourlyRate, LocalDateTime start, LocalDateTime end) throws InvalidBookingException
```

It receives the hourly rate of the classroom (`hourlyRate`) and the start (`start`) and end (`end`) instants of the booking, and returns its price:

- **Every started hour** is charged at the hourly rate: a 2-hour booking costs 2 hours, but a booking of 1 hour and 30 minutes also costs 2 hours.
- Bookings that start on a **Saturday or a Sunday** have a **surcharge of 50%**.
- Bookings in which **4 hours or more** are charged have a **discount of 20%** on the total.
- If `end` is not after `start` (including the case in which the booking starts and ends at the same instant), or if the booking does not start and end on the same day, the algorithm must throw an exception of type `InvalidBookingException`.

For example, with a rate of `20.0` euros per hour, a booking on Wednesday `2026-12-16` from 10:00 to 11:30 costs `40.0`; a booking on Saturday `2026-12-19` from 10:00 to 11:00 costs `30.0`; and a booking on Wednesday `2026-12-16` from 9:00 to 13:00 costs `64.0`. A booking on Wednesday `2026-12-16` from 12:00 to 10:00, or from 10:00 to 10:00 (it starts and ends at the same instant), throws an `InvalidBookingException`.

Several implementations of the algorithm are provided. Modify the test class `BookingPriceCalculatorTest`, located in the folder `src/test/java/es/us/dp1/g2_26_27/control_check_2/pricing`, and specify as many methods with test cases as you consider necessary to validate the correct behaviour of the algorithm. The class has an attribute of type `BookingPriceCalculator` named `calculator`: use that attribute as the subject under test in all your test methods.

Your implementation of the test must not use mocks, Spring test annotations (`@DataJpaTest`, `@SpringBootTest`, etc.) or parameterized tests, and all the methods annotated with `@Test` must have no parameters. For the checks, use the JUnit assertion methods (`assertEquals`, `assertThrows`, etc.) and not the Java `assert` statement.

---

## 🧩 Test 4 – Agenda of a classroom in the API (2 points)

We want to offer the clients of the API the agenda of a classroom, whose structure is different from the one of the model: instead of the complete `RoomBooking` objects, the agenda only contains the current bookings of the classroom, with the user name of the teacher and the title of the course, and it includes a computed value, the total number of booked hours.

Create a method in the controller `ClassroomController` (located in the package `es.us.dp1.g2_26_27.control_check_2.booking`) that responds to GET requests at the URL:

```
http://localhost:8080/api/v1/classrooms/X/agenda
```

where X is the id of the classroom. The response must be a JSON object with exactly the following attributes:

| Attribute | Value |
|---|---|
| `classroom` | The name of the classroom |
| `capacity` | The capacity of the classroom |
| `bookings` | The list of the **non-cancelled** bookings of the classroom, **sorted by their start instant** from the earliest to the latest. Each booking is a JSON object with exactly the attributes `start` (start instant), `end` (end instant), `teacher` (user name of whoever made it) and `course` (title of the course, or `null` if the booking is not associated with any course) |
| `bookedHours` | The total number of hours of the non-cancelled bookings of the classroom, with decimals (for example, a booking from 10:00 to 11:30 counts 1.5 hours) |

For example, for the classroom with id 1 of the sample data, the API must return:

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

The response must not include any other data of the classroom or of the bookings (such as their ids, the hourly rate or the cancellation flag). In addition, the signature of the method must declare a specific response type: returning an entity, a type whose attributes reference entities (such as `SchoolMember`, `ChessCourse` or `RoomBooking`), or a generic structure built by hand, such as a `Map`, a `String` or a `JsonNode`, is not allowed. You can create in the package `es.us.dp1.g2_26_27.control_check_2.booking` all the classes you need. If there is no classroom with the given id, the status code **404 (NOT_FOUND)** must be returned. The methods `findById` and `findBookings` of `ClassroomService` allow obtaining the classroom and all its bookings (including the cancelled ones); `findById` throws the exception `ResourceNotFoundException`, which is automatically translated into that status code.
