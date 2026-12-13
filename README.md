# TextEditor
JavaFX Text Editor using Rope Data Structure, Spell Checker and KMP 
---

## 1. Project Overview

A desktop text editor developed using Java 17 and JavaFX,
designed for efficient text manipulation, particularly when
working with large documents.

The application uses a balanced Rope data structure to
support efficient text editing, the Knuth-Morris-Pratt (KMP)
algorithm for text searching, and a BK-tree combined with
Levenshtein distance for spelling suggestions.

The project follows object-oriented design principles and
incorporates the Command, Observer and Adapter design patterns
to ensure modularity, maintainability and testability.

### Main Features

- Text insertion, deletion and replacement
- Cursor movement and text selection
- Copy, cut and paste
- Undo and redo
- File creation, opening and saving
- Search and replace using KMP
- Spell checking and correction suggestions
- Interactive Rope tree visualization and statistics
- Performance benchmarking against StringBuilder
- Support for large text documents

### Technologies

- Java 17
- JavaFX and CSS
- Maven
- JUnit 5
- JaCoCo
- JMH
- Git and GitHub Actions

## 2. Setup Instructions

### Prerequisites

Make sure the following tools are installed:

- JDK 17 or later
- Apache Maven
- Git

### Installation

1. Clone this repository:

   ```bash
   git clone https://github.com/douaae0mrk/TextEditor.git
   ```

2. Navigate to the project directory:

   ```bash
   cd TextEditor
   ```

3. Build the project and run the automated tests:

   ```bash
   mvn clean verify
   ```

4. Launch the application:

   ```bash
   mvn javafx:run
   ```

### Testing and Code Coverage

Run the automated tests using:

```bash
mvn test
```

To generate the JaCoCo coverage report:

```bash
mvn clean verify
```

The report is available at:

`target/site/jacoco/index.html`

The project achieves 68% overall instruction coverage and
74% branch coverage, excluding automatically generated
JMH classes.

All 21 manual acceptance tests performed on a 5 MiB
document passed successfully.

## 3. Usage Instructions

### Text Editing

Use the main editing area to enter, modify and select text.
The toolbar provides access to standard editing operations,
including copy, cut, paste, undo and redo.

### File Management

- **New:** Create a new document.
- **Open:** Load an existing text file.
- **Save:** Save the current document.
- **Save As:** Save the document under a different name.

The application displays a confirmation dialog when closing
or replacing a document containing unsaved modifications.

### Search and Replace

Open the Search menu or use Ctrl+F .

- Enter the text to search for.
- Select Find Next to navigate between occurrences.
- Enter replacement text and select Replace or Replace All.

Replacement operations support undo and redo.

### Spell Checking

Select a word or position the cursor inside it, right-click,
and open the Spelling submenu.

The application displays available spelling suggestions and
allows the user to replace the word or add it to the
dictionary for the current session.

### Rope Visualization

Select **View > Rope Visualization** to open a separate
experimental workspace with a document preview, insertion and deletion
controls, a 5 MiB test document generator and operation timings.
Drag the divider to resize the tree and statistics panel. Use **Use editor text**
to copy the current document into the workspace without modifying the editor.

Toggle **View > Live Rope Inspector** to inspect the actual open document
in a sidebar on the right. Drag the divider to resize it. Its visualization
updates automatically after edits, using a debouncing mechanism to avoid
unnecessary refreshes. Hover over a tree node to read its complete label.

### Performance Benchmarking

Select View > Performance Benchmarks to visualize and
compare benchmark results.

To execute the JMH benchmarks manually:

```bash
mvn clean package -DskipTests
java -jar target/benchmarks.jar
```

### Automated JMH Performance Report

The project includes a dedicated GitHub Actions workflow
(`performance.yml`) for automated performance benchmarking.

The workflow executes JMH benchmarks to evaluate the
performance of the Rope data structure and compare it
against StringBuilder.

It automates:

- Benchmark compilation and execution.
- Collection of performance measurements.
- Performance and scalability analysis.
- Generation of benchmark results and reports.
- Publication of results as downloadable workflow artifacts.

To access the performance report:

1. Open the repository on GitHub.
2. Navigate to the Actions tab.
3. Select the performance benchmarking workflow.
4. Open a successful workflow execution.
5. Download the generated benchmark artifacts.

The generated JSON benchmark results can also be imported
into the application's Performance Benchmarks interface
for graphical visualization and comparison.

The performance workflow is separated from the standard
CI pipeline to avoid running computationally expensive
benchmarks on every code modification.

### Keyboard Shortcuts

| Shortcut | Operation |
|---|---|
| Ctrl + N | New document |
| Ctrl + O | Open document |
| Ctrl + S | Save |
| Ctrl + Shift + S | Save As |
| Ctrl + Z | Undo |
| Ctrl + Y | Redo |
| Ctrl + X | Cut |
| Ctrl + C | Copy |
| Ctrl + V | Paste |
| Ctrl + A | Select All |
| Ctrl + F | Find |




