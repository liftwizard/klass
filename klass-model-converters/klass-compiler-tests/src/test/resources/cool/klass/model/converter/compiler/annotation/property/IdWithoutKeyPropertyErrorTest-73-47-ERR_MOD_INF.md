```ansi
════════════════════════════════════════ [35mERR_MOD_INF[m ════════════════════════════════════════
[33mWarning: Modifier 'final' on association end 'CompoundKeySource.compoundKeyTarget' is inferred and can be removed, because all of its foreign keys are part of the key.[m

At (IdWithoutKeyPropertyErrorTest.klass:73:48)

[39m 1║ [35mpackage [39mexample
[39m64║ [35mclass [39mCompoundKeySource
[39m  ║ [33m      [38;5;8m-----------------
[39m65║ [36m{
[39m66║     [39mtargetFirstId[36m: [35mLong [32mkey [32mprivate[36m;
[39m  ║ [33m    [38;5;8m-------------       ---
[39m67║     [39mtargetSecondId[36m: [35mLong [32mkey [32mprivate[36m;
[39m  ║ [33m    [38;5;8m--------------       ---
[39m68║ [36m}
[39m70║ [35massociation [39mKeyReferenceWithFinal
[39m71║ [36m{
[39m72║     [39mcompoundKeySources[36m: [39mCompoundKeySource[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [33m                        [38;5;8m-----------------
[39m73║     [39mcompoundKeyTarget[36m: [39mCompoundKeyTarget[36m[[34m1[36m..[34m1[36m] [32mfinal[36m;
[39m  ║ [33m                                               ^^^^^
[39m75║     [35mrelationship [32mthis[36m.[39mtargetFirstId [35m== [39mCompoundKeyTarget[36m.[39mfirstId
[39m  ║ [33m                      [38;5;8m-------------
[39m76║             [35m&& [32mthis[36m.[39mtargetSecondId [35m== [39mCompoundKeyTarget[36m.[39msecondId
[39m  ║ [33m                    [38;5;8m--------------
[39m77║ [36m}
[m
[36mLocation:  [mIdWithoutKeyPropertyErrorTest.klass:73:48[m
[36mFile:      [mIdWithoutKeyPropertyErrorTest.klass[m
[36mLine:      [m73[m
[36mCharacter: [m48
═════════════════════════════════════════════════════════════════════════════════════════════
```
