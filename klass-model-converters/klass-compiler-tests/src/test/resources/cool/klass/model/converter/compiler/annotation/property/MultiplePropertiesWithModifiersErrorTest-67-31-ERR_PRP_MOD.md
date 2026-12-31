```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'ExampleAuditedInterface' with modifiers [lastUpdatedBy].[m

At (MultiplePropertiesWithModifiersErrorTest.klass:67:32)

[39m 1║ [35mpackage [39mexample
[39m63║ [35minterface [39mExampleAuditedInterface
[39m64║ [36m{
[39m67║     [39mlastUpdatedBy1[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mlastUpdatedBy[36m;
[39m  ║ [31m                               ^^^^^^^^^^^^^
[39m68║     [39mlastUpdatedBy2[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mlastUpdatedBy[36m;
[39m  ║ [31m                               ^^^^^^^^^^^^^
[39m69║ [36m}
[m
[36mLocation:  [mMultiplePropertiesWithModifiersErrorTest.klass:67:32[m
[36mFile:      [mMultiplePropertiesWithModifiersErrorTest.klass[m
[36mLine:      [m67[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
