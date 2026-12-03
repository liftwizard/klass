# Coverage example

`coverage-example.klass` is the model the framework's own tests run against. Its classes exist to exercise one scenario each.

## Add a dedicated class for each scenario

Do not reuse an existing class in a new association because it happens to have the right shape. A class named `VersionedOwnedOneToManyTarget` in a test that does not depend on versioning or ownership misleads the reader. Add small classes named for the scenario.

Reuse also has side effects. A new reference to an owned class raises `WRN_ORP_CSC`, and a temporal class has no foreign key constraint, which hides wrong data that a non-temporal class would reject.

## Change everything a new class needs

A class added to `coverage-example.klass` also needs:

- Its three concrete Reladomo classes in `coverage-example-reladomo-pojos/src/main/java`: `<Name>`, `<Name>DatabaseObject`, and `<Name>List`. Copy an existing set.
- An entry in each hand-written `ReladomoRuntimeConfiguration.xml` that lists classes, including the one in `klass-reladomo-persistent-writer-test`.
- A full re-record, as described in [testing with recorded files](../../AGENTS.md#testing-with-recorded-files).

Declare a class before any class that requires it through a `[1..1]` association end, or the compiler reports `ERR_ASO_ORD`.

## Check the compiler output

A model change must add no compiler warnings. Read the Klass compiler's output in the build log, not only the test results.

## Sample data

`CoverageExampleApplicationTest` runs against rows that `SampleDataGenerator` creates for every class, with values like `<Class> <property> 1 ☝`. Check what the generator stores before writing a case that depends on a row existing or not existing.
