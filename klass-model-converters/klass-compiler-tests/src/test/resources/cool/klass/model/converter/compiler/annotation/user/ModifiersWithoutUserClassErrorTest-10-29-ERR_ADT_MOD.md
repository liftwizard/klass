```ansi
════════════════════════════════════════ [35mERR_ADT_MOD[m ════════════════════════════════════════
[31mError: Modifiers [createdOn] require one 'user' class in the domain model.[m

At (ModifiersWithoutUserClassErrorTest.klass:10:30)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m 3║ [35mclass [39mDummyClass [32msystemTemporal [32mversioned [32maudited
[39m 4║ [36m{
[39m10║     [39mcreatedOn      [36m: [35mInstant [32mcreatedOn[36m;
[39m  ║ [31m                             ^^^^^^^^^
[39m12║ [36m}
[m
[36mLocation:  [mModifiersWithoutUserClassErrorTest.klass:10:30[m
[36mFile:      [mModifiersWithoutUserClassErrorTest.klass[m
[36mLine:      [m10[m
[36mCharacter: [m30
═════════════════════════════════════════════════════════════════════════════════════════════
```
