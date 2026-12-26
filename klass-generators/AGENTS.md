# Generators

Each module here generates one kind of output from the domain model: Reladomo object files, database schemas, GraphQL fragments, projections, service resources and others.

## Keep model questions in the model

A generator decides what to emit; the model decides what is true. When two generators repeat the same filter, such as which data type properties are stored in a column, move it into the model as described in [ask the domain model](../AGENTS.md#ask-the-domain-model), and make the model method exclude everything it should, such as derived properties.

## Walk the model the same way in every generator

Generated projections and generated fragments expose the same properties, so they share one walk over the model. When changing the walk for one, change it for the other, and describe it with the terms already used for graph walks elsewhere.

- Start at the root class and include its key properties, even when one of them is a foreign key.
- Do not emit again, further down, a property or association end that was already emitted on the way there.
- Recursion without end is acceptable only on tree-like types, such as criteria. It is not acceptable on graph-like types such as classifiers and associations.

## Test generated output

Every generator has a test that records its generated source as expected files, as described in [testing with recorded files](../AGENTS.md#testing-with-recorded-files). A change to what a generator emits shows up as a diff in those files; if it does not, the coverage is missing. Generated projections and fragments also need a test that uses them through the REST or GraphQL application, because output that looks right can still fail when it runs.
