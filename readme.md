# Modular JavaFX Todo Application - Group 6

**Course:** Software Construction II  
**Session:** 2025/2026  
**Semester:** 2nd Semester  
**Due Date:** 3rd June 2026

---

### 👥 Group 6 Members

Please update this table with your respective names and registration numbers before submitting:

| S/N | Name                        | Registration Number   |
|-----|-----------------------------|-----------------------|
| 1   | [Group Member 1 Name]       | [Reg Number 1]        |
| 2   | [Group Member 2 Name]       | [Reg Number 2]        |
| 3   | [Group Member 3 Name]       | [Reg Number 3]        |
| 4   | [Group Member 4 Name]       | [Reg Number 4]        |
| 5   | [Group Member 5 Name]       | [Reg Number 5]        |
| 6   | [Group Member 6 Name]       | [Reg Number 6]        |
| 7   | [Group Member 7 Name]       | [Reg Number 7]        |
| 8   | [Group Member 8 Name]       | [Reg Number 8]        |

---

### 🌟 Project Overview

A state-of-the-art **JavaFX Todo Application** that implements a complete workspace for managing daily tasks. Designed with strict Object-Oriented Programming (OOP) paradigms, robust exception handling, Java assertions, local data persistence, and an extremely clean, premium **Slate Dark Theme** CSS interface.

### 🚀 Key Features

1. **User Authentication Portal**: Secure, validated Login and Account Registration transitions.
2. **Multi-List Management**: Users can create, rename, and delete multiple custom lists (e.g., *Personal*, *Work*, *Grocery*).
3. **Advanced Task Tracking**: Add, edit, check off, or delete individual tasks in real time inside each list.
4. **Task Completion Progress Bar**: Displays interactive percentages of tasks done with a styled gradient progress bar.
5. **Local Data Persistence**: Saves user credentials and todo lists to a local disk database (`todo_data.txt`), persisting progress across app closures and restarts.
6. **Polished Design & Micro-animations**: Premium CSS stylesheet featuring flat glowing inputs, smooth button scales on hover, transparent scroll cells, and a beautiful sleek color palette.

---

### 🛠️ Architecture & Modularity

The codebase is organized in a highly modular fashion in `src/App.java`:
* **State Managers**: Separation of credentials matching, registrations, data storage, and view controllers.
* **Component Renderers**: Standardized methods (`showLoginView()`, `showDashboardView()`, `refreshSidebarList()`, `refreshTaskViewPanel()`) handle separate elements of the application.
* **In-Memory Models**: Clean, internal encapsulated classes for `User`, `TodoList`, and `TodoItem`.

---

### 🛡️ Exceptions & Assertions Strategy

* **Exception Handling**: Form errors, blank fields, invalid credentials, and database read/write faults are caught cleanly in custom blocks. Users receive friendly, clear messages on their UI screen, preventing crashes.
* **Assertions (`assert`)**: Preconditions and invariant states are strictly checked at execution boundaries:
  - Checking that user objects are non-null before rendering their personal list dashboard.
  - Ensuring task lists and items are non-null before editing operations occur.
  - *Tip: Assertions must be explicitly turned on in the JVM using the `-ea` flag (which is automatically configured in our `run.bat`).*

---

### 💻 How to Compile and Run

#### Method A: Double-Click Script (Recommended)
1. Ensure the JavaFX SDK jar files are inside the `lib/` directory.
2. Run `run.bat` by double-clicking it.
3. Use the menu options:
   - Option `1`: Automatically compile and launch the application (with Assertions enabled).
   - Option `2`: Generate complete, clean Javadoc specifications inside `docs/`.
   - Option `3`: Compile source code only.
   - Option `4`: Run pre-compiled bytecode (with Assertions enabled).

#### Method B: Manual Terminal Commands
Run the following commands in the project folder:

**1. Compilation**
```cmd
javac --module-path "lib" --add-modules javafx.controls,javafx.fxml -d bin src/App.java
```

**2. Execution (with Assertions enabled)**
```cmd
java -ea --module-path "lib" --add-modules javafx.controls,javafx.fxml -Dprism.order=sw -cp bin App
```

**3. Generate Javadoc Documentation**
```cmd
javadoc --module-path "lib" --add-modules javafx.controls,javafx.fxml -d docs -sourcepath src src/App.java
```
