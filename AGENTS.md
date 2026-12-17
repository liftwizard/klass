# Klass

This file is an index. Each line under module instructions points to the `AGENTS.md` that holds the rules for one module, and that file loads when you work there. Rules that apply to every module are in this file.

## Module instructions

- [Coverage example](xample-projects/coverage-example/AGENTS.md) — adding classes to `coverage-example.klass`, everything that has to change with it, and the application tests
- [Persistent writer](klass-reladomo/klass-reladomo-persistent-writer/AGENTS.md) — incoming-data validators and the synchronizer: strict input, errors over exceptions
- [Persistent writer tests](klass-reladomo/klass-reladomo-persistent-writer-test/AGENTS.md) — `PersistentWriterValidatorTest` cases, their inputs, and test data
- [Reladomo data store](klass-reladomo/klass-data-store-reladomo/AGENTS.md) — reading and writing through the superclass chain by walking the Klass model
- [JSON deserializer](klass-serializers/klass-deserializer-json/AGENTS.md) — the validators that need no database, and the context they report errors with
- [Model converters](klass-model-converters/AGENTS.md) — compiler errors: what they say, what they underline, and when to leave one out
- [Compiler tests](klass-model-converters/klass-compiler-tests/AGENTS.md) — compiler annotation tests, their `.klass` inputs and `.log` files
- [Grammar](klass-model-converters/klass-grammar/AGENTS.md) — adding syntax to `Klass.g4`
- [Generators](klass-generators/AGENTS.md) — model questions belong in the model, and generated output is tested through recorded files

## Everywhere

- Say "expected file" or "recorded file". Never "golden".
- Write Javadoc one sentence per line. Never break a line in the middle of a sentence.
- Extend an existing test class and add a case to it before creating a new test class.
- Load the `code:test-data` skill before writing or changing test inputs.
- Write a static call as `ClassName.method()`, and place a private helper after its first caller.
- Write a commit message as one line that starts with a present-tense verb and ends with a period.
- Keep code where it is. Moving or reordering a method makes the diff larger than the change. Add new code next to the code it replaces.
- Do not move code and edit it in the same commit. A reviewer cannot see what changed inside moved lines, so make the move alone and put renames and logic changes in a separate pull request.
- Do not add a comment that says what the code or the test case already makes obvious. Delete a method override whose body is empty and inherit the superclass method.
- Keep existing comments and `TODO`s unless the change resolves them.
- Leave a `// TODO` where a change deliberately stops short: a case that is rejected for now, a rule added for one kind of element and not the others.
- When a class implements an interface, keep the interface name whole at the start or end of the class name: `BootstrapIdCriteriaVisitor` for a `CriteriaVisitor`, not `BootstrapCriteriaIdVisitor`.
- Read a test's model, query or request body from a file under `src/test/inputresources` with `FileSlurper.slurp()`. Do not write it as a string inside the test.
- Do not add a test for behavior that an existing test already covers, and do not keep a narrow unit test once a fuller test records the same thing.
- A test model should have a shape that a real domain could have. When a case is hard to picture, use a recognizable one, such as a node, its parent node and a one-to-one detail.
- Compute a value once. Do not call the same lookup for an element in one pass and again in the next; keep the results by index and reuse them.
- When several items are in conflict, such as children that share a key, report every one of them, including the first.
- When a change fixes one code path, fix its twin in the same round: the create and update validators, the example applications and the archetype templates that mirror them.

## Ask the domain model

Code that reads the domain model asks it through instance methods on the interfaces in `klass-model-meta-interface`.

- When a call site combines several model calls to answer a question about a property, association end or class, such as `keyProperty.getKeysMatchingThisForeignKey().containsKey(associationEnd)`, add an instance method for the question to the model interface. Do the same for a static helper that takes a model element as its argument.
- When the same filter over properties appears in a second caller, move it into the model. Generators and serializers then agree on which properties are stored, derived or synthetic.
- Do not find an element by searching for its name when the model can lead there: use the property's owning classifier, the association end's owning class, or a lookup such as `getDeclaredAssociationEndByName`. If the direct lookup is missing, add it.
- Do not use reflection to find out a type or a property that the model already describes.
- A model lookup should take constant time. Do not answer one with a scan over all properties or association ends on every call.

## Java

- Return `Optional` rather than a nullable value, and consume it with `map`, `flatMap`, `filter` or `ifPresent`. Do not check `isEmpty()` or `isPresent()` from outside and then call `get()`.
- Do not return `Optional` from a method that always has a result.
- Build a list in a mutable collection and call `toImmutable()` at the end. Adding to an `ImmutableList` in a loop copies it each time.
- Use the Eclipse Collections `With` forms, such as `collectWith` and `selectWith`, when a lambda only passes one extra argument through.
- Keep a helper class in the same package as the one class that uses it, and do not extract a static utility for a single caller.

## Pull requests

- A pull request holds one change, in one commit. A change that the commit message does not describe, such as a modifier dropped from an unrelated class, a reordered method or groundwork for later work, goes in its own pull request.
- When a pull request mixes changes that can be reviewed apart, split it, so that each recorded-file diff can be traced to one cause.
- Work that review turns up but that the pull request does not need goes in a new pull request at the end of the stack, or outside the stack when it can land in any order. Do not grow the pull request under review.
- When a pull request at the bottom of a stack needs more work, move it out of the stack so that the ones above it can land.

## Bug fixes

Land a bug fix as two stacked pull requests.

The first adds test coverage only, and records the current wrong behavior as it is: a 500 response, a nonsense compiler error, invalid input that is accepted. Check that the recorded output really shows the bug. New example-model classes, and the full re-record they need, belong in this pull request.

The second holds the fix. Its diff shows the recorded files changing from the wrong behavior to the right one, which is what proves the improvement.

Anything the first pull request adds only to assert the wrong behavior, such as a helper method or an `assertThatThrownBy` block, is removed by the second. The case itself stays: the fix removes the wrapper, not the test. After the pair, the test class differs from before only by the new case.

## Testing with recorded files

Most tests in this repository compare output against an expected file through Liftwizard's file-match extension. Test inputs live under `src/test/inputresources`, and expected files live under `src/test/resources`, both in the test class's package.

Use this style for new coverage too. Generated source code, serialized responses and generated sample data are each asserted as a whole recorded file, not through assertions on single fields, SQL queries or helper methods written for one test. To check more, read more into the recorded file.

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
