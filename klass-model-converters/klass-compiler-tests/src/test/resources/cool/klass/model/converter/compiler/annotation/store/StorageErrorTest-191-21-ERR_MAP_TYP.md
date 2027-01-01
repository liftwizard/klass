```ansi
════════════════════════════════════════ [35mERR_MAP_TYP[m ════════════════════════════════════════
[31mError: Column 'JOIN_SOURCE.ID' has type 'Long' but column 'JOINED_CLASS.TEXT_ID' has type 'String'.[m

At (StorageErrorTest.klass:191:22)

[39m  1║ [35mpackage [39mexample
[39m127║ [35mclass [39mJoinSource
[39m128║ [36m{
[39m129║     [39mid[36m: [35mLong [32mkey[36m;
[39m   ║ [31m        ^^^^
[39m130║ [36m}
[39m156║ [35mtable [39mJOINED_CLASS
[39m   ║ [31m      [38;5;8m------------
[39m157║ [36m{
[39m159║     [39mTEXT_ID[36m: [35mString[36m;
[39m   ║ [31m    [38;5;8m-------  [31m^^^^^^
[39m160║ [36m}
[39m189║ [35mmap [35massociation [39mMismatchedJoinTypes
[39m190║ [36m{
[39m191║     [35mjoin [39mJOIN_SOURCE[36m.[39mID [35m== [39mJOINED_CLASS[36m.[39mTEXT_ID[36m;
[39m   ║ [31m                           [38;5;8m------------ -------
[39m192║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:191:22[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m191[m
[36mCharacter: [m22
═════════════════════════════════════════════════════════════════════════════════════════════
```
