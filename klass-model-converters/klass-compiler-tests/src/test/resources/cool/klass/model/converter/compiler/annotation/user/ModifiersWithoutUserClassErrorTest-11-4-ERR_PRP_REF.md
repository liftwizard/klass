```ansi
════════════════════════════════════════ [35mERR_PRP_REF[m ════════════════════════════════════════
[31mError: Audit property 'DummyClass.lastUpdatedById' is not referenced in any criteria.[m

At (ModifiersWithoutUserClassErrorTest.klass:11:5)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m 3║ [35mclass [39mDummyClass [32msystemTemporal [32mversioned [32maudited
[39m 4║ [36m{
[39m11║     [39mlastUpdatedById[36m: [35mString [32mlastUpdatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^
[39m12║ [36m}
[m
[36mLocation:  [mModifiersWithoutUserClassErrorTest.klass:11:5[m
[36mFile:      [mModifiersWithoutUserClassErrorTest.klass[m
[36mLine:      [m11[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
