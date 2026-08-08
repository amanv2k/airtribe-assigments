# Design Notes

## Why ArrayList instead of array?

Arrays have a fixed size. Once created (e.g. `Student[100]`), you cannot grow them without allocating a new array and copying elements.

LearnTrack needs to add students, courses, and enrollments dynamically as the user interacts with the menu. `ArrayList` grows automatically, provides convenient methods (`add`, size checks, iteration), and keeps the code simpler than manual array resizing.

Repositories return a **copy** of the list (`new ArrayList<>(...)`) so callers cannot accidentally mutate internal storage.

## Where static members are used (and why)

**`IdGenerator`** uses static counters and static methods:

- `studentIdCounter`, `courseIdCounter`, `enrollmentIdCounter`
- `getNextStudentId()`, `getNextCourseId()`, etc.

IDs must be unique across the whole application. Static fields belong to the *class*, not to an instance, so every service shares the same counter sequence without passing an `IdGenerator` object around.

**`AppConstants` / `MenuOptions` / utility classes** use `static final` values and private constructors so they act as shared, non-instantiable helpers.

## Where inheritance is used (and what we gained)

**`Person`** is the base class with shared fields: `id`, `firstName`, `lastName`, `email`, plus `getDisplayName()`.

**`Student`** and **`Trainer`** extend `Person`:

- Reuse common fields and constructors via `super(...)`
- Override `getDisplayName()` for specialized labels (batch for students, specialization for trainers)

**Gain:** less duplicated code, a clear “is-a” relationship, and a simple polymorphism example — callers can use `getDisplayName()` without caring whether the object is a `Student` or `Trainer`.
