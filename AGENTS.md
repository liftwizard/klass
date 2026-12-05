# Klass

This file is an index. Each line under module instructions points to the `AGENTS.md` that holds the rules for one module, and that file loads when you work there. Rules that apply to every module are in this file.

## Module instructions

- [Coverage example model](xample-projects/coverage-example/AGENTS.md) — adding classes to `coverage-example.klass`, and everything that has to change with it
- [Persistent writer](klass-reladomo/klass-reladomo-persistent-writer/AGENTS.md) — incoming-data validators and the synchronizer: strict input, errors over exceptions
- [Persistent writer tests](klass-reladomo/klass-reladomo-persistent-writer-test/AGENTS.md) — `PersistentWriterValidatorTest` cases, their inputs, and test data
- [Compiler tests](klass-model-converters/klass-compiler-tests/AGENTS.md) — compiler annotation tests and their `.log` files

## Everywhere

- Say "expected file" or "recorded file". Never "golden".
- Write Javadoc one sentence per line. Never break a line in the middle of a sentence.
- Extend an existing test class and add a case to it before creating a new test class.
- Load the `code:test-data` skill before writing or changing test inputs.
- Write a static call as `ClassName.method()`, and place a private helper after its first caller.
- Write a commit message as one line that starts with a present-tense verb and ends with a period.
- Keep code where it is. Moving or reordering a method makes the diff larger than the change.
- Compute a value once. Do not call the same lookup for an element in one pass and again in the next; keep the results by index and reuse them.
- When several items are in conflict, such as children that share a key, report every one of them, including the first.
- When a change fixes one code path, fix its twin in the same round: the create and update validators, the example applications and the archetype templates that mirror them.

## Bug fixes

Land a bug fix as two stacked pull requests.

The first adds test coverage only, and records the current wrong behavior as it is: a 500 response, a nonsense compiler error, invalid input that is accepted. Check that the recorded output really shows the bug. New example-model classes, and the full re-record they need, belong in this pull request.

The second holds the fix. Its diff shows the recorded files changing from the wrong behavior to the right one, which is what proves the improvement.

Anything the first pull request adds only to assert the wrong behavior, such as a helper method or an `assertThatThrownBy` block, is removed by the second. After the pair, the test class differs from before only by the new case.

## Testing with recorded files

Most tests in this repository compare output against an expected file through Liftwizard's file-match extension. Test inputs live under `src/test/inputresources`, and expected files live under `src/test/resources`, both in the test class's package.

### Run a test against its expected files

Run with `LIFTWIZARD_FILE_MATCH_RULE_RERECORD` unset. Check the environment first, because a shell may export it:

```bash
env -u LIFTWIZARD_FILE_MATCH_RULE_RERECORD mvn test -am -pl <module>
```

With the variable unset, a missing expected file is created and the test still fails. That failure is the red step for a new test case.

### Re-record expected files

Set `LIFTWIZARD_FILE_MATCH_RULE_RERECORD=true` and run the tests. Re-recording deletes every file in the test's resource directory that the run did not read, so afterwards check `git status` for deletions and restore any that are unrelated.

Never edit an expected file by hand when the test can produce it. If you do edit one by hand, say so when you report the change.

### Re-record after changing a model

Expected files across many modules contain sequential ids and generated names derived from the example models. After adding or removing anything in an example `.klass` file, re-record with the full suite from a clean build:

```bash
mvn clean test --fail-at-end
```

Use `clean` after switching branches too. Generated sources left in `target` by another branch fail the build with "cannot find symbol".

Two pull requests that both add to the same example model conflict in these files when one merges. Resolve by taking main's version of the expected files and re-recording, not by merging the files.

### Keep expected output about the test case

An expected file should contain only what its test case is named for. If it contains a warning or field unrelated to the case, remove the test input that causes it, and check the sibling cases for the same thing.
