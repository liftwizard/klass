## Classes

Let's add the classes `Question` and `Answer` to the model in stackoverflow.klass.

### Question

```klass
class Question
{
	id: Long id;
	title: String minLength(15) maxLength(150);
	body: String maxLength(30000);
}
```

**`id`** has the primitive type `Long`. The `id` modifier on the `id` property means that it's an auto-incrementing number, not a natural key. An `id` property is always a `key` property, so the `key` modifier is inferred and is not written. The `key` modifier is similar to a database's primary key.

**`title`** has the primitive type `String` with max length 150.

**`body`** has the primitive type `String` with max length 30000.

So far, this exactly matches the real Stack Overflow.

### Answer

```klass
class Answer
{
	id: Long id;
	body: String maxLength(30000);
	questionId: Long private;
}
```

`Answer` also has **`id`** and **`body`** but no `title`.

`Answer` has **`questionId`** with the `private` modifier. It's private to the data-layer; it will be used as a foreign key. Private properties cannot appear in projections, so `questionId` won't be part of response bodies. A private property that is not a foreign key can still be set in a request body.
