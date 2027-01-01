```ansi
════════════════════════════════════════ [35mERR_MAP_PRP[m ════════════════════════════════════════
[31mError: Relationship in association 'JoinedOnDerived' joins on property 'DerivedJoinTarget.derivedSourceId', which is not stored.[m

At (StorageErrorTest.klass:346:5)

[39m  1║ [35mpackage [39mexample
[39m343║ [35mclass [39mDerivedJoinTarget
[39m344║ [36m{
[39m346║     [39mderivedSourceId[36m: [35mLong [32mderived[36m;
[39m   ║ [31m    ^^^^^^^^^^^^^^^
[39m347║ [36m}
[39m349║ [35massociation [39mJoinedOnDerived
[39m350║ [36m{
[39m355║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:346:5[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m346[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
