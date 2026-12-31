```ansi
════════════════════════════════════════ [35mERR_LUB_NFI[m ════════════════════════════════════════
[31mError: Expected lastUpdatedBy property 'DummyClass2.lastUpdatedById' to not be final.[m

At (AuditDataPropertyTypeErrorTest.klass:29:29)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m24║ [35mclass [39mDummyClass2
[39m25║ [36m{
[39m29║     [39mlastUpdatedById[36m: [35mString [32mlastUpdatedBy [32mfinal[36m;
[39m  ║ [31m                            ^^^^^^^^^^^^^ ^^^^^
[39m33║ [36m}
[m
[36mLocation:  [mAuditDataPropertyTypeErrorTest.klass:29:29[m
[36mFile:      [mAuditDataPropertyTypeErrorTest.klass[m
[36mLine:      [m29[m
[36mCharacter: [m29
═════════════════════════════════════════════════════════════════════════════════════════════
```
