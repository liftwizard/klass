## Walk the model the same way in every generator

Generated projections and generated fragments expose the same properties. Until they share one walk over the model, a change to the walk in one generator needs the same change in the other.

When a generator needs to walk classes through inheritance and association ends, such as for a deep fetch, use the Reladomo tree instead of writing a new recursion. If it lacks a walk you need, add it there.

- **From a projection:** `ReladomoProjectionConverter` builds a `RootReladomoNode`, and `getDeepFetchStrings()` lists its deep fetches. See `ServiceResourceGenerator`.
- **From a class:** `ReladomoTreeConverter.getOwnedHierarchy()` builds a tree of `ReladomoTreeNode`s. Walk it with a `ReladomoTreeNodeListener`. See `ReladomoTreeNodeDeepFetcherListener`.
- **From a GraphQL query:** `ReladomoTreeGraphqlConverter` builds a tree of `ReladomoTreeNode`s too.

## Test generated output

A generator's test is in its own module, in `klass-tests`, or in an example project, such as `KlassProjectionGeneratorTest` in `coverage-example-klass-projections`. If changing what a generator emits shows no diff in the recorded files, the coverage is missing. Also use generated projections and fragments through the REST or GraphQL application, as `CoverageExampleApplicationTest` does, because output that looks right can still fail when it runs.
