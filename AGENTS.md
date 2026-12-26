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

## Before pushing

Each of these is a check to run on the finished change, not a rule to keep in mind.

- A change to a compiler error: [check the recorded errors](klass-model-converters/AGENTS.md#check-the-recorded-errors-before-pushing), token by token.
- List the comment and Javadoc lines the commit adds, and delete the ones the rule under Everywhere does not allow.
- Rebase onto the latest `main`, as described under [pull requests](#pull-requests), and re-record expected files when the rebase crossed a model or shared test change.
- Run what [only the pull request build runs](#checks-that-only-the-pull-request-build-runs).

## Everywhere

- Say "expected file" or "recorded file". Never "golden".
- Write Javadoc one sentence per line. Never break a line in the middle of a sentence.
- Extend an existing test class and add a case to it before creating a new test class.
- Load the `code:test-data` skill before writing or changing test inputs.
- Write a static call as `ClassName.method()`, and place a private helper after its first caller.
- Write a commit message as one line that starts with a present-tense verb and ends with a period.
- Keep code where it is. Moving or reordering a method makes the diff larger than the change. Add new code next to the code it replaces.
- Do not move code and edit it in the same commit. A reviewer cannot see what changed inside moved lines, so make the move alone and put renames and logic changes in a separate pull request.
- Spell out full words in names, in generated code too. An alias in generated SQL is `owning` or `aggregated`, not `t` or `c`.
- Write few comments and keep each to one short sentence. Javadoc a method, field or enum constant only when a reader cannot get the point from its name and type, such as a non-obvious reason. A new method gets no Javadoc by default, on the model interfaces least of all; the name carries the meaning. Do not add a comment that says what the code or the test case already makes obvious. Delete a method override whose body is empty and inherit the superclass method.
- A change does not lengthen Javadoc or add comments to explain itself. Say only what the code does not, and when a pull request touches a Javadoc, leave it no longer than it was; delete it if the name and types already say it.
- A comment that explains what a method does means the method is misnamed. Rename the method and delete the comment. A method that reads only keys is `extractKeyPropertyFromJson`, not `extractDataTypePropertyFromJson` with a comment that says it is for keys.
- Keep existing comments and `TODO`s unless the change resolves them.
- A pull request adds no comments and no Javadoc by default. Before pushing, list the comment and Javadoc lines the commit adds and delete each one that is not a `TODO`, a tool directive such as `// language=JAVA`, or a fact the code cannot show.
- Before hand-writing a string utility such as escaping, unescaping or case conversion, look for it in a library the build already manages, such as commons-text (`StringEscapeUtils.unescapeJava`). Use the library when its result is the same for every input that can reach the code.
- Leave a `// TODO` where a change deliberately stops short: a case that is rejected for now, a rule added for one kind of element and not the others.
- When a change makes an unsupported feature fail cleanly, such as a 400 in place of a 500, keep the `// TODO` that says the feature is meant to be supported, and move it to the place that now rejects the input. Word the error as not supported yet, not as an invalid value.
- When a class implements an interface, keep the interface name whole at the start or end of the class name: `BootstrapIdCriteriaVisitor` for a `CriteriaVisitor`, not `BootstrapCriteriaIdVisitor`.
- Read a test's model, query or request body from a file under `src/test/inputresources` with `FileSlurper.slurp()`. Do not write it as a string inside the test.
- Do not add a test for behavior that an existing test already covers, and do not keep a narrow unit test once a fuller test records the same thing.
- A test model should have a shape that a real domain could have. When a case is hard to picture, use a recognizable one, such as a node, its parent node and a one-to-one detail.
- Compute a value once. Do not call the same lookup for an element in one pass and again in the next; keep the results by index and reuse them.
- When several items are in conflict, such as children that share a key, report every one of them, including the first.
- When a change fixes one code path, fix its twin in the same round: the create and update validators, the example applications and the archetype templates that mirror them.
- A refactoring that changes no behavior and no recorded file must make the code shorter. Check `git diff --shortstat` first, and do not open a pull request for one that adds net lines.
- Do not inspect text written in a language with a regular expression when a parser for that language is available. Parse it, walk the tree, and resolve each name against the model.
- When review feedback names a pattern, fix every instance of it, in the sibling cases and in the other open pull requests, and add the rule to the `AGENTS.md` it belongs in.

## What `private` means

`private` keeps data from being exposed by accident. It does not make data unwritable.

- A private property or association end is accepted in a request body, like any other member, by anyone who may write the object.
- Generators that produce reads, such as the fragment and projection generators, leave private members out.
- A dynamic read endpoint such as GraphQL must never serialize a private member, by any path: nested objects, fragments, criteria, ordering or the schema itself.
- Whether a hand-written projection may include a private member is not decided yet. Do not remove the compiler error for it without asking.
- A temporal range (`system`, `valid`) is special, but `private` is not the modifier for it. Code that leaves a temporal range out asks the model whether the property is a temporal range.

## Ask the domain model

Code that reads the domain model asks it through instance methods on the interfaces in `klass-model-meta-interface`.

- When a call site combines several model calls to answer a question about a property, association end or class, such as `keyProperty.getKeysMatchingThisForeignKey().containsKey(associationEnd)`, add an instance method for the question to the model interface. Do the same for a static helper that takes a model element as its argument.
- When the same filter over properties appears in a second caller, move it into the model. Generators and serializers then agree on which properties are stored, derived or synthetic.
- Do not find an element by searching for its name when the model can lead there: use the property's owning classifier, the association end's owning class, or a lookup such as `getDeclaredAssociationEndByName`. If the direct lookup is missing, add it.
- Do not use reflection to find out a type or a property that the model already describes.
- A model lookup should take constant time. Do not answer one with a scan over all properties or association ends on every call.
- A helper with one or two trivial callers does not belong on a model interface. Inline it, as `getDeclaredAssociationEnds().select(AssociationEnd::isOwned)`, and add a method only when the question is asked in several places or takes more than one step.

## Java

- Return `Optional` rather than a nullable value, and consume it with `map`, `flatMap`, `filter` or `ifPresent`. Do not check `isEmpty()` or `isPresent()` from outside and then call `get()`.
- Assign a `@Nonnull` constructor parameter to its field through `Objects.requireNonNull()`. Leave out the check only where the value is legitimately nullable, and annotate that parameter `@Nullable`.
- Write a type name such as `__typename` in serialized output only where both hold: the property's declared type in the domain model is abstract, and the object is inside the composite, meaning it is the root or the value of an owned reference property. Decide from the model, not from the instance and not from the class the projection is written on. A reference out of the composite carries only its keys, and a write never needs its concrete class. A property declared with a concrete class, such as `rootProjection: RootProjection`, gets none.
- A serialized type name is always a concrete class. Assert that in the serializer at the point it writes the name, not in the data store; the name of an abstract class there means the stored object has no subclass row, which is a bug in whatever wrote it.
- Do not return `Optional` from a method that always has a result.
- Filter a view such as `keysView()` first and convert the result with `toImmutableList()`. Do not copy it into a list and then `reject` from the copy.
- Build a list in a mutable collection and call `toImmutable()` at the end. Adding to an `ImmutableList` in a loop copies it each time.
- Write every entry of a constant map the same way. When it has more entries than `Maps.immutable.of()` takes, write each one as its own `.newWithKeyValue(key, value)` line on `Maps.immutable.<K, V>empty()`, as `AntlrService.ALLOWED_CRITERIA_TYPES` does, and do not add the extra entries after an `of(...)`.
- Use the Eclipse Collections `With` forms, such as `collectWith` and `selectWith`, when a lambda only passes one extra argument through. The build rejects a lambda that captures a variable where a `With` form exists.
- Declare a local variable that is initialized with a literal as `var`.
- Do not call a method on the closing parenthesis of a call whose arguments span several lines, as in `).compile()`. Assign the result to a local variable first, then call the method on it.
- Keep the overloads of a method next to each other.
- End each generic type parameter name in `Type`, such as `ContextType` and `ClassifierType`, so it does not read as a class name used elsewhere.
- Do not take one item of a list with `getFirst()` or `getLast()` when it can hold more. Use every item, or use `getOnly()` where the list has exactly one by construction.
- Keep a helper class in the same package as the one class that uses it, and do not extract a static utility for a single caller.
- To join quoted items, `collect` each item to quote it and then call `makeString()`. Do not put the quotes in the start, separator and end arguments of `makeString`.
- A `select` next to a `reject` with the same predicate is one `partition`.
- Pass a method reference where one fits. When a lambda is needed, name its parameter for what it is, such as `foreignKey`, not `each` or `x`.
- Do not learn whether a call reported an error by comparing the size of a shared error list before and after. Ask through a method that says so, such as `ContextStack.runsWithoutError()`.
- Do not read from the database what is already in memory. An in-memory check that guards a read stays only when a test shows that it saves queries; measure before saying that it does.
- Trim each query count as far as it can go. A count that no longer grows with the rows is not finished while one of its queries is still avoidable; remove that query in a separate PR.

## Pull requests

- A pull request holds one change, in one commit. A change that the commit message does not describe, such as a modifier dropped from an unrelated class, a reordered method or groundwork for later work, goes in its own pull request.
- A commit message that lists several changes, such as "Infer X, warn about Y, and reject Z.", means that the pull request must be split. When review adds a change to a pull request, put it in its own pull request in the stack instead of adding it to the title.
- When a pull request mixes changes that can be reviewed apart, split it, so that each recorded-file diff can be traced to one cause.
- Work that review turns up but that the pull request does not need goes in a new pull request at the end of the stack, or outside the stack when it can land in any order. Do not grow the pull request under review.
- When a pull request at the bottom of a stack needs more work, move it out of the stack so that the ones above it can land.
- The title of a pull request is the subject of its commit, and its body is empty.
- Rebase a branch onto the latest `main` before pushing it. The build tests the merge with `main`, so a stale branch can pass or fail for reasons that are not in its diff.
- Do not change the content of a pull request after it is approved. If it has to change, say exactly which files changed and why, so that it can be approved again. There are two exceptions, where the approval stands and the report says exactly what changed. One is a re-record of expected files by the build after a rebase. The other is a line that the rebase drops because an earlier approved pull request in the same landing already added it, such as a duplicate import, provided that line is the whole difference.
- Every open pull request must merge cleanly with its base, including drafts and ones nobody is working on. A failing build is acceptable in a pull request under review; a conflict is not. After each merge to `main`, test-merge every open pull request and rebase the ones that conflict, with everything stacked on them.
- A clean merge does not show that expected files are current. After rebasing over a change to an example model or to a shared test, run the tests that record the pull request's expected files.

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

### Re-record after changing a generator

The generator plugins skip regenerating when the `.klass` inputs are unchanged. After a change to generator code, or to a model method that generators read, an incremental build keeps the old generated output in `target`, and the application tests run against it. Run `mvn clean verify` over the whole reactor.

### Record JSON so that formatting does not matter

The commit hooks format every `.json` file, including recorded files under `src/test/resources`. Record JSON with `JsonMatchExtension`, which compares the parsed JSON, not with `FileMatchExtension`, which compares bytes and fails after the hook has run. Do not use both extensions in one test resource directory, because re-recording deletes the files that the run did not read.

### Order GraphQL results

A GraphQL query with no `orderBy` returns rows in the order the cache holds them, and earlier reads in the same application change that order. Give the query an order, or run the GraphQL assertions before any other read.

### Read elements one at a time, not as whole lists

Do not record a whole list of elements, such as every class in the meta model, in one expected file. Such a file changes with every addition to the model, so unrelated pull requests conflict in it. Read a few elements by name or by key, each into its own small expected file, and choose them so that together they cover every shape.

- When the same elements are read through REST and through GraphQL, read the same ones under matching file names, so that the two forms of one element can be compared.
- Before deleting a recorded list, check that every shape in it still appears in a file that remains, and add a read for any that does not.
- A query that does return several rows orders them explicitly, by `ordinal` where the elements have one. Do not rely on a default order.

### Keep expected output about the test case

An expected file should contain only what its test case is named for. If it contains a warning or field unrelated to the case, remove the test input that causes it, and check the sibling cases for the same thing.

## Checks that only the pull request build runs

A module's tests passing locally does not mean the build passes. The pull request build also runs:

- OpenRewrite recipes, which require `var` for a local initialized with a literal, reject capturing lambdas, and make a test class package-private once it declares its own `@Test` method.
- Prettier line wrapping for Java.
- Checkstyle, which requires overloads to be adjacent.
- Dependency analysis, which fails on a declared dependency that is no longer used, such as one left behind after its imports were removed.

A commit made by `git rebase` or `git cherry-pick` does not go through the commit hooks, so check the formatting of a restacked branch before pushing it.

## Add a runnable Dropwizard module

- Pin `jakarta.inject:jakarta.inject-api` to 1.0.5 in the module group's `dependencyManagement` and add it as a runtime dependency. The managed 2.0.1 has no `javax.inject` classes, and Jersey fails with `NoClassDefFoundError: javax/inject/Singleton`.
- Exclude `javax.servlet-api`, `javax.annotation-api` and `javax.websocket-client-api` from Jetty's `javax-websocket-server-impl`.
- Exclude `org.hamcrest:hamcrest` from `dropwizard-testing`.
- Run the enforcer and dependency analysis profiles on the new module before calling it done. Plain `mvn verify` runs neither.
