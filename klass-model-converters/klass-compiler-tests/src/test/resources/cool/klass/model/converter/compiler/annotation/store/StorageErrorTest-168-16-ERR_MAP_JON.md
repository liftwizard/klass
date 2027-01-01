```ansi
════════════════════════════════════════ [35mERR_MAP_JON[m ════════════════════════════════════════
[31mError: Association 'MissingJoin' is not many-to-many, so its mapping must have one join but has 0.[m

At (StorageErrorTest.klass:168:17)

[39m  1║ [35mpackage [39mexample
[39m162║ [35massociation [39mMissingJoin
[39m   ║ [31m            [38;5;8m-----------
[39m163║ [36m{
[39m164║     [39mmissingJoinSource[36m: [39mJoinSource[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                                 [38;5;8m------
[39m165║     [39mmissingJoinTargets[36m: [39mJoinedClass[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                   [38;5;8m------
[39m166║ [36m}
[39m168║ [35mmap [35massociation [39mMissingJoin
[39m   ║ [31m                ^^^^^^^^^^^
[39m169║ [36m{
[39m170║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:168:17[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m168[m
[36mCharacter: [m17
═════════════════════════════════════════════════════════════════════════════════════════════
```
