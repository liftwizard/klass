```ansi
════════════════════════════════════════ [35mERR_CBY_LBY[m ════════════════════════════════════════
[31mError: Property may not have both 'createdBy' and lastUpdatedBy' modifiers.[m

At (DuplicateAuditModifierErrorTest.klass:24:29)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m21║ [35mclass [39mDummyClass2 [32msystemTemporal [32mversioned [32maudited
[39m22║ [36m{
[39m24║     [39mcreatedById    [36m: [35mString [32mcreatedBy [32mlastUpdatedBy [32muserId [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                            ^^^^^^^^^ ^^^^^^^^^^^^^
[39m25║ [36m}
[m
[36mLocation:  [mDuplicateAuditModifierErrorTest.klass:24:29[m
[36mFile:      [mDuplicateAuditModifierErrorTest.klass[m
[36mLine:      [m24[m
[36mCharacter: [m29
═════════════════════════════════════════════════════════════════════════════════════════════
```
