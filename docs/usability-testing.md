# Usability testing

## Test setup
- Participants: at least 3 people who are **not** in the project group.
- Method: moderated, think-aloud, one participant at a time, on the finished app.
- Tasks (give each participant all 5):
  1. Add a new student "Test Student" in course "Chemistry" with scores 70, 65, 80.
  2. Find the student "Daniel" using the search box.
  3. Change that student's final exam score to 75.
  4. Show only failing students, then turn the filter off.
  5. Open the class report and tell me the pass rate of Mathematics.

## Results (fill in after testing)

| Participant | Task | Success (Y/N) | Time (s) | Problems observed |
|-------------|------|---------------|----------|-------------------|
| P1 | 1 | | | |
| P1 | 2 | | | |
| P1 | 3 | | | |
| P1 | 4 | | | |
| P1 | 5 | | | |
| P2 | 1 | | | |
| P2 | 2 | | | |
| P2 | 3 | | | |
| P2 | 4 | | | |
| P2 | 5 | | | |
| P3 | 1 | | | |
| P3 | 2 | | | |
| P3 | 3 | | | |
| P3 | 4 | | | |
| P3 | 5 | | | |

**Summary:** success rate = ___ / 15, average time per task = ___ s.

## Problems found and fixes (at least 3, with before/after screenshots)

| # | Problem | Heuristic violated | Fix | Before | After |
|---|---------|--------------------|-----|--------|-------|
| 1 | | | | screenshots/fix1-before.png | screenshots/fix1-after.png |
| 2 | | | | screenshots/fix2-before.png | screenshots/fix2-after.png |
| 3 | | | | screenshots/fix3-before.png | screenshots/fix3-after.png |

## Nielsen's 10 usability heuristics - evaluation of this interface

| # | Heuristic | How the app addresses it |
|---|-----------|--------------------------|
| 1 | Visibility of system status | Status bar shows number of students shown and pass mark; table updates while typing in search. |
| 2 | Match between system and real world | Teacher vocabulary: assignments, midterm, final, average, letter grade, pass mark. |
| 3 | User control and freedom | Cancel/Esc in every dialog; filters can be cleared; confirm before delete. |
| 4 | Consistency and standards | Standard menus, File/Edit-style shortcuts (Ctrl+N, Ctrl+E, Del), same dialog layout and button order. |
| 5 | Error prevention | Delete confirmation; spinner limits pass mark to 0-100; duplicate IDs rejected. |
| 6 | Recognition rather than recall | All actions visible in menu and toolbar with tooltips; course combo lists existing courses. |
| 7 | Flexibility and efficiency of use | Keyboard shortcuts, double-click to edit, sortable columns, search while typing. |
| 8 | Aesthetic and minimalist design | One table, one filter row; only needed fields in the form. |
| 9 | Help users recognise, diagnose and recover from errors | Plain-language message next to the field (e.g. "Enter a number from 0 to 100."). |
| 10 | Help and documentation | Help > Keyboard shortcuts, tooltips, README. |

Weak points to check during testing: no undo after delete, no import feature, no built-in full manual.
