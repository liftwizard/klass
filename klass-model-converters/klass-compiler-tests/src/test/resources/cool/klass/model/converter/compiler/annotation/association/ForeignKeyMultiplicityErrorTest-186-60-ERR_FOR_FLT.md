```ansi
════════════════════════════════════════ [35mERR_FOR_FLT[m ════════════════════════════════════════
[31mError: Foreign keys [DummyOnlyFilteredSource.targetId] are only matched in relationships that have criteria beyond matching keys, so no association end can set them. Add an association from 'DummyOnlyFilteredSource' to 'DummyFilteredTarget' with the relationship 'this.targetId == DummyFilteredTarget.id'.[m

At (ForeignKeyMultiplicityErrorTest.klass:186:61)

[39m  1║ [35mpackage [39mdummy
[39m181║ [35massociation [39mOnlyFilteredSourceHasActiveTarget
[39m182║ [36m{
[39m183║     [39monlyFilteredSources[36m: [39mDummyOnlyFilteredSource[36m[[34m0[36m..[34m*[36m][36m;
[39m184║     [39mactiveTarget[36m: [39mDummyFilteredTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m186║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mDummyFilteredTarget[36m.[39mid [35m&& [39mDummyFilteredTarget[36m.[39mstatus [35m== [34m"active"
[39m   ║ [31m                                                            ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m187║ [36m}
[m
[36mLocation:  [mForeignKeyMultiplicityErrorTest.klass:186:61[m
[36mFile:      [mForeignKeyMultiplicityErrorTest.klass[m
[36mLine:      [m186[m
[36mCharacter: [m61
═════════════════════════════════════════════════════════════════════════════════════════════
```
