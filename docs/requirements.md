# Requirements, Personas and User Stories

## Target users
Teachers and teaching assistants at a school or college who track student marks for one or more
courses and need a quick, offline way to record scores, see averages and spot students at risk.

## Personas

**Persona 1 - Mrs. Okafor, secondary school teacher (48)**
- Teaches Mathematics and Physics, about 120 students.
- Comfortable with Word and Excel, not technical. Dislikes cluttered screens.
- Goal: enter scores quickly after marking and see who is failing.
- Frustration: spreadsheets break when she sorts the wrong column.

**Persona 2 - Karim, university teaching assistant (23)**
- Helps with a first-year programming course, about 60 students.
- Comfortable with computers, works on a laptop, uses keyboard shortcuts.
- Goal: find a student quickly, correct a score, and export results for the professor.
- Frustration: apps that need the mouse for everything.

## User stories
1. As a teacher, I want to add a student with their scores, so that their grade is calculated automatically.
2. As a teacher, I want to edit a student's scores, so that I can correct mistakes.
3. As a teacher, I want to delete a student after confirming, so that I do not remove records by accident.
4. As a teacher, I want to search by name, ID or course, so that I can find a student in seconds.
5. As a teacher, I want to filter by course, so that I only see the class I am working on.
6. As a teacher, I want failing students highlighted and a "failing only" filter, so that I can help them early.
7. As a teaching assistant, I want keyboard shortcuts for the main actions, so that I can work without the mouse.
8. As a teacher, I want a class report with average, highest, lowest and pass rate per course, so that I can see how a class is doing.
9. As a teacher, I want clear error messages next to the field I got wrong, so that I can fix input quickly.
10. As a teacher, I want my data saved automatically, so that nothing is lost when I close the program.
11. As a teaching assistant, I want to export the data to CSV, so that I can share it or open it in Excel.
12. As a teacher, I want to change the pass mark and the font size, so that the app fits my school's rules and my eyesight.

## Functional requirements
- FR1 Add, view, edit and delete student records (full CRUD).
- FR2 Each record: ID, name, course, assignments, midterm, final exam.
- FR3 Average = 30% assignments + 30% midterm + 40% final; letter grade A-F.
- FR4 Search by ID/name/course text; filter by course; "failing only" filter.
- FR5 Sortable table columns; default sort chosen in Settings (Name, ID, Average).
- FR6 Class report window with per-course statistics.
- FR7 Settings window: pass mark, font size, confirm-delete, show letter grade, default sort.
- FR8 Export all records to a CSV file chosen with a file chooser.
- FR9 Data persists in `data/students.csv`, settings in `data/settings.properties`.
- FR10 Menu bar, toolbar and keyboard shortcuts for all main actions.

## Non-functional requirements
- NFR1 **Response time:** search results update on every keystroke in under 200 ms for up to 5,000 records.
- NFR2 **Validation and error handling:** invalid input never crashes the app; messages appear next to the field. File errors show a dialog.
- NFR3 **Accessibility:** everything reachable by keyboard (mnemonics, accelerators, Enter/Esc in dialogs); adjustable font size; failing rows use colour and the Grade column, not colour alone.
- NFR4 **Layout:** resizable windows built with layout managers (BorderLayout, GridBagLayout, FlowLayout).
- NFR5 **Consistency:** the same fonts, spacing and button order (confirm left, cancel right) in all dialogs.
- NFR6 **Portability:** plain Java (JDK 11+), Swing only, no external libraries.
- NFR7 **Maintainability:** MVC structure - `model`, `view`, `controller` packages.
- NFR8 **Data safety:** every change is saved immediately; destructive actions ask for confirmation.
