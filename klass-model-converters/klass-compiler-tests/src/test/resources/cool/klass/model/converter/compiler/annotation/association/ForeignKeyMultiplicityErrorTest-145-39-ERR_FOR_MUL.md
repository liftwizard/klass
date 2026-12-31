```ansi
════════════════════════════════════════ [35mERR_FOR_MUL[m ════════════════════════════════════════
[31mError: Association end 'DummyOptionalCompoundSource.requiredTarget' is required, with multiplicity [1..1], but foreign keys [DummyOptionalCompoundSource.targetFirstId, DummyOptionalCompoundSource.targetSecondId] are optional. The properties must match.[m

At (ForeignKeyMultiplicityErrorTest.klass:145:40)

[39m  1║ [35mpackage [39mdummy
[39m135║ [35mclass [39mDummyOptionalCompoundSource
[39m   ║ [31m      [38;5;8m---------------------------
[39m136║ [36m{
[39m138║     [39mtargetFirstId[36m: [35mLong[36m? [32mprivate[36m;
[39m   ║ [31m    [38;5;8m-------------      [31m^
[39m139║     [39mtargetSecondId[36m: [35mLong[36m? [32mprivate[36m;
[39m   ║ [31m    [38;5;8m--------------      [31m^
[39m140║ [36m}
[39m142║ [35massociation [39mOptionalCompoundSourceHasRequiredTarget
[39m143║ [36m{
[39m144║     [39moptionalCompoundSources[36m: [39mDummyOptionalCompoundSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                             [38;5;8m---------------------------
[39m145║     [39mrequiredTarget[36m: [39mDummyCompoundTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                                       ^^^^^^
[39m147║     [35mrelationship [32mthis[36m.[39mtargetFirstId [35m== [39mDummyCompoundTarget[36m.[39mfirstId
[39m   ║ [31m                      [38;5;8m-------------
[39m148║             [35m&& [32mthis[36m.[39mtargetSecondId [35m== [39mDummyCompoundTarget[36m.[39msecondId
[39m   ║ [31m                    [38;5;8m--------------
[39m149║ [36m}
[m
[36mLocation:  [mForeignKeyMultiplicityErrorTest.klass:145:40[m
[36mFile:      [mForeignKeyMultiplicityErrorTest.klass[m
[36mLine:      [m145[m
[36mCharacter: [m40
═════════════════════════════════════════════════════════════════════════════════════════════
```
