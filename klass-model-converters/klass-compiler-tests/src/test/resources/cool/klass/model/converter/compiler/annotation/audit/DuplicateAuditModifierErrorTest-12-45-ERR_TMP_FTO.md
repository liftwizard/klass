```ansi
════════════════════════════════════════ [35mERR_TMP_FTO[m ════════════════════════════════════════
[31mError: Property may not have both 'from' and to' modifiers.[m

At (DuplicateAuditModifierErrorTest.klass:12:46)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m 8║ [35mclass [39mDummyClass [32msystemTemporal [32mversioned [32maudited
[39m 9║ [36m{
[39m12║     [39msystemFromTo   [36m: [35mTemporalInstant[36m? [32msystem [32mfrom [32mto[36m;
[39m  ║ [31m                                             ^^^^ ^^
[39m18║ [36m}
[m
[36mLocation:  [mDuplicateAuditModifierErrorTest.klass:12:46[m
[36mFile:      [mDuplicateAuditModifierErrorTest.klass[m
[36mLine:      [m12[m
[36mCharacter: [m46
═════════════════════════════════════════════════════════════════════════════════════════════
```
