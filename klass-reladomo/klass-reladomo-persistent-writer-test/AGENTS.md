# Persistent writer tests

`PersistentWriterValidatorTest` holds the validation and synchronization cases for the persistent writer. Add cases to it; do not add a test class. Recording and re-recording are described in [testing with recorded files](../../AGENTS.md#testing-with-recorded-files).

## Add a test case

A case is a line in `validateAllCases` or `synchronizeAllCases` plus files named `PersistentWriterValidatorTest.<Operation>_<Class>.<case>`:

- The input, `.json5`, under `src/test/inputresources`.
- For a validate case, the recorded `.errors.json` and `.warnings.json` under `src/test/resources`.
- For a synchronize case, the recorded `.json`, which is the persisted instance serialized through the projection named in the call. Pass the expected `mutationOccurred` value as the last argument.

Errors, warnings and persisted data stay in separate recorded files. A request returns either errors and warnings or data, never both, and the files mirror that.

When a case needs the same request body as the case of the same name for another operation, pass the other case's prefix, such as `Update_PropertiesOptional`, as the third argument to `validate`, which then reads that input. Do not copy the file.

Rows the case needs go in `src/test/resources/test-data/<fully qualified class>.csv`, and each new file is added to the list at the top of the test class.

## Write the input

- Include only the properties the case depends on. Leave out the root key on create, and leave out properties of nested references that the projection does not write. Each one adds a warning that has nothing to do with the case.
- A validate case runs the JSON validation first and stops there when it reports errors, as the resources do. A case about a check that needs the database must send JSON that the first pass accepts, or the check never runs.
- Name a value for its role: `"missing target"`, not `"target 2"`.
- Name the case for what it checks, using the model's own terms: `validate_missing_target`, `validate_target_without_parent`.

A warnings file other than `[]` should be there because the case is about that warning.

## Assert through recorded files

Assert persisted state by reading more of it into the recorded JSON through a projection. Do not add helper methods that assert individual fields, and do not hand-write code that reads rows back.

## Record wrong behavior before a fix

In the coverage pull request of a [bug fix](../../AGENTS.md#bug-fixes), record what the code does today:

- When validation accepts bad input, record the empty `.errors.json` and put a `// TODO` comment above the case saying what it should report.
- When the validator or the replacer throws, wrap the call in `assertThatThrownBy` and assert the exception type and message. The fix replaces it with the plain case.
- A 500 response body contains a random log id, so an application test asserts the status alone with `assertResponseStatus`. The fix switches it to `assertResponse` with the recorded body.
