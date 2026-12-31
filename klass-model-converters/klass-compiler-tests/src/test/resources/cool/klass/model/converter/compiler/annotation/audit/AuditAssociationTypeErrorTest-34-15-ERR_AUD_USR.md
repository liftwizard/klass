```ansi
════════════════════════════════════════ [35mERR_AUD_USR[m ════════════════════════════════════════
[31mError: Expected createdBy association end 'DummyClassVersion.createdBy' to have user type, but was NotUserClass.[m

At (AuditAssociationTypeErrorTest.klass:34:16)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m31║ [35massociation [39mVersionCreatedBy
[39m32║ [36m{
[39m33║     [39mdummyVersionClassesCreatedBy[36m: [39mDummyClassVersion[36m[[34m0[36m..[34m*[36m][36m;
[39m34║     [39mcreatedBy[36m: [39mNotUserClass[36m[[34m1[36m..[34m1[36m] [32mcreatedBy[36m;
[39m  ║ [31m               ^^^^^^^^^^^^       ^^^^^^^^^
[39m37║ [36m}
[m
[36mLocation:  [mAuditAssociationTypeErrorTest.klass:34:16[m
[36mFile:      [mAuditAssociationTypeErrorTest.klass[m
[36mLine:      [m34[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
