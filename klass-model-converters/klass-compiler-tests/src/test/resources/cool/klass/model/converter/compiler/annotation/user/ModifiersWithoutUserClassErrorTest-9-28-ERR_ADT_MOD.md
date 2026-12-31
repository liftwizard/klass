```ansi
════════════════════════════════════════ [35mERR_ADT_MOD[m ════════════════════════════════════════
[31mError: Modifiers [createdBy, userId] require one 'user' class in the domain model.[m

At (ModifiersWithoutUserClassErrorTest.klass:9:29)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m 3║ [35mclass [39mDummyClass [32msystemTemporal [32mversioned [32maudited
[39m 4║ [36m{
[39m 9║     [39mcreatedById    [36m: [35mString [32mcreatedBy [32muserId [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                            ^^^^^^^^^ ++++++
[39m12║ [36m}
[m
[36mLocation:  [mModifiersWithoutUserClassErrorTest.klass:9:29[m
[36mFile:      [mModifiersWithoutUserClassErrorTest.klass[m
[36mLine:      [m9[m
[36mCharacter: [m29
═════════════════════════════════════════════════════════════════════════════════════════════
```
