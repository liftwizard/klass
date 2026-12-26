# Coverage example

`coverage-example.klass` is the model the framework's own tests run against. Its classes exist to exercise one scenario each. It is meant to be exhaustive, not realistic, and it should stay consistent with itself.

## Model test scenarios here, not in stackoverflow

A test that needs new classes, properties, projections or services adds them to `coverage-example.klass`, not to the stackoverflow example. The stackoverflow example is a realistic sample application and stays small. `CoverageExampleApplicationTest` also asserts the exact number of queries for every request, which the stackoverflow tests do not.

## Add a dedicated class for each scenario

Do not reuse an existing class in a new association because it happens to have the right shape. A class named `VersionedOwnedOneToManyTarget` in a test that does not depend on versioning or ownership misleads the reader. Add small classes named for the scenario.

Reuse also has side effects. A new reference to an owned class raises `WRN_ORP_CSC`, and a temporal class has no foreign key constraint, which hides wrong data that a non-temporal class would reject.

Name a class for its place in the scenario as a reader walks it. A class that becomes the root of a projection should not be called a leaf.

Before adding a shape, check that the compiler should allow it. The same relationship declared twice between the same two classes is a mistake to reject, not a scenario to cover.

Do not change an existing class to suit a new scenario, for example by dropping `systemTemporal` from it.

## Change everything a new class needs

A class added to `coverage-example.klass` also needs:

- Its three concrete Reladomo classes in `coverage-example-reladomo-pojos/src/main/java`: `<Name>`, `<Name>DatabaseObject`, and `<Name>List`. Copy an existing set.
- An entry in each hand-written `ReladomoRuntimeConfiguration.xml` that lists classes, including the one in `klass-reladomo-persistent-writer-test`.
- A full re-record, as described in [testing with recorded files](../../AGENTS.md#testing-with-recorded-files).

Declare a class before any class that requires it through a `[1..1]` association end, or the compiler reports `ERR_ASO_ORD`.

## Check the compiler output

A model change must add no compiler warnings. Read the Klass compiler's output in the build log, not only the test results.

## Application tests

`CoverageExampleApplicationTest` covers behavior through HTTP requests and recorded responses. Add a case in that style, as described in [testing with recorded files](../../AGENTS.md#testing-with-recorded-files).

- Do not assert with SQL against the database, and do not copy production code into the test. If the test needs logic that production code has, extract a method there and call it.
- A new model feature should show up in a recorded JSON response, not only in a text dump written for it.
- When a class is added in several variants, such as a subclass next to its superclass, give each variant its own coverage and fix pair.

## Database retrieval counts

Every request in `CoverageExampleApplicationTest` asserts the exact number of database retrievals it causes.

- Count one request in each counted block, with the caches cleared first, so the number does not depend on what ran before.
- A count that rises in a pull request is investigated and explained in that pull request. A read that is not needed is removed there, not recorded.
- Never settle a count that varies with a retry, a range or a higher number. Find what varies. Reladomo's partial cache holds a row that was only inserted through a weak reference, so a garbage collection between the write and a later read adds a retrieval; count only the call under test, and do not let the count span work that reads such rows back.
- Do not add retrieval counts to the StackOverflow example.

## Sample data

`CoverageExampleApplicationTest` runs against rows that `SampleDataGenerator` creates for every class, with values like `<Class> <property> 1 ☝`. Check what the generator stores before writing a case that depends on a row existing or not existing.
