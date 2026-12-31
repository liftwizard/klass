```ansi
════════════════════════════════════════ [35mERR_FOR_FIN[m ════════════════════════════════════════
[31mError: Association end 'SomeForeignKeyNotFinalSource.someNotFinalTarget' is final but foreign key 'SomeForeignKeyNotFinalSource.compoundTargetSecondId' is not final. The two properties must match.[m

At (InvalidModifierErrorTest.klass:189:49)

[39m  1║ [35mpackage [39mtest
[39m179║ [35mclass [39mSomeForeignKeyNotFinalSource
[39m   ║ [31m      [38;5;8m----------------------------
[39m180║ [36m{
[39m183║     [39mcompoundTargetSecondId[36m: [35mLong [32mprivate[36m;
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^
[39m184║ [36m}
[39m186║ [35massociation [39mSomeForeignKeyNotFinal
[39m187║ [36m{
[39m188║     [39msomeNotFinalSources[36m: [39mSomeForeignKeyNotFinalSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                         [38;5;8m----------------------------
[39m189║     [39msomeNotFinalTarget[36m: [39mCompoundKeyTarget[36m[[34m1[36m..[34m1[36m] [32mfinal[36m;
[39m   ║ [31m                                                ^^^^^
[39m191║     [35mrelationship [32mthis[36m.[39mcompoundTargetFirstId [35m== [39mCompoundKeyTarget[36m.[39mfirstId
[39m192║             [35m&& [32mthis[36m.[39mcompoundTargetSecondId [35m== [39mCompoundKeyTarget[36m.[39msecondId
[39m   ║ [31m                    [38;5;8m----------------------
[39m193║ [36m}
[m
[36mLocation:  [mInvalidModifierErrorTest.klass:189:49[m
[36mFile:      [mInvalidModifierErrorTest.klass[m
[36mLine:      [m189[m
[36mCharacter: [m49
═════════════════════════════════════════════════════════════════════════════════════════════
```
