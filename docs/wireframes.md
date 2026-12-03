# Low-fidelity wireframes and navigation map

> Text wireframes. Replace or add a draw.io / Figma / paper sketch if you prefer
> (export it into this folder as PNG).

## Navigation map

```
                      +------------------+
                      |   Main window    |
                      | (student table)  |
                      +--------+---------+
        Ctrl+N / Add |   |   Ctrl+E / double-click   | Ctrl+R        | Ctrl+,
                     v   v                           v               v
          +------------------+              +--------------+  +----------------+
          |  Student form    |              | Class report |  |    Settings    |
          |  (add / edit)    |              |   (dialog)   |  |    (dialog)    |
          +------------------+              +--------------+  +----------------+
 Main window also opens:  Delete -> confirm dialog,  Export -> file chooser + message dialog
 Every dialog returns to the Main window (Save / Cancel / Close / Esc).
```

## 1. Main window

```
+--------------------------------------------------------------------------+
| File  Students  View  Help                                               |
+--------------------------------------------------------------------------+
| [Add Student] [Edit] [Delete] | [Class Report] [Settings]                |
+--------------------------------------------------------------------------+
| Search: [__________]  Course: [All courses v]  [ ] Failing only          |
+--------------------------------------------------------------------------+
| ID   | Name           | Course  | Assign | Mid | Final | Average | Grade  |
|------+----------------+---------+--------+-----+-------+---------+--------|
| S001 | Amina Yusuf    | Maths   |  88.0  | 92  |  90   |  90.0   |   A    |
| S002 | Daniel Okoye   | Maths   |  45.0  | 52  |  48   |  48.3   |   F    |
| ...                                                                      |
+--------------------------------------------------------------------------+
| 6 student(s) shown | pass mark: 50                                       |
+--------------------------------------------------------------------------+
```

## 2. Student form (add / edit)

```
+------------------- Add Student -------------------+
| Student ID:               [____________]  error    |
| Full name:                [____________]  error    |
| Course:                   [____________v] error    |
| Assignments (0-100, 30%): [____________]  error    |
| Midterm (0-100, 30%):     [____________]  error    |
| Final exam (0-100, 40%):  [____________]  error    |
|                                  [Save] [Cancel]   |
+----------------------------------------------------+
```

## 3a. Class report

```
+------------------------ Class Report -------------------------+
| 6 students | class average 71.2 | pass rate 83% | top: ...    |
+---------------------------------------------------------------+
| Course | Students | Average | Highest | Lowest | Pass rate    |
| ...                                                            |
+---------------------------------------------------------------+
|                                                     [Close]   |
+---------------------------------------------------------------+
```

## 3b. Settings

```
+---------------------- Settings -----------------------+
| Pass mark (0-100):  [ 50 ^v]                           |
| Table font size:    [ 14 v ]                           |
| [x] Ask before deleting a student                      |
| [x] Show letter grade column                           |
| +-- Sort students by --------------------------------+ |
| | (o) Name   ( ) ID   ( ) Average (highest first)     | |
| +-----------------------------------------------------+ |
|                                        [OK] [Cancel]   |
+--------------------------------------------------------+
```
