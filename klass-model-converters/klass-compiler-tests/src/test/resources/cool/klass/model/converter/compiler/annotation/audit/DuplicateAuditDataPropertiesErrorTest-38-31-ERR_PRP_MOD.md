```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClass' with modifiers [lastUpdatedBy].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:38:32)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m35║ [35massociation [39mDummyClassHasLastUpdatedBy1
[39m36║ [36m{
[39m37║     [39mdummyClassLastUpdatedBy1[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m38║     [39mlastUpdatedBy1[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mlastUpdatedBy[36m;
[39m  ║ [31m                               ^^^^^^^^^^^^^
[39m41║ [36m}
[39m51║ [35massociation [39mDummyClassHasLastUpdatedBy2
[39m52║ [36m{
[39m53║     [39mdummyClassLastUpdatedBy2[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m54║     [39mlastUpdatedBy2[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mlastUpdatedBy[36m;
[39m  ║ [31m                               ^^^^^^^^^^^^^
[39m57║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:38:32[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m38[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
