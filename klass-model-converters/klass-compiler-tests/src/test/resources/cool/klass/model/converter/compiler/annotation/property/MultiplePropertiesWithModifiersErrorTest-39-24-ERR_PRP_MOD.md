```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'ExampleAudited' with modifiers [createdBy].[m

At (MultiplePropertiesWithModifiersErrorTest.klass:39:25)

[39m 1║ [35mpackage [39mexample
[39m36║ [35mclass [39mExampleAudited
[39m37║ [36m{
[39m39║     [39mcreatedById[36m: [35mString [32mcreatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                        ^^^^^^^^^
[39m40║     [39mcreatedById2[36m: [35mString [32mcreatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                         ^^^^^^^^^
[39m45║ [36m}
[m
[36mLocation:  [mMultiplePropertiesWithModifiersErrorTest.klass:39:25[m
[36mFile:      [mMultiplePropertiesWithModifiersErrorTest.klass[m
[36mLine:      [m39[m
[36mCharacter: [m25
═════════════════════════════════════════════════════════════════════════════════════════════
```
