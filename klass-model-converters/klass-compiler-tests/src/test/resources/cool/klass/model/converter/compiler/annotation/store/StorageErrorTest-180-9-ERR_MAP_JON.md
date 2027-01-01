```ansi
════════════════════════════════════════ [35mERR_MAP_JON[m ════════════════════════════════════════
[31mError: The mapping of association 'ReversedJoin' must lead from table 'JOIN_SOURCE' to table 'JOINED_CLASS', but this join leads from 'JOINED_CLASS' to 'JOIN_SOURCE'.[m

At (StorageErrorTest.klass:180:10)

[39m  1║ [35mpackage [39mexample
[39m178║ [35mmap [35massociation [39mReversedJoin
[39m179║ [36m{
[39m180║     [35mjoin [39mJOINED_CLASS[36m.[39mREVERSED_ID [35m== [39mJOIN_SOURCE[36m.[39mID[36m;
[39m   ║ [31m         ^^^^^^^^^^^^                ^^^^^^^^^^^
[39m181║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:180:10[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m180[m
[36mCharacter: [m10
═════════════════════════════════════════════════════════════════════════════════════════════
```
