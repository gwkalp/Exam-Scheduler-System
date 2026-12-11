# Exam Scheduler System

A desktop app that builds midterm, final and make-up exam timetables for a university department, assigns exams to classrooms by capacity, and produces seating plans. Timetables are exported to Excel and seating plans to PDF.

## Features

- **Roles:** an admin adds users and picks the department to work on; a department coordinator builds the timetable.
- **Excel import:** course and student lists are imported from `.xls` / `.xlsx` files with Apache POI.
- **Timetable generation:** choose the exam type (midterm, final, make-up), the available days, the exam duration and the waiting time between exams. The app places the exams and assigns classrooms with enough capacity.
- **Seating plan:** a visual layout of each classroom with students placed in their seats, exported as a PDF (iText).
- **Excel export:** the finished timetable is saved as a dated `.xlsx` file (examples in `SınavProgramları/`).
- **Course and student details:** see which students take a course and which courses a student takes.

## Run

1. Create the PostgreSQL database and set its connection details in `DbUtil.java`.
2. Open the project in NetBeans; the jars are in `lib/`.
3. Run the app and log in from `LoginPage`.

## Project structure

| Class | What it does |
| --- | --- |
| `LoginPage` | Login and role routing |
| `Admin` | User management and department selection |
| `Coordinator` | Coordinator dashboard and Excel import |
| `ExamSchedulerPg` | Timetable generation and Excel export |
| `ClassVisualization` | Seating plan view and PDF export |
| `SeatingPanel` | Draws the classroom seats |
| `DbUtil` | Database connection |

## Stack

Java · Swing · PostgreSQL (JDBC) · Apache POI · iText · LGoodDatePicker
