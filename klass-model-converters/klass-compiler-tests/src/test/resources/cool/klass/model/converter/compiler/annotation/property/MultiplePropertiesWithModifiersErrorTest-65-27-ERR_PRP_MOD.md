```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'ExampleAuditedInterface' with modifiers [createdBy].[m

At (MultiplePropertiesWithModifiersErrorTest.klass:65:28)

[39m 1║ [35mpackage [39mexample
[39m63║ [35minterface [39mExampleAuditedInterface
[39m64║ [36m{
[39m65║     [39mcreatedBy1[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy[36m;
[39m  ║ [31m                           ^^^^^^^^^
[39m66║     [39mcreatedBy2[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy[36m;
[39m  ║ [31m                           ^^^^^^^^^
[39m69║ [36m}
[m
[36mLocation:  [mMultiplePropertiesWithModifiersErrorTest.klass:65:28[m
[36mFile:      [mMultiplePropertiesWithModifiersErrorTest.klass[m
[36mLine:      [m65[m
[36mCharacter: [m28
═════════════════════════════════════════════════════════════════════════════════════════════
```
