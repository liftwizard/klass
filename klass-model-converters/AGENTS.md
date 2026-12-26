# Model converters

These modules turn `.klass` source into the domain model: the grammar, the compiler, and the tests and example models that exercise them. Rules for the tests are in [compiler tests](klass-compiler-tests/AGENTS.md), and rules for the syntax are in [grammar](klass-grammar/AGENTS.md).

## Write compiler errors in Klass terms

- State the rule the model broke, in the words of the Klass language. Do not name Reladomo, the implementation language, or anything else underneath; a message that needs them to make sense is describing an implementation limit, not a rule. Name the layer only when the rule cannot be stated without it.
- Refer to a property by its name. Do not print its whole declaration in the message; the underlined source already shows it.
- Do not end a message with a remedy that only restates the rule as an instruction, such as "Remove the 'private' modifier." after a sentence saying the property cannot be private. Add a remedy only when it tells the reader something the rule does not, such as a non-obvious alternative.
- When the fix is a specific piece of text, quote it exactly, computed from the model, such as "must be optional, as in 'Long?'" or "Remove '.points', as in 'count(this.scores)'". That is a remedy the rule does not carry, so it is allowed.
- Lead with what the rule is about. A rule about where a property is declared names the property and the place, such as "Aggregate property 'Countable.numberOfVotes' may not be declared on an interface." Do not lead with a detail the rule does not depend on, such as the aggregation function, or the reader takes that detail for the cause.
- Errors of one kind share one wording. Every member that is not found reports `Cannot find member 'Class.member'.` through `AntlrClassifier.reportMemberNotFound()`, each under the code for where the reference appears. Sibling rules, such as the same restriction for an interface, an abstract class and a transient class, use the same sentence shape.
- Use the language's own word for a concept. `derived` means a value computed in code, so an aggregation is not "derived".
- Print the allowed values as a list in square brackets, even when there is only one.
- Read each new message as a user who has not seen the compiler's code. If it takes the code to understand it, reword it.

## Underline the cause

- Underline the smallest piece of source that is wrong: the modifier, the keyword or the property name, not the whole declaration or clause. For a relationship, underline the criteria, not the `relationship` keyword.
- Underline a referenced member by its name, without the `this.` prefix, as the other errors do.
- When an error is a mismatch between two places, underline both.
- When two things in one declaration conflict and removing either fixes the error, such as a modifier and an aggregation, underline both. When an error is explained by a declaration elsewhere, such as the type of the property read, the multiplicity of an end or the `abstract` keyword of a class, underline that too.
- Paired errors, such as must be optional and must be required, underline the same piece of source and use parallel sentences.
- When a message or underline rule is applied to one error, apply it to every sibling error in the same change.
- When an error is about something that is missing, underline the property that lacks it, not a neighbor that is present.
- An error on an element that a macro generates draws the generated source and underlines the same thing it would in hand-written source, such as the foreign key in the relationship `this.createdById == User.userId` of the association that `audited` generates. Do not underline the modifier that invoked the macro in its place, or name it in the message.
- An error that spans several sources, such as two files, or a file and the source a macro generates, is one report that draws every source. Pass each offending context with its element to `CompilerAnnotationHolder.add()`, and do not add one annotation per source.
- Separate what is wrong from what explains it. Pass the offending elements and the related elements to `CompilerAnnotationHolder.add()` as two lists. An offending element is underlined with `^` in the severity colour, and the error is located at the first one. A related element, such as the key a foreign key points at, is underlined with `-` in gray, not blue, which is hard to see and is the colour of literals. The gray is the `annotationRelated` entry of the color scheme. Every colour the renderer draws around the source is an `annotation*` entry of the color scheme, defined in all five scheme files; `CompilerAnnotationRenderer` has no `Ansi.Color` literal. When review feedback asks for a mechanism such as the color scheme, apply it to every sibling case and put the mechanism in its own pull request beneath the change that needs it. When every drawn element is equally at fault, as in a duplicate, all of them are offending.
- When an error underlines a reference to a property, such as `this.digest`, pass the referenced property as a related element, so its declared name is underlined with `-`.
- A property that the message names only to say where the error is, such as the property that owns the offending modifier, is not underlined at all.
- A declaration that only shows what the error is about is related, and the token that causes the error is offending. For a foreign key that matches different keys, the foreign key's declaration and each key's name are related, and the `key` modifier of each key is offending, because it is what makes one foreign key point at two keys.
- An error about a reference to a property, such as a projection member, also draws the declaration of that property with its class. The name of the property is related, and so is the part that explains the error, such as its type or its `private` modifier. A reference that did not resolve has no declaration to draw, so leave out `NOT_FOUND` elements.
- Only the clashing members are offending in an error about members that share a name, such as `ERR_MEM_KND` or `ERR_OVR_AMB`. The superclass and interfaces after `extends` and `implements` are drawn for context, so they are related. When the class declares none of the members, the error is still located at the first parent in its header, through the `add()` overload that takes the located element, and not at a member of another class.
- An error that names an association end as 'Owner.end' but doesn't draw a relationship also draws the opposite end's type as related, because that's the only place the owner's name appears.
- An error that draws a relationship draws both association ends. When the error underlines a use of `this` in that relationship, or criteria that contain one, also underline the type of the end that matches `this`, which is the first end, in gray, because the relationship says `this` instead of the type's name. Otherwise leave it without an underline, because the reader cannot tell why it is there. Draw the other end without an underline, including its multiplicity, because the relationship already names its type. `CompilerAnnotationHolder` adds the ends to every error that draws a relationship, so a caller never passes them. It skips a relationship that a macro splices into the association, because the whole association is already underlined as the cause. An end whose multiplicity is itself wrong, as in `ERR_FLT_MUL`, keeps that multiplicity offending.
- The recorded `.log` files are read as plain text, so a role must show in the character and not only in the colour.

## Report each problem once, and report all of them

- Do not report a second error that only follows from the first. When a more specific error already covers the mistake, suppress the general one.
- A rule about a modifier that may appear only once, such as `objectStorage`, runs only for a property that has exactly one. Do not take the first of several: the duplicate is already `ERR_DUP_MOD`, and picking one makes the other errors look arbitrary.
- Do not add an error that fires only together with other errors and adds nothing to them.
- Prefer one general error over a more specific message for a special case. Before adding a case, check what the general error already prints, including the inferred modifiers that its snippet draws.
- When checks differ only in the kind of element they look at, use one error code and name the kind in the message, such as "association end", "association end signature" or "parameterized property". Do not add a code per kind.
- Members of one name that may not share it are one error for each class and name, `ERR_MEM_KND`. It is reported at the class where the mix first appears, and it lists every declaration of the name, declared and inherited. `ERR_DUP_PRP` does not fire for a name that already gets it.
- When one declaration has several findings with the same cause, report one annotation that lists them, such as `Modifiers [userId, final, private] on createdBy property 'X.y' are inferred and can be removed.`, not one annotation per finding.
- A mismatch between an association end and its foreign keys is one error for each end, located at the end. It lists every mismatched foreign key and underlines each one in its class and in the relationship. Do not report the same mismatch again at the foreign key. Word it as an inconsistency, such as `is final [1..1] but foreign key 'X' is not final. The two properties must match.`, and do not say which side ought to change. A warning about a combination that is allowed, such as a required foreign key under an optional end, may still say what the foreign key ought to be.
- Put a check that applies to every kind of property in the shared superclass, not in each subclass.
- Put a check about inherited members on `AntlrClassifier`, because interfaces inherit too, unless it reads state that only a class has, such as the superclass.
- Do not add a compiler check for a mistake that the parser already rejects.
- When several elements collide, report every one of them. Find them with `select`, not `detect`.
- An error that lists conflicting members lists every one that conflicts, not the first pair. Give its test a case with three.
- A lookup returns its `NOT_FOUND` sentinel when the caller should report an error, and its `AMBIGUOUS` sentinel when an error has already been reported and the caller should stay silent, as for a classifier that inherits from a cycle.
- Call a `getOffending*` method only from a method that reports an error. A lookup that runs during ordinary compilation, such as `getDeclaredParents`, must not be built on one, and must not build pairs or other intermediate objects only to discard half of them.
- A check for duplicates groups only the references that resolved. Reject the `NOT_FOUND` ones, and the ones without a name, before the `groupBy`, so a name that cannot be found and is written twice gets only its not-found errors and no duplicate error.

## Use the compiler state

The classes under `state` hold what the phases have learned. Record the parent or owner of an element in the compiler walk when it is visited, and read it from there, instead of scanning for it later or walking the parse tree a second time. Compare criteria and other elements through their visitors, not by their source text, which treats `A && B` and `B && A` as different.

Only `CompilerWalkState`'s `ListenerView` changes the walk's state; compiler phases only read it. An element that a phase builds while it walks does not exist yet when `ListenerView` enters its rule, so the phase keeps it in its own private field or stack.

A compiler phase never calls another phase's code; what two phases share gets a phase of its own.

Use `MutableOrderedMap` for maps keyed by parse tree contexts, not `IdentityHashMap`: contexts don't define `equals()`.

When an element refers to something that a later phase creates, read it in a new phase that runs after that one, and resolve the reference there. Do not keep the name and look it up on demand, in the compiler state or in the built model. Aggregations are read in `AggregationPhase`, after the association and relationship phases, because they refer to association ends.

A phase reads the parser `*Context`, builds the `Antlr*` state object from it, and passes that object to its owner. Methods on state classes such as `enter*`, `set*` and `add*` take `Antlr*` types, not a `*Context` to interpret. A state class keeps a context only as its own element context, to underline it in errors.

- Give an AST node its own `AntlrElement` subclass, such as `AntlrDigestAlgorithm` for the algorithm in `objectStorage(this.digest, "sha256")`, even when the node is small. The owner holds the element, never the raw context, and the element knows its own name and reports its own errors, so the owner needs no helpers that interpret the node.
- Create every element in the compiler phase that visits its syntax, and set it on a field of its owner, including small ones such as a type reference or the property in `this.createdById`. Error reporting only looks up existing elements; a getter that constructs one builds a new instance on every call.
- Collect every declaration of a kind in a list on the state object as the phase adds it, like `minLengthValidations`. Do not reject or drop a second declaration in the `add*` method; report duplicates later from `reportErrors()`, and build from the first.
- Do not add a getter that only forwards to another state object's getter, such as `getDigest()` for `getDigestPath().getDataTypeProperty()`. Callers go through the accessor that already exists.
- Check a collection's size before copying it, and copy only on the path that needs the copy.
- When a rule cannot be written well because the state model does not track something yet, keep the simpler report and leave a `TODO` that names the missing support and says exactly how to improve the error once it exists.
- Split a long `reportErrors()` into `report*` methods, one per rule, called in order, as `AntlrAggregation` does. Put them on the element the rule is about.

## Foreign keys shared by association ends

One foreign key may be matched by several association ends, as long as one value can satisfy all of them.

- Required ends of one foreign key typed as sibling subclasses are an error, `ERR_FOR_REQ`. The subclasses inherit one key from their superclass, so one value identifies one object, and no object is both. Whether the key is generated does not matter.
- The error lists only the ends that conflict with another end, not an end typed as the superclass, and it draws the inherited key and the `extends` clauses as related elements. The key that each relationship compares, such as `id`, is offending, because it is part of what conflicts.
- Ends conflict only when one source object can have both. Ends declared on sibling source classes are legal.
- Classes that inherit a key only from an interface have separate keys, so one value can match an object of each. That is not `ERR_FOR_REQ`.
- A compound foreign key is legal when the ends share only some of its properties.
- An end typed as the superclass next to an end typed as one of its subclasses is legal, since every object of the subclass satisfies both.
- Optional ends typed as sibling subclasses are legal, and so is one required end next to optional siblings. An optional end that the value does not match stays empty.
- Code that reads the model, such as the sample data generator, relies on this rule and does not handle a foreign key that no object can satisfy.
- Compare the types through `AntlrClassifier.getHierarchy()`, which stops at an inheritance cycle; do not walk the superclasses or subclasses in the check.

## Keys and audit properties

A key never changes, so `key` implies `final`, and `id` implies both. A `lastUpdatedBy` property changes on every update, so it may not be `final`. `ERR_LUB_NFI` has no case for `key` or `id`: the snippet already shows the `final` that they imply. `createdBy` and `createdOn` are `final`, so both are legal on a key and get no warning there.

An association end is `final` exactly when all of its foreign keys are. When every foreign key is part of the key, `KeyAssociationEndModifierInferencePhase` infers `final` on the end, whether or not its relationship has a filter. A written `final` there gets the `ERR_MOD_INF` warning, so leave it out of models. An end whose foreign keys are only partly in the key is a compiler error, `ERR_FOR_PRT`, which underlines the foreign key references as offending and the foreign key declarations and `key` modifiers as related. Write `final` only on an end that holds foreign keys, never on the opposite end. Infer it on a `lastUpdatedBy` end too, so `ERR_LUB_NFI` reports the inferred `final` together with `lastUpdatedBy`. Do not make an inference skip a case because the result is an error.

The macro element of a modifier inferred on an association end is an element of that end, such as its multiplicity. The error snippet splices the modifier in after its macro element, and crashes when that is on another line.

## String literals in a relationship

A string literal in a relationship can only hold characters up to U+00FF, because that is what the relationship parser underneath accepts. `ERR_REL_STR` checks the unescaped value, not the text as written, so a typed `é` and the escape `\u00E9` are treated alike, and `\u0100` is reported. The limit is the constant `AntlrRelationship.LAST_STRING_LITERAL_CHARACTER`.

## Example models

The models in `klass-compiler-test-models` stand for real applications. When a new compiler rule rejects one of them, change the model the way its author would, for example by adding a modifier, and do not delete the association or the comments around it.
