# JSON deserializer

This module validates incoming JSON against the domain model without touching the database. `ObjectNodeTypeCheckingValidator` walks the JSON and checks types. `RequiredPropertiesValidator` walks the domain model and checks which properties must, may and must not be present. The checks that need a query are in [persistent writer](../../klass-reladomo/klass-reladomo-persistent-writer/AGENTS.md).

## Run both validators

Neither validator needs the other to run first. A caller runs both into the same list of errors, so that one response has the complete list.

## Put every check that needs no query here

A check that can be decided from the JSON, the model and the operation mode belongs in this module, even when it looks like it depends on whether a child is created or updated. A child with a generated key and no key in the JSON is being created, and no query is needed to know that.

## Check each thing once

- Do not repeat type checking that `ObjectNodeTypeCheckingValidator` has done. Repeating a fixed number of checks is tolerable; a second recursive pass over the JSON is not.
- Do not run a validator again on a subtree it has already seen. That reports the same error or warning twice.
- Do not drop or filter warnings to hide a duplicate. Change the walk so the duplicate is not produced.

## Keep model elements in the context

A `ContextNode` holds the model element it stands for, not that element's name as a string. Pass the association end or property itself to a method, not a context node that wraps it and not its name. Keep the context stacks of the validators consistent with each other.

## Report an error at the member it is about

When an error or warning is about one property or association end, push that member onto the context first, so the message starts "Error at Owner.member." and not at the owning class. Do it in the shared helper that handles the member, not at one call site. An error about a name that matches no member stays at the class.
