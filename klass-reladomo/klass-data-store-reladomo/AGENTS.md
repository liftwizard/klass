# Reladomo data store

`DataStore` separates how data is stored from the abstract model, so that Klass can support other stores. `ReladomoDataStore` is the only one for now.

Rely on Reladomo's own features where they are complete. For example, its handling of system temporal data is, so delegate to it directly. A few features are too poorly implemented to rely on, such as inheritance, so Klass does not use Reladomo's inheritance at all. Instead, each class in a superclass chain has its own table and its own Reladomo object, and much of the data store's logic maps from one to the other. A key property is on every one of those objects, and most other properties are on only one.

Keep that mapping inside the data store and what it delegates to, such as the Reladomo trees. Do not expose it outside them.

## Walk the Klass model, not the Reladomo objects

To reach the object that holds a property, walk the superclass chain in the Klass model, using `isStoredWith()`, `getSuperClassWith()` and `getSuperClass()` in `ReladomoDataStore`. Do not try each Reladomo object in turn until one has the attribute, because that needs null checks and reflection.

## Keep the data store agnostic to REST and GraphQL

`ReladomoDataStore` serves REST and GraphQL alike, so do not put code that reads or rewrites a protocol's input in it. That code belongs in the protocol's own module. For example, `InheritedPropertyNester` in `klass-bundle-graphql` rewrites GraphQL finder and `orderBy` arguments.

Translate a Klass model to a Reladomo model with the trees in `klass-model-reladomo-tree`, in REST and GraphQL alike. For example, `InheritedPropertyNester` finds the path to an inherited property with `ReladomoTreeConverter.getInheritancePath()`. Do not walk the superclass chain by hand in a protocol's module, because that exposes the mapping outside the data store and the trees.
