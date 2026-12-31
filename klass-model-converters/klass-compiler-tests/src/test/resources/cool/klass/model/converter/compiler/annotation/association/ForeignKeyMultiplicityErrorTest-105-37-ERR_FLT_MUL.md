```ansi
════════════════════════════════════════ [35mERR_FLT_MUL[m ════════════════════════════════════════
[31mError: Association end 'DummyRequiredFilteredSource.activeTarget' is required, with multiplicity [1..1], but must be optional, since the relationship of association 'RequiredFilteredSourceHasActiveTarget' has criteria beyond matching keys, and an object they exclude has no 'activeTarget'.[m

At (ForeignKeyMultiplicityErrorTest.klass:105:38)

[39m  1║ [35mpackage [39mdummy
[39m102║ [35massociation [39mRequiredFilteredSourceHasActiveTarget
[39m103║ [36m{
[39m104║     [39mrequiredFilteredSources[36m: [39mDummyRequiredFilteredSource[36m[[34m0[36m..[34m*[36m][36m;
[39m105║     [39mactiveTarget[36m: [39mDummyFilteredTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                                     ^^^^^^
[39m107║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mDummyFilteredTarget[36m.[39mid [35m&& [39mDummyFilteredTarget[36m.[39mstatus [35m== [34m"active"
[39m   ║ [31m                                                            [38;5;8m--------------------------------------
[39m108║ [36m}
[m
[36mLocation:  [mForeignKeyMultiplicityErrorTest.klass:105:38[m
[36mFile:      [mForeignKeyMultiplicityErrorTest.klass[m
[36mLine:      [m105[m
[36mCharacter: [m38
═════════════════════════════════════════════════════════════════════════════════════════════
```
