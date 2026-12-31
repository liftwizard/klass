```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'ExampleAudited' with modifiers [lastUpdatedBy].[m

At (MultiplePropertiesWithModifiersErrorTest.klass:43:29)

[39m 1║ [35mpackage [39mexample
[39m36║ [35mclass [39mExampleAudited
[39m37║ [36m{
[39m43║     [39mlastUpdatedById[36m: [35mString [32mlastUpdatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                            ^^^^^^^^^^^^^
[39m44║     [39mlastUpdatedById2[36m: [35mString [32mlastUpdatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                             ^^^^^^^^^^^^^
[39m45║ [36m}
[m
[36mLocation:  [mMultiplePropertiesWithModifiersErrorTest.klass:43:29[m
[36mFile:      [mMultiplePropertiesWithModifiersErrorTest.klass[m
[36mLine:      [m43[m
[36mCharacter: [m29
═════════════════════════════════════════════════════════════════════════════════════════════
```
