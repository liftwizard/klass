```ansi
════════════════════════════════════════ [35mERR_CBY_LBY[m ════════════════════════════════════════
[31mError: Property may not have both 'createdBy' and lastUpdatedBy' modifiers.[m

At (DuplicateAuditAssociationEndErrorTest.klass:59:31)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m56║ [35massociation [39mVersionLastUpdatedBy
[39m57║ [36m{
[39m58║     [39mdummyVersionClassesLastUpdatedBy[36m: [39mDummyClassVersion[36m[[34m0[36m..[34m*[36m][36m;
[39m59║     [39mlastUpdatedBy[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy [32mlastUpdatedBy[36m;
[39m  ║ [31m                              ^^^^^^^^^ ^^^^^^^^^^^^^
[39m62║ [36m}
[m
[36mLocation:  [mDuplicateAuditAssociationEndErrorTest.klass:59:31[m
[36mFile:      [mDuplicateAuditAssociationEndErrorTest.klass[m
[36mLine:      [m59[m
[36mCharacter: [m31
═════════════════════════════════════════════════════════════════════════════════════════════
```
