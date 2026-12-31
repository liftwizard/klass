```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClass' with modifiers [createdBy].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:30:28)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m27║ [35massociation [39mDummyClassHasCreatedBy1
[39m28║ [36m{
[39m29║     [39mdummyClassCreatedBy1[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m30║     [39mcreatedBy1[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy[36m;
[39m  ║ [31m                           ^^^^^^^^^
[39m33║ [36m}
[39m43║ [35massociation [39mDummyClassHasCreatedBy2
[39m44║ [36m{
[39m45║     [39mdummyClassCreatedBy2[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m46║     [39mcreatedBy2[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy[36m;
[39m  ║ [31m                           ^^^^^^^^^
[39m49║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:30:28[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m30[m
[36mCharacter: [m28
═════════════════════════════════════════════════════════════════════════════════════════════
```
