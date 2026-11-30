# Grammar

`Klass.g4` is the grammar for the Klass language.

## Add syntax

- Declare a new rule the way its neighbors are declared. A new modifier follows the shape of the existing modifier rules.
- Reuse the parser rules that exist, such as `thisMemberReferencePath`, inside a new rule. Do not spell out the same tokens again.
- Choose a keyword that does not already mean something else in the language, and that does not promise one implementation when the feature allows several.
- When a feature has an obvious family, such as the aggregation functions, put the whole family in the syntax together, so that the feature can be judged as a whole.
