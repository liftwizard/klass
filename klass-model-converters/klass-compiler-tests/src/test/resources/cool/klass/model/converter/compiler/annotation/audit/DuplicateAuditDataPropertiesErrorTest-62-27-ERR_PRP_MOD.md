```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClassVersion' with modifiers [createdBy].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:62:28)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m59║ [35massociation [39mDummyClassVersionHasCreatedBy1
[39m60║ [36m{
[39m61║     [39mdummyClassVersionCreatedBy1[36m: [39mDummyClassVersion[36m[[34m0[36m..[34m*[36m][36m;
[39m62║     [39mcreatedBy1[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy[36m;
[39m  ║ [31m                           ^^^^^^^^^
[39m65║ [36m}
[39m75║ [35massociation [39mDummyClassVersionHasCreatedBy2
[39m76║ [36m{
[39m77║     [39mdummyClassVersionCreatedBy2[36m: [39mDummyClassVersion[36m[[34m0[36m..[34m*[36m][36m;
[39m78║     [39mcreatedBy2[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy[36m;
[39m  ║ [31m                           ^^^^^^^^^
[39m81║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:62:28[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m62[m
[36mCharacter: [m28
═════════════════════════════════════════════════════════════════════════════════════════════
```
