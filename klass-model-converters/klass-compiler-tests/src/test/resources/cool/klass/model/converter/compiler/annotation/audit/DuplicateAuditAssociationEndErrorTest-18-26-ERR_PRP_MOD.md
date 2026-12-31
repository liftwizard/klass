```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClass' with modifiers [createdBy].[m

At (DuplicateAuditAssociationEndErrorTest.klass:18:27)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m15║ [35massociation [39mCreatedBy
[39m16║ [36m{
[39m17║     [39mdummyClassesCreatedBy[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m18║     [39mcreatedBy[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy[36m;
[39m  ║ [31m                          ^^^^^^^^^
[39m21║ [36m}
[39m31║ [35massociation [39mCreatedByDuplicate
[39m32║ [36m{
[39m33║     [39mdummyClassesCreatedByDuplicate[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m34║     [39mcreatedByDuplicate[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy[36m;
[39m  ║ [31m                                   ^^^^^^^^^
[39m37║ [36m}
[m
[36mLocation:  [mDuplicateAuditAssociationEndErrorTest.klass:18:27[m
[36mFile:      [mDuplicateAuditAssociationEndErrorTest.klass[m
[36mLine:      [m18[m
[36mCharacter: [m27
═════════════════════════════════════════════════════════════════════════════════════════════
```
