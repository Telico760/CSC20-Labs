# Matrix Calculator — Java Swing (Canvas submission)

Java 8-compatible Eclipse project demonstrating a `matrix` package, matrix objects, basic operations, a Swing GUI, and a separate test program.

## Source files

- `src/matrix/Matrix.java` — matrix object, encapsulation, instance methods `add`, `subtract`, `multiply`.
- `src/matrix/MatrixOperations.java` — matrix arithmetic algorithms and dimension validation.
- `src/matrix/MatrixCalculatorApp.java` — Swing GUI; creates matrix objects and invokes their operations.
- `src/matrix/MatrixOperationsTest.java` — separate test program with expected results and invalid-dimension checks.

## Run in Eclipse

1. File → Import → General → Existing Projects into Workspace.
2. Select this extracted folder as the root directory and import `MatrixCalculator`.
3. In Package Explorer, right-click `MatrixCalculatorApp.java` → Run As → Java Application.
4. To run the tests, right-click `MatrixOperationsTest.java` → Run As → Java Application.

## Run in terminal

```sh
mkdir -p out
javac -source 8 -target 8 -d out src/matrix/*.java
java -cp out matrix.MatrixOperationsTest
java -cp out matrix.MatrixCalculatorApp
```

Expected test summary: `All 9 tests passed.`

The source code is the authoritative submission. Compile it in Eclipse or with the included build script.
