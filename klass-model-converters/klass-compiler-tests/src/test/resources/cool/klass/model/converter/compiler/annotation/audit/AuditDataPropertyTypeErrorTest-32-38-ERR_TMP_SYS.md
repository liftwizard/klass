```ansi
════════════════════════════════════════ [35mERR_TMP_SYS[m ════════════════════════════════════════
[31mError: Property 'DummyClass2.systemTo' with temporal modifier(s) [to] must be marked as 'system' or 'valid'.[m

At (AuditDataPropertyTypeErrorTest.klass:32:39)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m24║ [35mclass [39mDummyClass2
[39m25║ [36m{
[39m32║     [39msystemTo       [36m: [35mTemporalInstant[36m? [32mto[36m;
[39m  ║ [31m                                      ^^
[39m33║ [36m}
[m
[36mLocation:  [mAuditDataPropertyTypeErrorTest.klass:32:39[m
[36mFile:      [mAuditDataPropertyTypeErrorTest.klass[m
[36mLine:      [m32[m
[36mCharacter: [m39
═════════════════════════════════════════════════════════════════════════════════════════════
```
