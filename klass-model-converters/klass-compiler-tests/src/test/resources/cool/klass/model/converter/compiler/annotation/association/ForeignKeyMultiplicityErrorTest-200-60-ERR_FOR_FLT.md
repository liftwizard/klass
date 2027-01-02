```ansi
════════════════════════════════════════ [35mERR_FOR_FLT[m ════════════════════════════════════════
[31mError: Foreign keys [DummyTwiceFilteredSource.targetId] are only matched in relationships that have criteria beyond matching keys, so no association end can set them. Add an association from 'DummyTwiceFilteredSource' to 'DummyFilteredTarget' with the relationship 'this.targetId == DummyFilteredTarget.id'.[m

At (ForeignKeyMultiplicityErrorTest.klass:200:61)

[39m  1║ [35mpackage [39mdummy
[39m195║ [35massociation [39mTwiceFilteredSourceHasActiveTarget
[39m196║ [36m{
[39m197║     [39mactiveTwiceFilteredSources[36m: [39mDummyTwiceFilteredSource[36m[[34m0[36m..[34m*[36m][36m;
[39m198║     [39mactiveTarget[36m: [39mDummyFilteredTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m200║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mDummyFilteredTarget[36m.[39mid [35m&& [39mDummyFilteredTarget[36m.[39mstatus [35m== [34m"active"
[39m   ║ [31m                                                            ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m201║ [36m}
[39m203║ [35massociation [39mTwiceFilteredSourceHasInactiveTarget
[39m204║ [36m{
[39m205║     [39minactiveTwiceFilteredSources[36m: [39mDummyTwiceFilteredSource[36m[[34m0[36m..[34m*[36m][36m;
[39m206║     [39minactiveTarget[36m: [39mDummyFilteredTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m208║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mDummyFilteredTarget[36m.[39mid [35m&& [39mDummyFilteredTarget[36m.[39mstatus [35m== [34m"inactive"
[39m   ║ [31m                                                            ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m209║ [36m}
[m
[36mLocation:  [mForeignKeyMultiplicityErrorTest.klass:200:61[m
[36mFile:      [mForeignKeyMultiplicityErrorTest.klass[m
[36mLine:      [m200[m
[36mCharacter: [m61
═════════════════════════════════════════════════════════════════════════════════════════════
```
