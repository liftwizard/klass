# Model converters

## Write compiler errors in Klass terms

- In a compiler error message, format the element itself instead of calling a getter such as `getName()` on it, when its `toString()` already gives the text. For example, a property prints as `Owner.name`.
- Do not end an error message with a remedy that only restates the rule. For example, when an association end is `final` but its foreign key is not, end with "The two properties must match." Do not add "Add 'final' to the foreign key or remove it from the association end."
- Prefer to print a list in a compiler error with the collection's `toString()`, even when it has only one element. For example, write "from unrelated interfaces [FirstInterface, SecondInterface]". Do not join the names with `makeString()` and the word "and", as in "from unrelated interfaces 'FirstInterface' and 'SecondInterface'".
- A group that always has the same number of members is not a list. The two operands of an operator, or the source and target class of an association, stay in prose: "property 'A.x' has type Long and property 'B.y' has type String". Use the square brackets only for a collection whose size varies.
- Print a collection whose size varies as a list every time, also when it holds one element: "includes parameterized properties [A.x]". Do not branch on `size() == 1` to switch between a singular phrase and a list, and word the sentence so that it reads correctly for any size.
- Never print a list inside a list, and never build a list of description strings. Print one flat list of elements, and a second flat list when the sentence needs a second thing: "inherits properties [A.x, B.x, A.y, B.y] from unrelated interfaces. Expected 'C' to declare [x, y]."

## Underline the cause

An error shows three kinds of elements. **Offending** elements are what is wrong, traditionally underlined with red carets. **Related** elements explain what is wrong, traditionally underlined in gray. **Bare** elements are not underlined, but must be present for the error to make sense.

### Offending elements

Underline the smallest element that is wrong, such as the modifier, the type or the property name, not the whole declaration. Often two elements clash, and then both are offending. For example, when `sum` adds up `this.scores.label` and `label` is a `String`, both `sum` and `String` are offending. `label` is a reference to a property, so both the reference and the declaration of `label` are related. When something is missing, the name of the property that lacks it is offending.

### Related elements

Related elements lead the reader from one offending element to the other, or to the declaration that explains it. Underline each step as a pair of names, the reference and the declaration it refers to, and show every step, however many there are. For example, when `SubClass` inherits the same property from two interfaces, both properties are offending. One related pair is `SuperClass` in `extends SuperClass` and `SuperClass` in its declaration, `class SuperClass`. The next is `FirstInterface` in `implements FirstInterface` and `FirstInterface` in its declaration, `interface FirstInterface`.

An association works the same way. When a projection on `Parent` has an error at its member `children`, underline `children` where the association declares it, and underline `Parent` both after `on` and at the opposite end. If those two classes differ, underline each step of the inheritance between them.

### Bare elements

Show an element bare when the reader needs to see it but it is neither wrong nor a step to follow. The most common case is an association. Show both ends together, because an end's owner is only written on the opposite end. For example, an error about `Vote.question` shows `question: Question[1..1];` and `votes: Vote[0..*];`, because only the second line says `Vote`. The second line is bare, unless `Vote` is part of a related pair.

Do not show a declaration when nothing written there helps explain the error. For example, when a property cannot be found, do not show the class that lacks it.

### Generated source

An error can underline elements inside macro-generated code, just like hand-written code. Do not underline the modifier that generated the code, because the compiler adds that automatically. For example, for a duplicate property in a class that `versioned` generates, underline the property and not `versioned`.

Generated source has two separate things: its macro elements and its splice location. The macro elements are what caused the source to be generated, such as the multiplicity that implies a modifier, and errors mark them in green. The splice location is the one element after which the generated source is shown. Keep them apart: a cause may be several elements, and may sit on another line than the place the source is spliced in.

### Keep similar errors consistent

When you add or change a compiler error, check it against similar errors, including ones the change doesn't touch. For example, an error on an association end ought to be consistent in wording and formatting with a similar error on an association end signature or other property type.

## Report each problem once, and report all of them

- Do not report a second error that only follows from the first. When a more specific error already covers the mistake, suppress the general one.
- Prefer one general error over a more specific message for a special case. Before adding a case, check what the general error already prints.
- When checks differ only in the kind of element they look at, use one error code and name the kind in the message, such as "association end", "association end signature" or "parameterized property". Do not add a code per kind.
- When several findings share a cause and sit close together, report them as one error that lists them all, not one error each. For example, several inferred modifiers on one property, or several elements that collide.
- Lookups return a sentinel such as `NOT_FOUND` or `AMBIGUOUS` instead of null. A sentinel also means a more basic error is already reported, so skip the more specific checks that depend on it. For example, if a property's classifier isn't found, report only the missing classifier, not the missing property.

## Use the compiler state

The classes under `state` hold what the phases have learned. Record the parent or owner of an element in the compiler walk when it is visited, and read it from there, instead of scanning for it later or walking the parse tree a second time.

Only `CompilerWalkState`'s `ListenerView` changes the walk's state; compiler phases only read it. An element that a phase builds while it walks does not exist yet when `ListenerView` enters its rule, so the phase keeps it in its own private field or stack.

A compiler phase does not call another phase's methods; what two phases share gets a phase of its own. The exception is an inference phase, which runs other phases over the source code it generates, as `RelationshipInferencePhase` runs `RelationshipPhase`.

When an element refers to something that a later phase creates, read it in a new phase that runs after that one, and resolve the reference there. Aggregations are read in `AggregationPhase`, after the association and relationship phases, because they refer to association ends.

A phase reads the parser `*Context`, builds the `Antlr*` state object from it, and passes that object to its owner. Methods on state classes such as `enter*`, `set*` and `add*` take `Antlr*` types, not a `*Context` to interpret.

- Give an AST node its own `AntlrElement` subclass, such as `AntlrDigestAlgorithm` for the algorithm in `objectStorage(this.digest, "sha256")`, even when the node is small. The element knows its own name and reports its own errors.
- The exception is a single keyword, identifier or symbol with no behaviour of its own: make it an `AntlrToken` with its owner. The class name says nothing about which token it is, so every field, parameter, getter and local of that type says it: `orderByKeyword` and `getOrderByKeyword()`, never `keyword` and `getKeyword()`. Give it its own class only when it has a member of its own, such as `AntlrEnumerationPrettyName.getValue()`, or a caller that needs its type.
- Create each element in the `enter*` method for its own node, and set it on its owner there, even when the node is small. Do not construct it in its parent's `enter*` method to pass it to the parent's constructor. `ListenerView` records the parent in `CompilerWalkState`, and the child's method reads it from there. The walk only finds elements that an earlier phase created, so create the children in a later phase. For example, `enterObjectStorageModifier` creates only the `AntlrObjectStorage`, and a later phase creates the `AntlrDigestAlgorithm` in `enterDigestAlgorithm`.
- A state object's constructor takes what its own grammar node gives it: the context, the ordinal and the owner. Whatever the rule is made of arrives later through `enter*` from the child rules. Do not pass a constructor something resolved from a child rule: a member written as `(classifierReference '.')? dataTypePropertyReference` receives a classifier reference and a data type property reference, not a classifier, a name context or a property.
- When an element refers to a declaration by name, the grammar names it with a `*Reference` rule, not a bare `identifier`. The reference then has its own `enter*` method and uses the existing `Antlr*Reference` class for that kind of declaration. Do not add a reference class for one kind of holder, such as a projection member.
- When one reference rule appears under several parent rules, the parents share an `Antlr*Owner` interface and the phase keeps the current owner in a private field, as `PropertyPhase` does for classifier references.
- A phase does not choose a referent with `instanceof`. Ask the state object, which answers with its `NOT_FOUND` sentinel when it cannot have one.
- A method on a state class does not branch on `isError()`, `isAmbiguous()` or `isNotFound()` to serve the `AMBIGUOUS` and `NOT_FOUND` sentinels. Build the sentinel so that the normal path works for it, for example by giving its placeholder context the placeholder child the getter reads. Where that is not possible, the sentinel, an anonymous subclass, overrides the method. Either way the normal path has no branch.
- Do not find a child of a parser context generically, as in `getRuleContext(IdentifierContext.class, 0)`. Declare the getter abstract and let each element answer from its typed context, such as `this.getElementContext().identifier()`, so that a grammar change fails at compile time.
- Copy a collection only where the copy is needed. When a size or emptiness check guards an early return, check the collection that already exists and make the copy after the return. Do not go further than that: do not hold a lazy view, such as `keysView()`, an unevaluated `select` or a partition of one, in a local that is read more than once, and do not drop a `toImmutable()` to save a copy. Whether that is faster is hard to reason about.
- Error reporting only looks up existing elements. Never build an element inside `reportErrors()` or in a getter, which makes a new instance on every call.
- Name an element after its node in the grammar, such as `AntlrProjectionBlock` for `projectionBlock`.
- Collect every declaration of a kind in a list on the state object as the phase adds it, like `minLengthValidations`. Do not reject or drop a second declaration in the `add*` method; report duplicates later from `reportErrors()`, and build from the first.
- When an element holds a reference, do not also store what the reference refers to. Read it through the reference. For example, `AntlrServiceProjectionDispatch` has an `AntlrProjectionReference`, so it does not need its own `AntlrProjection` field.
- An element that refers to exactly one declaration implements `AntlrReference` and returns it from `getReferencedDeclaration()`.
- An element written as a name followed by something else, such as a projection member's `title: "Title"`, is not itself the reference. It holds a reference element for the name, and an existing type such as `AntlrReference<AntlrProperty>` is enough when the reference needs no behavior of its own.
- An element that holds two references gives their getters different names that say which is which.
- Ask a reference a question about its referent, instead of asking the element that holds it. `isForwardReference()` and helpers that compare where two referents are declared live on `AntlrReference`, not on `IAntlrElement`. A check about two declarations that an element refers to compares its two references, as an association compares the class references of its two ends.
- A reference that may be absent is an `Optional` field, read with `map`, `filter` and `ifPresent`, not a nullable field.
- Read an `Optional` with `map`, `filter` or `ifPresent` when whether it is present is the question. When an earlier check has already established that it is present, for example a `report*` method that only runs after its `is*` method returned true, call `orElseThrow()`, so that a caller that skipped the check fails loudly instead of reporting nothing.
- When a holder has a `get*Reference()`, callers read the referent through it, and the holder's forwarding getter such as `getKlass()` is inlined away.
- Do not add a getter that only forwards to another state object's getter, such as `getDataTypeProperty()` for `getDataTypePropertyReference().getReferencedDeclaration()`. Callers go through the accessor that already exists.
- Check a collection's size before copying it, and copy only on the path that needs the copy.
- When a rule cannot be written well because the state model does not track something yet, keep the simpler report and leave a `TODO` that names the missing support and says exactly how to improve the error once it exists.
- A walk over nested elements is a `visit()` override that calls each child's `visit()` in source order. Do not collect the children into a list for the caller to loop over.
- When `report*` methods on sibling classes differ only by a word or by which element they read, pull one up to the shared parent with an abstract getter for the difference.
- Behavior that needs a state object belongs on that class, not in a static utility that takes it as a parameter. When subclasses differ, the parent calls protected abstract helpers. Keep this in proportion: move the method, and do not wrap the object in a new class to have somewhere to put it.
- A state class does not search the parse tree with `Trees` to find another state object. The phase that built the object hands it over.
- Pass what an object needs to its constructor or factory and keep the field final. Do not add a setter to fill it in afterwards.
- When a method replaces another, delete the replaced one in the same commit. An overload that is only kept for convenience is removed in its own pull request.
- Remove a `TODO` only when what it asks for is done, not when the code has moved a step towards it.
- Split a long `reportErrors()` into `report*` methods, one per rule, called in order, as `AntlrAggregation` does. Put them on the element the rule is about.
