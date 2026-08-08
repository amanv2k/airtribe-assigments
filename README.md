# LearnTrack

Console-based **Student & Course Management System** built with Core Java.

Admins can manage students, courses, and enrollments through a menu-driven terminal UI. All data is stored in-memory using `ArrayList` (no database required).

## Features

- **Student Management** — add, list, search by ID, deactivate
- **Course Management** — add, list, activate/deactivate
- **Enrollment Management** — enroll student in course, view by student, mark completed/cancelled

## Project Structure

```
src/com/airtribe/learntrack/
├── Main.java                 # Menu & application entry point
├── entity/                   # Person, Student, Trainer, Course, Enrollment
├── repository/               # In-memory ArrayList storage
├── service/                  # Business logic
├── exception/                # Custom exceptions
├── util/                     # IdGenerator, InputValidator
├── constants/                # Menu options & app constants
└── enums/                    # EnrollmentStatus, CourseStatus

docs/
├── Setup_Instructions.md
├── JVM_Basics.md
└── Design_Notes.md
```

## Requirements

- JDK 17 or later (any recent JDK works)
- IntelliJ IDEA (recommended) or any terminal with `javac`/`java` on PATH

## How to Compile and Run

### Using IntelliJ IDEA

1. Open the `LearnTrack` project folder in IntelliJ.
2. Ensure the `src` folder is marked as Sources Root.
3. Open `src/com/airtribe/learntrack/Main.java`.
4. Click the green Run icon next to `main`, or press `Shift+F10`.

### Using the Terminal

From the project root (Windows PowerShell):

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } | Out-File -Encoding ascii sources.txt
javac -d out @sources.txt
java -cp out com.airtribe.learntrack.Main
```

## Documentation

| File | Description |
|------|-------------|
| [docs/Setup_Instructions.md](docs/Setup_Instructions.md) | JDK setup and Hello World |
| [docs/JVM_Basics.md](docs/JVM_Basics.md) | JDK vs JRE vs JVM, bytecode, WORA |
| [docs/Design_Notes.md](docs/Design_Notes.md) | Design decisions (ArrayList, static, inheritance) |

## Sample Flow

1. Add a student (Student Management → Add)
2. Add a course (Course Management → Add)
3. Enroll the student in the course (Enrollment Management → Enroll)
4. View enrollments / mark completed or cancelled
