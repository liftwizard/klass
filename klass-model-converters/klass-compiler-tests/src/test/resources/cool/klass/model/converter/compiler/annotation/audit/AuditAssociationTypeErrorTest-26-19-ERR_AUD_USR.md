```ansi
════════════════════════════════════════ [35mERR_AUD_USR[m ════════════════════════════════════════
[31mError: Expected lastUpdatedBy association end 'DummyClass.lastUpdatedBy' to have user type, but was NotUserClass.[m

At (AuditAssociationTypeErrorTest.klass:26:20)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m23║ [35massociation [39mLastUpdatedBy
[39m24║ [36m{
[39m25║     [39mdummyClassesLastUpdatedBy[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m26║     [39mlastUpdatedBy[36m: [39mNotUserClass[36m[[34m1[36m..[34m1[36m] [32mlastUpdatedBy [32mfinal[36m;
[39m  ║ [31m                   ^^^^^^^^^^^^       ^^^^^^^^^^^^^
[39m29║ [36m}
[m
[36mLocation:  [mAuditAssociationTypeErrorTest.klass:26:20[m
[36mFile:      [mAuditAssociationTypeErrorTest.klass[m
[36mLine:      [m26[m
[36mCharacter: [m20
═════════════════════════════════════════════════════════════════════════════════════════════
```
