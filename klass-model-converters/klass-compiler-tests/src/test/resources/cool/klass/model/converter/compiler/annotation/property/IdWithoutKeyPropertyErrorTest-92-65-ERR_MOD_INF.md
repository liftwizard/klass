```ansi
════════════════════════════════════════ [35mERR_MOD_INF[m ════════════════════════════════════════
[33mWarning: Modifier 'final' on association end 'InferredRelationshipSource.inferredRelationshipTarget' is inferred and can be removed, because all of its foreign keys are part of the key.[m

At (IdWithoutKeyPropertyErrorTest.klass:92:66)

[39m 1║ [35mpackage [39mexample
[39m84║ [35mclass [39mInferredRelationshipSource
[39m  ║ [33m      [38;5;8m--------------------------
[39m85║ [36m{
[39m86║     [39minferredRelationshipTargetKey[36m: [35mLong [32mkey [32mprivate[36m;
[39m  ║ [33m    [38;5;8m-----------------------------       ---
[39m87║ [36m}
[39m89║ [35massociation [39mInferredRelationshipWithFinal
[39m  ║ [33m            [32m^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m90║ [36m{
[39m91║     [39minferredRelationshipSources[36m: [39mInferredRelationshipSource[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [33m                                 [38;5;8m--------------------------
[39m92║     [39minferredRelationshipTarget[36m: [39mInferredRelationshipTarget[36m[[34m1[36m..[34m1[36m] [32mfinal[36m;
[39m  ║ [33m                                                                 ^^^^^
[39m +║     [35mrelationship [32mthis[36m.[39minferredRelationshipTargetKey [35m== [39mInferredRelationshipTarget[36m.[39mkey
[39m  ║ [33m                      [38;5;8m+++++++++++++++++++++++++++++
[39m93║ [36m}
[m
[36mLocation:  [mIdWithoutKeyPropertyErrorTest.klass:92:66[m
[36mFile:      [mIdWithoutKeyPropertyErrorTest.klass[m
[36mLine:      [m92[m
[36mCharacter: [m66
═════════════════════════════════════════════════════════════════════════════════════════════
```
