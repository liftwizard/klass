## Associations

Let's add the one-to-many association between questions and answers.

```klass
association QuestionHasAnswer
{
	question: Question[1..1] final;
	answers: Answer[0..*];

	relationship this.id == Answer.questionId
}
```

Associations have two ends, and a direction.

The source end is named **`question`** and has type `Question`. The lower-bound of the multiplicity is `1` and the upper bound is also `1`.

The target end is named **`answers`** and has type `Answer`. The lower-bound of the multiplicity is `0` and the upper bound is `*` which means "many".

`Question[1..1]` means that every answer _requires_ a question. An optional, or nullable property has the multiplicity `[0..1]`. The syntax `[1]` is shorthand for `[1..1]`.

`Answer[0..*]` means that every question has many answers, and that the set of answers is allowed to be empty. A non-empty set has the multiplicity `[1..*]`. The syntax `[*]` is shorthand for `[0..*]`.

Colloquially, we call this a one-to-many relationship. Keep in mind that this shorthand is vague. It only refers to the _upper-bounds_ of the association ends.

Klass doesn't enforce singular and plural names. Take care to use singular names for to-one ends and plural names for to-many ends.

The `question` end has the modifier `final` which means that an answer cannot be repointed to a different question. In the data layer, this means the foreign key `questionId` is immutable. It doesn't mean that the question's text is immutable.

## Many-to-many associations

An association with two to-many ends and no `relationship` is a many-to-many association. Questions have many tags, and each tag is on many questions.

```klass
association QuestionTag
{
	questions: Question[0..*]
		orderBy: this.id;
	tags: Tag[0..*] owned
		orderBy: this.name;
}
```

Both ends of an association can have the same type. Each person has many managers and many reports.

```klass
association ManagersHaveReports
{
	managers: Person[0..*];
	reports: Person[0..*] owned;
}
```

Klass stores the links in a mapping table and infers its columns and foreign keys, so a many-to-many association must not declare a `relationship`. The mapping table is not a class. It doesn't appear in GraphQL, JSON, DTOs, projections or services, which only see two to-many association ends. It appears only in the generated Reladomo classes and the database schema.

### The owned end

Exactly one end is `owned`. The owned end writes the links. In the example, `Question.tags` is owned, so a question's JSON adds and removes its links to tags.

The other end is read-only. Sending it in a write is a warning: `Tag.questions` in a tag's JSON is logged on POST and is a 400 on PUT and PATCH.

On a many-to-many association, `owned` means that the end owns the _links_, not the objects at the other end. Tags are not nested in questions, created by writing a question, or deleted with a question.

### Multiplicity

The owned end can be `[0..*]` or `[1..*]`. `[1..*]` means that every write must leave at least one link.

The unowned end must be `[0..*]`, because writes never go through it, so a lower bound there can't be enforced.

Deleting a target can still leave an owner with no links under a `[1..*]` owned end. Klass doesn't prevent that yet, and the owner's next write must send a non-empty array.

### Modifiers

The only modifier allowed on a many-to-many association end is `owned`. `createdBy`, `lastUpdatedBy`, `version`, `final` and `private` are errors. `private` may be supported later.

### Write bodies

The owned end lists existing targets by key only.

```json
{
    "title": "How do I write a many-to-many association?",
    "tags": [{ "name": "java" }, { "name": "klass" }]
}
```

When the target's key includes a foreign key, that part of the key is a nested reference, as elsewhere in Klass JSON: `"targets": [{ "name": "target 1", "parent": { "key": "parent 1" } }]`.

The array decides which links exist. Targets in the array that aren't linked yet are linked, and linked targets missing from the array are unlinked. An empty array `[]` removes every link, unless the end is `[1..*]`, where an empty array is an error. Writes never create, change or delete the targets themselves.

POST and PUT must send the array. A missing array, or `null`, is an error. PATCH without the array, or with `null`, leaves the links unchanged.

The array's order is not stored. Reads return the targets in the order of the end's `orderBy`.

Send only the key of each target. Extra target properties are warnings, which are a 400 on PUT and PATCH, so a GET response whose projection includes more than the target's key is not a valid PUT body.

### Versions and audit

A link change is a change to the object whose owned end was written. It bumps that object's version, like a change to owned children. It never changes the version or `lastUpdatedBy` of the objects at the other end.

### Delete

Deleting an object on either side removes its links, whether it is on the owned end or not.

### Temporality

Both classes must be non-temporal, or both must be systemTemporal. The mapping table gets the same temporality, so links of systemTemporal classes are terminated rather than deleted, and as-of reads see the links that existed at that time. validTemporal and bitemporal classes are not supported yet.

### Naming

The mapping table is named after the association, in UPPER_UNDERSCORE: `QuestionTag` becomes `QUESTION_TAG`.

Each end contributes one column per key property of its type, named with the singular of the end name plus the key property's name. `questions` with key `id` gives `questionId`, and `tags` with key `name` gives `tagName`. `ManagersHaveReports` gets `managerId` and `reportId`.

The singular comes from the end's type name when the end name is its plural, so `questions` on `Question` gives `question`. Otherwise Klass uses simple English suffix rules: `managers` gives `manager` and `stories` gives `story`.

If Klass can't find a singular, for example for an end named `ingredientCollection`, it reports `ERR_MTM_SNG`. If both ends produce the same column names, for example `persons` and `people`, which both give `personId`, it reports `ERR_MTM_COL`. Fix either error by renaming an association end.

### Errors

| Code          | Meaning                                                                                |
| ------------- | -------------------------------------------------------------------------------------- |
| `ERR_MTM_REL` | A many-to-many association declares a `relationship`.                                  |
| `ERR_MTM_OWN` | Neither end or both ends are `owned`.                                                  |
| `ERR_MTM_MUL` | The unowned end has multiplicity `[1..*]`.                                             |
| `ERR_MTM_MOD` | An end has a modifier other than `owned`.                                              |
| `ERR_MTM_TMP` | The two classes have different temporality, or a class is validTemporal or bitemporal. |
| `ERR_MTM_TRN` | A class is transient, but links are stored in a mapping table.                         |
| `ERR_MTM_SNG` | Klass can't find the singular of an end name to name the mapping table's columns.      |
| `ERR_MTM_COL` | The mapping table would have duplicate column names.                                   |
