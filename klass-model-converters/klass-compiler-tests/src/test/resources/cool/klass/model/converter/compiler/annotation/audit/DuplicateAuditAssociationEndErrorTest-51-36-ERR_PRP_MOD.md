```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClassVersion' with modifiers [lastUpdatedBy].[m

At (DuplicateAuditAssociationEndErrorTest.klass:51:37)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m48║ [35massociation [39mVersionCreatedBy
[39m49║ [36m{
[39m50║     [39mdummyVersionClassesCreatedBy[36m: [39mDummyClassVersion[36m[[34m0[36m..[34m*[36m][36m;
[39m51║     [39mcreatedBy[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy [32mlastUpdatedBy[36m;
[39m  ║ [31m                                    ^^^^^^^^^^^^^
[39m54║ [36m}
[39m56║ [35massociation [39mVersionLastUpdatedBy
[39m57║ [36m{
[39m58║     [39mdummyVersionClassesLastUpdatedBy[36m: [39mDummyClassVersion[36m[[34m0[36m..[34m*[36m][36m;
[39m59║     [39mlastUpdatedBy[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy [32mlastUpdatedBy[36m;
[39m  ║ [31m                                        ^^^^^^^^^^^^^
[39m62║ [36m}
[m
[36mLocation:  [mDuplicateAuditAssociationEndErrorTest.klass:51:37[m
[36mFile:      [mDuplicateAuditAssociationEndErrorTest.klass[m
[36mLine:      [m51[m
[36mCharacter: [m37
═════════════════════════════════════════════════════════════════════════════════════════════
```
