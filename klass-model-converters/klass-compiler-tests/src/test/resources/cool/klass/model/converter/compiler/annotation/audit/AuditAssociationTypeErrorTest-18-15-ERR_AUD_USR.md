```ansi
════════════════════════════════════════ [35mERR_AUD_USR[m ════════════════════════════════════════
[31mError: Expected createdBy association end 'DummyClass.createdBy' to have user type, but was NotUserClass.[m

At (AuditAssociationTypeErrorTest.klass:18:16)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m15║ [35massociation [39mCreatedBy
[39m16║ [36m{
[39m17║     [39mdummyClassesCreatedBy[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m18║     [39mcreatedBy[36m: [39mNotUserClass[36m[[34m1[36m..[34m1[36m] [32mcreatedBy[36m;
[39m  ║ [31m               ^^^^^^^^^^^^       ^^^^^^^^^
[39m21║ [36m}
[m
[36mLocation:  [mAuditAssociationTypeErrorTest.klass:18:16[m
[36mFile:      [mAuditAssociationTypeErrorTest.klass[m
[36mLine:      [m18[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
