# Student Grade Book (ien4-ui-project)

A desktop GUI application written in **Java Swing** for teachers who want to record student scores,
calculate averages and letter grades, search students and see a class report.
Built for the UI design course project (requirements, design, prototype, implementation, usability testing).

## Features
- Add, view, edit and delete students (full CRUD)
- Weighted grade: 30% assignments + 30% midterm + 40% final exam, with letter grade A-F
- Search by ID, name or course; filter by course; "failing only" filter
- Class report window with per-course statistics
- Settings window (pass mark, font size, confirm delete, letter column, default sort)
- Menu bar, toolbar and keyboard shortcuts
- Input validation with error messages next to the field
- Data saved automatically in `data/students.csv`
- Export to CSV with a file chooser
Undo for the last deleted student ( Ctrl+Z )
## Keyboard shortcuts
| Action | Shortcut |
|--------|----------|
| Add student | Ctrl+N |
| Edit selected | Ctrl+E (or double-click) |
| Delete selected | Del |
|Undo delete | Ctrl+Z |
| Search | Ctrl+F |
| Class report | Ctrl+R |
| Settings | Ctrl+, |
| Export CSV | Ctrl+Shift+E |
| Exit | Ctrl+Q |

## How to install and run
**Requirements:** JDK 11 or newer (no other libraries).

**Eclipse**
1. File > Import > General > Existing Projects into Workspace
2. Select the `ien4-ui-project` folder (or the zip file) and Finish
3. Right-click `src/gradebook/Main.java` > Run As > Java Application

**Command line**
```
javac -d bin $(find src -name "*.java")
java -cp bin gradebook.Main
```
Run it from the project root so the `data/` folder is found.

## Project structure
```
src/gradebook/
  Main.java                      entry point
  model/        Student, GradeBookModel (CSV storage), Settings
  controller/   GradeBookController (validation, search, statistics)
  view/         MainFrame, StudentDialog, ReportDialog, SettingsDialog
data/           students.csv (sample data), settings.properties (created on first save)
docs/           requirements, wireframes, usability testing, screenshots
```
The view classes contain only Swing code; validation and logic are in the controller and model (MVC).

## Documentation
- [Requirements, personas and user stories](docs/requirements.md)
- [Wireframes and navigation map](docs/wireframes.md)
- [Usability test and heuristics](docs/usability-testing.md)

## User stories (summary)
See [docs/requirements.md](docs/requirements.md) for the full list of 12 stories and the personas.

## Usability test summary
The app was tested with 1 participant outside the group (5 tasks, all completed successfully, no problems observed). The interface was also checked against Nielsen's 10 heuristics. Three problems were found in that evaluation (unclear greyed-out buttons, blank table on empty search, no undo for delete) and fixed. Details and before/after screenshots are in docs/usability-testing.md and docs/screenshots.
## Known issues
- Undo only brings back the last deleted student.
- Export only writes CSV; there is no import.
- Data is a single local file, so the app is single-user.
- Letter-grade boundaries (90/80/70/60) are fixed in code.

## Demo video
- [Demo video 1],(https://drive.google.com/file/d/1Btmbqx6pWENEnsNnQ-5JjYJnXHEShYv4/view?usp=sharing)
- [Demo video 2 (after the usability fixes)](https://drive.google.com/file/d/1Ani2DaBT4weoTeKZtRSoc7xo_f8BV1EJ/view?usp=sharing)
