## Rely on the JSON validation that runs first

Incoming data is validated in two passes. `ObjectNodeTypeCheckingValidator` and `RequiredPropertiesValidator` in `klass-deserializer-json` run first, and hold every check that can be made on the JSON alone. The validators in this module run second, and hold the checks that need a database query.

Before you add a check here, ask whether it needs a query. If the JSON, the model and the operation mode are enough to decide it, put it in `klass-deserializer-json`, which runs before anything reads the database. For example, a child with a generated key and no key in the JSON is being created, and no query is needed to know that. If you find such a check here, move it there.

By the time code in this module runs, every value that is present has the type the domain model declares. Read a value with `JsonDataTypeValueVisitor.extractDataTypePropertyFromJson()`, and compare the typed values, not `JsonNode`s or the result of `asText()`.

## Be strict about input

Do not add a lenient fallback that accepts a second shape for the same input. For example, `JsonKeyReader` reads a foreign key from the nested reference object, never from the foreign key property sent directly.

## Report bad input as a validation error

Report bad input that gets past the JSON validation as an entry in `errors`, with the context path. Do not let it cause an exception, because that becomes a 500. Reserve assertions for states the validators have already ruled out.

When code here meets a value the first pass should have rejected, throw an `AssertionError`; do not add a second validation error for it. Keep the `Error at <context>` prefix in the message, and name the fully qualified class of the validator that must have run first, so that whoever sees the failure knows which step was skipped.

Report each error and warning once. Run a first-pass validator here only on input that the first pass left unchecked, such as an owned child of a PUT or PATCH, because only the database shows whether that child already exists.

## Keep the copies consistent

The same decisions are made in several classes: `IncomingCreateDataModelValidator`, `IncomingUpdateDataModelValidator`, `PersistentSynchronizer`, and `RequiredPropertiesValidator` in `klass-deserializer-json`. When you change how one of them reads keys or references, find the matching code in the others and change it in the same piece of work. A validator that accepts input the synchronizer rejects is a 500. Copied code is fine, but stay vigilant for opportunities to extract what the copies have in common to a superclass, such as `AbstractIncomingDataModelValidator`.

## Avoid database queries

- Do not read from the database what is already in memory. An in-memory check that guards a read stays only when a test shows that it saves queries; measure before saying that it does.
- When you write code that reads the database, avoid N+1 queries by using deep fetches.
- Assert the number of queries in a test with `ReladomoDatabaseCountExtension.assertDatabaseCount()`, using several rows, because a single row hides an N+1 query.
