# Compiler tests

Compiler annotation tests extend `AbstractKlassCompilerErrorTestCase`. Each test compiles one `.klass` input from `src/test/inputresources` and compares every error and warning against a recorded file.

## Expected files

Each annotation is recorded in its own file, named `<Test>-<line>-<column>-<CODE>.log`, under `src/test/resources`. An annotation with no file fails the test, and so does a file with no annotation.

Editing the `.klass` input shifts line numbers, so the files for every annotation below the edit are renamed. Re-record after editing, as described in [testing with recorded files](../../AGENTS.md#testing-with-recorded-files), and check that the deleted and added files pair up.

## Add a test case

Add to the existing `.klass` input for that annotation code before creating a new test class. Include the cases that must stay quiet next to the ones that must report, with names ending in `OK`.

When changing a rule, find out whether the example models trip it. Compile the example models and compare the annotations before and after.
