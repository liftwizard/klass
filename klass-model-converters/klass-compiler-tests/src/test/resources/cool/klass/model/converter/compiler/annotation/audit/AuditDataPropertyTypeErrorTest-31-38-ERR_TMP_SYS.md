```ansi
════════════════════════════════════════ [35mERR_TMP_SYS[m ════════════════════════════════════════
[31mError: Property 'DummyClass2.systemFrom' with temporal modifier(s) [from] must be marked as 'system' or 'valid'.[m

At (AuditDataPropertyTypeErrorTest.klass:31:39)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m24║ [35mclass [39mDummyClass2
[39m25║ [36m{
[39m31║     [39msystemFrom     [36m: [35mTemporalInstant[36m? [32mfrom[36m;
[39m  ║ [31m                                      ^^^^
[39m33║ [36m}
[m
[36mLocation:  [mAuditDataPropertyTypeErrorTest.klass:31:39[m
[36mFile:      [mAuditDataPropertyTypeErrorTest.klass[m
[36mLine:      [m31[m
[36mCharacter: [m39
═════════════════════════════════════════════════════════════════════════════════════════════
```
