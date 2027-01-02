```ansi
════════════════════════════════════════ [35mERR_FOR_FLT[m ════════════════════════════════════════
[31mError: Foreign keys [DummyFilteredChild.parentId] are only matched in relationships that have criteria beyond matching keys, so no association end can set them. Add an association from 'DummyFilteredChild' to 'DummyFilteredParent' with the relationship 'this.parentId == DummyFilteredParent.id'.[m

At (ForeignKeyMultiplicityErrorTest.klass:252:60)

[39m  1║ [35mpackage [39mdummy
[39m247║ [35massociation [39mFilteredParentHasActiveChildren
[39m248║ [36m{
[39m249║     [39mparentOfActiveChildren[36m: [39mDummyFilteredParent[36m[[34m0[36m..[34m1[36m][36m;
[39m250║     [39mactiveChildren[36m: [39mDummyFilteredChild[36m[[34m0[36m..[34m*[36m][36m;
[39m252║     [35mrelationship [32mthis[36m.[39mid [35m== [39mDummyFilteredChild[36m.[39mparentId [35m&& [39mDummyFilteredChild[36m.[39mstatus [35m== [34m"active"
[39m   ║ [31m                                                           ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m253║ [36m}
[m
[36mLocation:  [mForeignKeyMultiplicityErrorTest.klass:252:60[m
[36mFile:      [mForeignKeyMultiplicityErrorTest.klass[m
[36mLine:      [m252[m
[36mCharacter: [m60
═════════════════════════════════════════════════════════════════════════════════════════════
```
