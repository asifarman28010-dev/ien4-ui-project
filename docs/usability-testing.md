# Usability testing

## Test setup
- Participants: 1 person who is not in the project group (P1). Only one participant was available because of the deadline. The author also checked the interface against Nielsen's 10 heuristics.
- Method: moderated, think-aloud, one participant at a time, on the finished app.
- Tasks (give each participant all 5):
  1. Add a new student "Test Student" in course "Chemistry" with scores 70, 65, 80.
  2. Find the student "Daniel" using the search box.
  3. Change that student's final exam score to 75.
  4. Show only failing students, then turn the filter off.
  5. Open the class report and tell me the pass rate of Mathematics.

## Results (optional)

| Participant | Task | Success (Y/N) | Time (s) | Problems observed |
|-------------|------|---------------|----------|-------------------|
| P1 | 1 | Y | 45| none |
| P1 | 2 | Y | 45 | none |
| P1 | 3 | Y | 45 | none |
| P1 | 4 | Y | 45 | none |
| P1 | 5 | Y | 45 | none |


**Summary:** success rate = 5 / 5, average time per task = [gorod] s (1 participant). No usability problems were observed.

The participant did not hit any problems. Problems 1 to 3 below were found in a heuristic evaluation of the interface by the author and were fixed.

| # | Problem | Heuristic violated | Fix | Before | After |
|---|---------|--------------------|-----|--------|-------|
| 1 | Edit and Delete are greyed out with no explanation | Visibility of system status; Recognition rather than recall | Status bar hint "Select a row to edit or delete a student" and the selected student's name | screenshots/fix1-before.jpg | screenshots/fix1-after.jpg |
| 2 | A search with no results shows a blank table | Visibility of system status; Help users recover from errors | Message "No students match your search or filters" and a Clear button | screenshots/fix2-before.jpg | screenshots/fix2-after.jpg |
| 3 | Delete cannot be undone | User control and freedom; Error prevention | Detailed confirm dialog and Undo Delete (Ctrl+Z) | screenshots/fix3-before.jpg | screenshots/fix3-after.jpg |

## Nielsen's 10 usability heuristics - evaluation of this interface

| # | Heuristic | How the app addresses it |
|---|-----------|--------------------------|
| 1 | Visibility of system status | Status bar shows number of students shown and pass mark; table updates while typing in search. |
| 2 | Match between system and real world | Teacher vocabulary: assignments, midterm, final, average, letter grade, pass mark. |
| 3 | User control and freedom | Cancel/Esc in every dialog; filters can be cleared with the Clear button; confirm before delete; Undo Delete (Ctrl+Z). |
| 4 | Consistency and standards | Standard menus, File/Edit-style shortcuts (Ctrl+N, Ctrl+E, Del), same dialog layout and button order. |
| 5 | Error prevention | Delete confirmation; spinner limits pass mark to 0-100; duplicate IDs rejected. |
| 6 | Recognition rather than recall | All actions visible in menu and toolbar with tooltips; course combo lists existing courses. |
| 7 | Flexibility and efficiency of use | Keyboard shortcuts, double-click to edit, sortable columns, search while typing. |
| 8 | Aesthetic and minimalist design | One table, one filter row; only needed fields in the form. |
| 9 | Help users recognise, diagnose and recover from errors | Plain-language message next to the field (e.g. "Enter a number from 0 to 100."). |
| 10 | Help and documentation | Help > Keyboard shortcuts, tooltips, README. |

Weak points to check during testing: no undo after delete, no import feature, no built-in full manual.
