```ansi
════════════════════════════════════════ [35mERR_MAP_PRP[m ════════════════════════════════════════
[31mError: Relationship in association 'JoinedOnDerived' joins on property 'DerivedJoinTarget.derivedSourceId', which is not stored.[m

At (StorageErrorTest.klass:303:5)

[39m  1║ [35mpackage [39mexample
[39m300║ [35mclass [39mDerivedJoinTarget
[39m301║ [36m{
[39m303║     [39mderivedSourceId[36m: [35mLong [32mderived[36m;
[39m   ║ [31m    ^^^^^^^^^^^^^^^
[39m304║ [36m}
[39m306║ [35massociation [39mJoinedOnDerived
[39m307║ [36m{
[39m312║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:303:5[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m303[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
