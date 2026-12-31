```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClassVersion' with modifiers [lastUpdatedBy].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:70:32)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m67║ [35massociation [39mDummyClassVersionHasLastUpdatedBy1
[39m68║ [36m{
[39m69║     [39mdummyClassVersionLastUpdatedBy1[36m: [39mDummyClassVersion[36m[[34m0[36m..[34m*[36m][36m;
[39m70║     [39mlastUpdatedBy1[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mlastUpdatedBy[36m;
[39m  ║ [31m                               ^^^^^^^^^^^^^
[39m73║ [36m}
[39m83║ [35massociation [39mDummyClassVersionHasLastUpdatedBy2
[39m84║ [36m{
[39m85║     [39mdummyClassVersionLastUpdatedBy2[36m: [39mDummyClassVersion[36m[[34m0[36m..[34m*[36m][36m;
[39m86║     [39mlastUpdatedBy2[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mlastUpdatedBy[36m;
[39m  ║ [31m                               ^^^^^^^^^^^^^
[39m89║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:70:32[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m70[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
