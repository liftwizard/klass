```ansi
════════════════════════════════════════ [35mERR_MOD_INF[m ════════════════════════════════════════
[33mWarning: Modifiers [final] on [createdBy] association end 'FinalCreatedByClass.createdBy' are inferred and can be removed.[m

At (AuditAssociationTypeErrorTest.klass:66:37)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m63║ [35massociation [39mFinalCreatedBy
[39m64║ [36m{
[39m65║     [39mfinalCreatedByClasses[36m: [39mFinalCreatedByClass[36m[[34m0[36m..[34m*[36m][36m;
[39m66║     [39mcreatedBy[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mcreatedBy [32mfinal[36m;
[39m  ║ [33m                          [38;5;8m--------- [33m^^^^^
[39m69║ [36m}
[m
[36mLocation:  [mAuditAssociationTypeErrorTest.klass:66:37[m
[36mFile:      [mAuditAssociationTypeErrorTest.klass[m
[36mLine:      [m66[m
[36mCharacter: [m37
═════════════════════════════════════════════════════════════════════════════════════════════
```
