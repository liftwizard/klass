```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'ExampleTemporal' with modifiers [valid, to].[m

At (MultiplePropertiesWithModifiersErrorTest.klass:31:32)

[39m 1║ [35mpackage [39mexample
[39m22║ [35mclass [39mExampleTemporal
[39m23║ [36m{
[39m31║     [39mvalidTo1[36m: [35mTemporalInstant[36m? [32mvalid [32mto[36m;
[39m  ║ [31m                               ^^^^^ ^^
[39m32║     [39mvalidTo2[36m: [35mTemporalInstant[36m? [32mvalid [32mto[36m;
[39m  ║ [31m                               ^^^^^ ^^
[39m33║     [39mvalidTo3[36m: [35mTemporalInstant[36m? [32mvalid [32mto[36m;
[39m  ║ [31m                               ^^^^^ ^^
[39m34║ [36m}
[m
[36mLocation:  [mMultiplePropertiesWithModifiersErrorTest.klass:31:32[m
[36mFile:      [mMultiplePropertiesWithModifiersErrorTest.klass[m
[36mLine:      [m31[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
