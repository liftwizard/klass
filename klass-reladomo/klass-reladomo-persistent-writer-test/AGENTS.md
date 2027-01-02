# Persistent writer tests

Add validation and synchronization cases for the persistent writer to `PersistentWriterValidatorTest`. Do not add a test class, because it would need its own copy of that class's extensions and its list of test data files.

## Add a test case

A case is a call in `validateAllCases`, `synchronizeAllCases` or `createAllCases`, plus an input file under `src/test/inputresources` and recorded files under `src/test/resources`. Copy the file names from a similar case. Pass the expected number of database queries as the last argument, so that the test shows when the count goes up or down.

When a case for another operation already has the same request body, do not copy its input file, because the copies can drift apart. Pass that case's prefix, such as `Update_PropertiesOptional`, as the third argument to `validate`.

## Write the input

- After you write a test case, check its recorded errors and warnings. Try to minimize the ones that are unrelated to what is under test, because they hide what the case is for.
- When a case is about a check that needs the database, send JSON that passes the JSON validation. Otherwise validation stops there, and the check never runs.
- Name a value for its role, such as `"missing target"`, not `"target 2"`, so that the recorded error is clear without looking up the data.

## Assert through recorded files

Assert persisted data as a whole recorded JSON file, serialized through a projection, because a whole file also shows changes that nobody thought to check. To check more, use a projection that reads more of the data.

Do not assert single fields, query the database with SQL, write code that reads rows back, or add a helper method for one test.

## Red/green TDD in this module

In the red step of red/green TDD, record what the code does today. When validation accepts bad input, record the empty `.errors.json` and put a `// TODO` comment above the case saying what it should report, so that nobody takes the empty file for the right result. When the validator or the replacer throws, assert the exception type and message with `assertThatThrownBy`. The green step removes the comment or the assertion and records the right result.
