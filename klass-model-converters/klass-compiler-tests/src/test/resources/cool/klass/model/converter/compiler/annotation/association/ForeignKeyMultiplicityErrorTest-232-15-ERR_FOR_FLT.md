```ansi
════════════════════════════════════════ [35mERR_FOR_FLT[m ════════════════════════════════════════
[31mError: Foreign keys [DummyCompoundOnlyFilteredSource.targetId1, DummyCompoundOnlyFilteredSource.targetId2] are only matched in relationships that have criteria beyond matching keys, so no association end can set them. Add an association from 'DummyCompoundOnlyFilteredSource' to 'DummyCompoundFilteredTarget' with the relationship 'this.targetId1 == DummyCompoundFilteredTarget.key1 && this.targetId2 == DummyCompoundFilteredTarget.key2'.[m

At (ForeignKeyMultiplicityErrorTest.klass:232:16)

[39m  1║ [35mpackage [39mdummy
[39m225║ [35massociation [39mCompoundOnlyFilteredSourceHasInactiveTarget
[39m226║ [36m{
[39m227║     [39mcompoundOnlyFilteredSources[36m: [39mDummyCompoundOnlyFilteredSource[36m[[34m0[36m..[34m*[36m][36m;
[39m228║     [39minactiveTarget[36m: [39mDummyCompoundFilteredTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m230║     [35mrelationship [32mthis[36m.[39mtargetId1 [35m== [39mDummyCompoundFilteredTarget[36m.[39mkey1
[39m231║             [35m&& [32mthis[36m.[39mtargetId2 [35m== [39mDummyCompoundFilteredTarget[36m.[39mkey2
[39m232║             [35m&& [39mDummyCompoundFilteredTarget[36m.[39mstatus [35m== [34m"inactive"
[39m   ║ [31m               ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m233║ [36m}
[m
[36mLocation:  [mForeignKeyMultiplicityErrorTest.klass:232:16[m
[36mFile:      [mForeignKeyMultiplicityErrorTest.klass[m
[36mLine:      [m232[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
