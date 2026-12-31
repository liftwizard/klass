```ansi
════════════════════════════════════════ [35mERR_CBY_LBY[m ════════════════════════════════════════
[31mError: Property may not have both 'createdBy' and lastUpdatedBy' modifiers.[m

At (DuplicateAuditModifierErrorTest.klass:29:27)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m26║ [35massociation [39mCreatedBy
[39m27║ [36m{
[39m28║     [39mdummyClassesCreatedBy[36m: [39mDummyClass[36m[[34m0[36m..[34m*[36m][36m;
[39m29║     [39mcreatedBy[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy [32mlastUpdatedBy[36m;
[39m  ║ [31m                          ^^^^^^^^^ ^^^^^^^^^^^^^
[39m32║ [36m}
[m
[36mLocation:  [mDuplicateAuditModifierErrorTest.klass:29:27[m
[36mFile:      [mDuplicateAuditModifierErrorTest.klass[m
[36mLine:      [m29[m
[36mCharacter: [m27
═════════════════════════════════════════════════════════════════════════════════════════════
```
