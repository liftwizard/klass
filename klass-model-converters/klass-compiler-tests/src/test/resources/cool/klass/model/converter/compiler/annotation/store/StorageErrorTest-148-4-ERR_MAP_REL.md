```ansi
════════════════════════════════════════ [35mERR_MAP_REL[m ════════════════════════════════════════
[31mError: Association 'JoinedTwice' is joined by both its relationship and its mapping.[m

At (StorageErrorTest.klass:148:5)

[39m  1║ [35mpackage [39mexample
[39m138║ [35massociation [39mJoinedTwice
[39m   ║ [31m            [38;5;8m-----------
[39m139║ [36m{
[39m140║     [39mjoinedTwiceSource[36m: [39mJoinSource[36m[[34m1[36m..[34m1[36m][36m;
[39m141║     [39mjoinedTwiceTargets[36m: [39mJoinTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m143║     [35mrelationship [32mthis[36m.[39mid [35m== [39mJoinTarget[36m.[39msourceId
[39m   ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m144║ [36m}
[39m146║ [35mmap [35massociation [39mJoinedTwice
[39m   ║ [31m                [38;5;8m-----------
[39m147║ [36m{
[39m148║     [35mjoin [39mJOIN_SOURCE[36m.[39mID [35m== [39mJOIN_TARGET[36m.[39mSOURCE_ID[36m;
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m149║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:148:5[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m148[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
