## Audit Model

All four features are activated using classifier modifiers.

```klass
class Question
	systemTemporal
	versioned
	audited
{
	// ...
}
```

Most classifier modifiers are compiler macros that are shorthand for a longer syntax that you could write out if desired.

### systemTemporal

The modifier `systemTemporal` is shorthand for adding three properties.

```klass
class Question
{
	// ...
	system: TemporalRange system;
	systemFrom: TemporalInstant system from;
	systemTo: TemporalInstant system to;
}
```

`systemFrom` and `systemTo` become part of the data layer. `system` is a synthetic property used in queries and criteria.

Relationships between two `systemTemporal` classes also implicitly include an equality clause between their `system` properties.

```klass
association QuestionHasAnswer
{
	question: Question[1..1] final;
	answers: Answer[0..*];

	relationship (this.id == Answer.questionId)
		&& this.system == Answer.system // The additional clause
}
```

### versioned

The modifier `versioned` is shorthand for adding a new version class and an association to it.

```klass
class QuestionVersion
	systemTemporal
{
	// version modifier indicates the property holding the version number
	number: Integer version;
}

association QuestionHasVersion
{
	question: Question[1..1];
	version: QuestionVersion[1..1] owned version;
}
```

The version class has no key property. A version is identified by the question that it belongs to, so its table gets the key columns of the question's table.

Anything that you write out is not added again. If the model already has a class named `QuestionVersion`, only the association is added. If `Question` already has an association end with the `version` modifier, nothing is added.

### audited

Auditing means keeping track of who made which modifications. To use auditing, there must be a `user` class. There may only be a single `user` class in the model.

```klass
// keyword `user` instead of `class`
user User
	systemTemporal
{
	// user class must have a single String key userId
	userId: String key userId;

	// All other properties must be optional
	firstName: String?;
	lastName: String?;
	email: String?;
}
```

The modifier `audited` is shorthand for adding one property and two associations. If the class is `versioned`, the version class gets the same property and associations.

```klass
class Question
	systemTemporal
{
	// ...
	createdOn: Instant createdOn;
}

association QuestionHasCreatedBy
{
	questionCreatedBy: Question[0..*];
	createdBy: User[1..1] createdBy final;
}

association QuestionHasLastUpdatedBy
{
	questionLastUpdatedBy: Question[0..*];
	lastUpdatedBy: User[1..1] lastUpdatedBy;
}
```

The user ids are not properties of the class. They are stored in the columns `CREATED_BY_ID` and `LAST_UPDATED_BY_ID`, and the model refers to them as `this.createdBy.userId` and `this.lastUpdatedBy.userId`.

If the class already has an association end with the `createdBy` or `lastUpdatedBy` modifier, such as `author: User[1..1] createdBy`, then that association is not added again.
