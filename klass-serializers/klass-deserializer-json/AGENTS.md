# JSON deserializer

This module validates incoming JSON against the domain model without touching the database. `ObjectNodeTypeCheckingValidator` walks the JSON and checks types. `RequiredPropertiesValidator` walks the domain model and checks which properties must, may and must not be present. The checks that need a query are in [persistent writer](../../klass-reladomo/klass-reladomo-persistent-writer/AGENTS.md).

## Run both validators

Neither validator needs the other to run first. A caller runs both into the same list of errors, so that one response has the complete list.

## Put every check that needs no query here

Every check that can be decided from the JSON, the model and the operation mode belongs in this module.

## Check each thing once

Do not walk the JSON a second time to check types, because `ObjectNodeTypeCheckingValidator` already does that. Do not run a validator again on a subtree it has already seen, because that reports the same error or warning twice. If you see a duplicate, change the walk so that it is not produced, instead of filtering it out.
