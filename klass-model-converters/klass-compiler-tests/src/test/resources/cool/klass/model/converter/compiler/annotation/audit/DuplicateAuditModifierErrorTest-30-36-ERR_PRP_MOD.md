```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClass' with modifiers [lastUpdatedBy].[m

At (DuplicateAuditModifierErrorTest.klass:30:37)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m27║ [35massociation [39mCreatedBy
[39m28║ [36m{
[39m29║     [39mdummyClassesCreatedBy[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m30║     [39mcreatedBy[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy [32mlastUpdatedBy[36m;
[39m  ║ [31m                                    ^^^^^^^^^^^^^
[39m33║ [36m}
[39m35║ [35massociation [39mLastUpdatedBy
[39m36║ [36m{
[39m37║     [39mdummyClassesLastUpdatedBy[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m38║     [39mlastUpdatedBy[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy [32mlastUpdatedBy[36m;
[39m  ║ [31m                                        ^^^^^^^^^^^^^
[39m41║ [36m}
[m
[36mLocation:  [mDuplicateAuditModifierErrorTest.klass:30:37[m
[36mFile:      [mDuplicateAuditModifierErrorTest.klass[m
[36mLine:      [m30[m
[36mCharacter: [m37
═════════════════════════════════════════════════════════════════════════════════════════════
```
