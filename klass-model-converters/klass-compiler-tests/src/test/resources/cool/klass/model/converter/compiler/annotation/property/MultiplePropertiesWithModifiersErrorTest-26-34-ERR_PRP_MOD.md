```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'ExampleTemporal' with modifiers [system, from].[m

At (MultiplePropertiesWithModifiersErrorTest.klass:26:35)

[39m 1║ [35mpackage [39mexample
[39m22║ [35mclass [39mExampleTemporal
[39m23║ [36m{
[39m26║     [39msystemFrom1[36m: [35mTemporalInstant[36m? [32msystem [32mfrom[36m;
[39m  ║ [31m                                  ^^^^^^ ^^^^
[39m27║     [39msystemFrom2[36m: [35mTemporalInstant[36m? [32msystem [32mfrom[36m;
[39m  ║ [31m                                  ^^^^^^ ^^^^
[39m34║ [36m}
[m
[36mLocation:  [mMultiplePropertiesWithModifiersErrorTest.klass:26:35[m
[36mFile:      [mMultiplePropertiesWithModifiersErrorTest.klass[m
[36mLine:      [m26[m
[36mCharacter: [m35
═════════════════════════════════════════════════════════════════════════════════════════════
```
