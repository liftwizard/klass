# Compiler tests

Compiler annotation tests extend `AbstractKlassCompilerErrorTestCase`. Each test compiles one `.klass` input from `src/test/inputresources` and compares every error and warning against a recorded file.

## Expected files

Each annotation is recorded in its own file, named `<Test>-<line>-<column>-<CODE>.log`, under `src/test/resources`. An annotation with no file fails the test, and so does a file with no annotation.

Editing the `.klass` input shifts line numbers, so the files for every annotation below the edit are renamed. Re-record after editing, as described in [testing with recorded files](../../AGENTS.md#testing-with-recorded-files), and check that the deleted and added files pair up.

## Add a test case

Add to the existing `.klass` input for that annotation code before creating a new test class. A feature gets its own test class and input, like the other features; do not add its cases to a general test such as `KlassCompilerTest`.

Keep the cases that must stay quiet in the same input as the ones that must report, with names ending in `OK`. Put the valid cases at the top and the invalid cases below them, so that a case needs no comment to say which it is.

- Name each class for what its case shows, such as `RequiredDigestOptionalContent`, and give paired cases matching names, such as `MaxOnly` and `MinOnly`. When a case has an obvious mirror image, add it.
- Comment a case only when the reason it is valid or invalid is not obvious from the model.
- Do not add a case that an existing test for another annotation already covers, such as a class with no key or an unsupported multiplicity, and do not add a happy path that every other model already exercises.
- Each case should draw only the errors it is there for. A case that also trips an unrelated rule hides what it tests.

## Change a rule

When changing a rule, find out whether the example models trip it. Compile the example models and compare the annotations before and after.

- When a new rule fires in an existing test's input, do not edit that input to add or avoid errors that are not its subject. An input that deliberately contains the mistake stays as it is.
- When the new error belongs in an existing test, re-record it. Do not add production code that skips the rule to keep a test model compiling.
- When a rule covers only some kinds of element so far, say so with a `// TODO` in the code.
