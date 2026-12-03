# Persistent writer

This module validates incoming JSON and writes it through the data store.

## Rely on the JSON validation that runs first

Incoming data is validated in two passes.

- `klass-serializers/klass-deserializer-json` runs first: `ObjectNodeTypeCheckingValidator`, then `RequiredPropertiesValidator`. It holds every check that can be made on the JSON alone, without touching the database. The resources return a 400 when it reports errors.
- The validators in this module run second, and hold the checks that need a database query.

The generated PUT and PATCH resources also return a 400 when the first pass reports warnings, so input that only draws a warning does not reach this module through them. The generated POST resources ignore warnings.

By the time code in this module runs, every value that is present has the type the domain model declares. Rely on it:

- Read a value with `JsonDataTypeValueVisitor.extractDataTypePropertyFromJson`, and cast a nested reference to `ObjectNode`, without checking the type again.
- Compare typed values. Do not compare `JsonNode`s or use `asText`.
- Do not order code here to avoid mistyped values, and do not add an error for one.

Put a new check in the pass it belongs to. A check that needs no query goes in `klass-deserializer-json`.

## Be strict about input

Do not add a lenient fallback that accepts a second shape for the same input. A key that is a foreign key comes from the nested reference object, never from the foreign key property sent directly.

## Report bad input as a validation error

Input that gets past the JSON validation must produce an entry in `errors`, with the context path, not an `AssertionError`, `NullPointerException`, or `ClassCastException`. Those become a 500. Reserve assertions for states the validators have already ruled out, which includes everything the JSON validation rejects.

## Keep the copies consistent

The same decisions are made in several classes: `IncomingCreateDataModelValidator`, `IncomingUpdateDataModelValidator`, `PersistentSynchronizer`, and `RequiredPropertiesValidator` in `klass-deserializer-json`. When you change how one of them reads keys or references, find the matching code in the others and change it in the same piece of work. A validator that accepts input the synchronizer rejects is a 500.

## Keep moved code in place

When several callers need code that sits inside one method, prefer adding a parameter to that method over extracting its body to a new location. The pull request diff should show what changed, not what moved.
