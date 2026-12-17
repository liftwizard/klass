# Model converters

These modules turn `.klass` source into the domain model: the grammar, the compiler, and the tests and example models that exercise them. Rules for the tests are in [compiler tests](klass-compiler-tests/AGENTS.md), and rules for the syntax are in [grammar](klass-grammar/AGENTS.md).

## Write compiler errors in Klass terms

- State the rule the model broke, in the words of the Klass language. Do not name Reladomo, the implementation language, or anything else underneath; a message that needs them to make sense is describing an implementation limit, not a rule. Name the layer only when the rule cannot be stated without it.
- Refer to a property by its name. Do not print its whole declaration in the message; the underlined source already shows it.
- Use the language's own word for a concept. `derived` means a value computed in code, so an aggregation is not "derived".
- Print the allowed values as a list in square brackets, even when there is only one.
- Read each new message as a user who has not seen the compiler's code. If it takes the code to understand it, reword it.

## Underline the cause

- Underline the smallest piece of source that is wrong: the modifier, the keyword or the property name, not the whole declaration or clause. For a relationship, underline the criteria, not the `relationship` keyword.
- Underline a referenced member by its name, without the `this.` prefix, as the other errors do.
- When an error is a mismatch between two places, underline both.
- When an error is about something that is missing, underline the property that lacks it, not a neighbor that is present.

## Report each problem once, and report all of them

- Do not report a second error that only follows from the first. When a more specific error already covers the mistake, suppress the general one.
- Do not add an error that fires only together with other errors and adds nothing to them.
- When several elements collide, report every one of them. Find them with `select`, not `detect`.

## Use the compiler state

The classes under `state` hold what the phases have learned. Record the parent or owner of an element in the compiler walk when it is visited, and read it from there, instead of scanning for it later or walking the parse tree a second time. Compare criteria and other elements through their visitors, not by their source text, which treats `A && B` and `B && A` as different.

## Example models

The models in `klass-compiler-test-models` stand for real applications. When a new compiler rule rejects one of them, change the model the way its author would, for example by adding a modifier, and do not delete the association or the comments around it.
