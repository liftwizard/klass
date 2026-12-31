```ansi
════════════════════════════════════════ [35mERR_DUP_MOD[m ════════════════════════════════════════
[31mError: Duplicate modifier 'from'.[m

At (DuplicateAuditModifierErrorTest.klass:14:46)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m 8║ [35mclass [39mDummyClass [32msystemTemporal [32mversioned [32maudited
[39m 9║ [36m{
[39m14║     [39msystemFrom     [36m: [35mTemporalInstant[36m? [32msystem [32mfrom [32mfrom[36m;
[39m  ║ [31m                                             ^^^^ ^^^^
[39m19║ [36m}
[m
[36mLocation:  [mDuplicateAuditModifierErrorTest.klass:14:46[m
[36mFile:      [mDuplicateAuditModifierErrorTest.klass[m
[36mLine:      [m14[m
[36mCharacter: [m46
═════════════════════════════════════════════════════════════════════════════════════════════
```
