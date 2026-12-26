# Reladomo data store

`ReladomoDataStore` reads and writes persistent instances for the rest of the framework. For a class with a superclass, a property may be held by the Reladomo object of any class in the superclass chain.

## Walk the Klass model, not the Reladomo objects

- To reach the object that holds a property, compare the property's owning classifier with the Klass class of the instance, and step to the superclass when they differ. Do not try each Reladomo object in turn until one has the attribute; that needs null checks and reflection, and walking the model needs neither.
- Pass the Klass class of the persistent instance along with the instance. The declaring type of a property is not always the type of the instance, and the method cannot tell which level of the chain it was given otherwise.
- Find the matching property on a superclass through the model, as described in [ask the domain model](../../AGENTS.md#ask-the-domain-model), not with `getName()` and a lookup by name. The same holds for a reference property: use its declaring class.
- Look at the class that was asked about before its superclasses.
- Handle key properties in their own branch. A key has a matching property at each level of the chain, and any other property lives at one level.

## Keep the data store agnostic to REST and GraphQL

`ReladomoDataStore` serves REST, GraphQL and everything else alike, so it knows nothing about the shape of a request.

- Do not put code that reads or rewrites a protocol's input, such as a GraphQL finder or `orderBy` argument, in the data store. It belongs in that protocol's layer, such as the fetchers in `klass-bundle-graphql`.
- Translation from a Klass model to a Reladomo model goes through `klass-model-reladomo-tree`, in REST and GraphQL alike. To learn how an inherited property is reached, build the path with `getInheritancePath` from the tree converters and read the names of its `SuperClassReladomoTreeNode`s. Do not add a question to the data store for it, and do not build the superclass relationship name or walk the superclass chain by hand in the protocol layer.
- When that layer needs a fact that neither the model nor the tree has, expose the fact as a question in Klass or persistence terms, and let the caller shape its own input with it.
- A question the model can answer, such as which superclass has a property, goes on the model interface, as described in [ask the domain model](../../AGENTS.md#ask-the-domain-model).

## Name the recursive method plainly

When a method has a form that recurses through the superclass chain and a form that handles one level, the recursive one keeps the general name, and the single-level one gets the qualified name, such as `instantiateWithoutSuperClasses`.
