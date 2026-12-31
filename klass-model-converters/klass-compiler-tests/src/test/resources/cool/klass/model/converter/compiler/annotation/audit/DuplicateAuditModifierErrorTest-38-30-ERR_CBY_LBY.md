```ansi
════════════════════════════════════════ [35mERR_CBY_LBY[m ════════════════════════════════════════
[31mError: Property may not have both 'createdBy' and lastUpdatedBy' modifiers.[m

At (DuplicateAuditModifierErrorTest.klass:38:31)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m35║ [35massociation [39mLastUpdatedBy
[39m36║ [36m{
[39m37║     [39mdummyClassesLastUpdatedBy[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m38║     [39mlastUpdatedBy[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy [32mlastUpdatedBy[36m;
[39m  ║ [31m                              ^^^^^^^^^ ^^^^^^^^^^^^^
[39m41║ [36m}
[m
[36mLocation:  [mDuplicateAuditModifierErrorTest.klass:38:31[m
[36mFile:      [mDuplicateAuditModifierErrorTest.klass[m
[36mLine:      [m38[m
[36mCharacter: [m31
═════════════════════════════════════════════════════════════════════════════════════════════
```
