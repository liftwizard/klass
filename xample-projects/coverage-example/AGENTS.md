# Coverage example

`coverage-example.klass` is the model the framework's own tests run against. It is meant to be exhaustive in code coverage, not realistic.

Cover both sides of each dimension.

- For a class: temporal and non-temporal, natural key and synthetic key.
- For an association: owned and unowned, to-one and to-many, between two classes and to itself, and a foreign key that is part of the natural key and one that is separate. Also associate two different kinds of class, such as a temporal class with a non-temporal one, in both directions.
- For nesting: children and grandchildren.

Do not cover every combination of these, because there are too many. Add a combination only when it runs code that no other scenario does.

Name classes and associations consistently, so that the name says what it covers, as in `TemporalOwnedSyntheticSelfOneToManyNode`. `Source` and `Target` give the direction of an association, and the owned end is always the target. A self association always has `Self` in its name. Where there are more levels, use `Parent`, `Child` and `Grandchild`.

## Model test scenarios here, not in stackoverflow

A test that needs new classes, properties, projections or services adds them to `coverage-example.klass`, not to the stackoverflow example. The stackoverflow example is a realistic sample application and stays small.

## Reuse a class only where it fits the scenario

Reuse a class where that keeps the generated code small or avoids duplicate errors. Add a new class where reuse would mislead the reader or cause compiler errors that have nothing to do with the scenario. For example, `VersionedOwnedOneToManyTarget` is misleading in a test that does not depend on versioning or ownership, and a new reference to an owned class raises `WRN_ORP_CSC`.

Reuse also has side effects. A new reference to an owned class raises `WRN_ORP_CSC`, and a temporal class has no foreign key constraint, which hides wrong data that a non-temporal class would reject.

Name a class for its place in the scenario as a reader walks it. A class that becomes the root of a projection should not be called a leaf.

Before adding a shape, check that the compiler should allow it. The same relationship declared twice between the same two classes is a mistake to reject, not a scenario to cover.

Do not change an existing class to suit a new scenario, for example by dropping `systemTemporal` from it.

## Change everything a new class needs

A class added to `coverage-example.klass` also needs:

- Its three concrete Reladomo classes in `coverage-example-reladomo-pojos/src/main/java`: `<Name>`, `<Name>DatabaseObject`, and `<Name>List`. Copy an existing set.
- A hand-written `ReladomoRuntimeConfiguration.xml` belongs to one unit test and lists only the classes that test uses. Add the class there when you add a case for it to that test, such as `PersistentWriterValidatorTest`. The application tests use the generated configuration, which lists every class.
- For an abstract class, its name in the hand-written list of type resolvers in `GraphQLQueryToOperationConverterTest.getRuntimeWiring()`, in `liftwizard-reladomo-graphql-operation-test`. Without it every test in that class fails with `There is no type resolver defined for interface / union '<Name>' type`.
- A full re-record, as described in [testing with recorded files](../../AGENTS.md#testing-with-recorded-files).

Verify a change to `coverage-example.klass` with `mvn -B clean verify` over the whole reactor before pushing. Building a subset of modules is fine while iterating, but the modules that hold recorded files are not the only ones that build this model.

Declare a class before any class that requires it through a `[1..1]` association end, or the compiler reports `ERR_ASO_ORD`.

## Check the compiler output

A model change must add no compiler warnings. Read the Klass compiler's output in the build log, not only the test results.

## Application tests

`CoverageExampleApplicationTest` covers behavior through HTTP requests and recorded responses. Add a case in that style, as described in [testing with recorded files](../../AGENTS.md#testing-with-recorded-files).

- Do not assert with SQL against the database, and do not copy production code into the test. If the test needs logic that production code has, extract a method there and call it.
- In the red step, assert a 500 response with `assertResponseStatus`, because its body contains a random log id. The green step switches to `assertResponse` with the recorded body.
- A new model feature should show up in a recorded JSON response, not only in a text dump written for it.
- When a class is added in several variants, such as a subclass next to its superclass, give each variant its own coverage and fix pair.

## Database retrieval counts

Every request in `CoverageExampleApplicationTest` asserts the exact number of database retrievals it causes.

- Count one request in each counted block, with the caches cleared first, so the number does not depend on what ran before.
- A count that rises in a pull request is investigated and explained in that pull request. A read that is not needed is removed there, not recorded.
- Measure a change that adds or removes a deep fetch, or moves a read, with several rows at each level, before and after. One row at each level hides whether a read happens once for each row or once for each level. Skipping the deep fetches of sibling subclasses lowered a one-row count by one and raised the several-rows `DELETE` by one for each child.
- A fixed rise for each request can be the price of a read that happens once for each level instead of once for each row. When a pull request keeps such a rise, state the trade with the several-rows counts.
- A deep-fetch node that no Klass code reads can still be doing work. Reladomo's cascade delete looks for every dependent subclass row itself, and the deep fetch is what batches those lookups. Do not remove one as unused without the several-rows measurement.
- Never settle a count that varies with a retry, a range or a higher number. Find what varies. Reladomo's partial cache holds a row that was only inserted through a weak reference, so a garbage collection between the write and a later read adds a retrieval; count only the call under test, and do not let the count span work that reads such rows back.
- Do not add retrieval counts to the StackOverflow example.

## Sample data

`CoverageExampleApplicationTest` runs against rows that `SampleDataGenerator` creates for every class, with values like `<Class> <property> 1 ☝`. Check what the generator stores before writing a case that depends on a row existing or not existing.
