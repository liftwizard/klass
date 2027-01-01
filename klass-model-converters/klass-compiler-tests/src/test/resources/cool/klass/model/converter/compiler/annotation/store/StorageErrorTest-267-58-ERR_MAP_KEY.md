```ansi
════════════════════════════════════════ [35mERR_MAP_KEY[m ════════════════════════════════════════
[31mError: The join of class 'WronglyJoinedSubClass' must match the key of superclass 'KeyedSuperClass': [KEYED_SUPER_CLASS.ID].[m

At (StorageErrorTest.klass:267:59)

[39m  1║ [35mpackage [39mexample
[39m248║ [35mclass [39mKeyedSuperClass
[39m249║     [35mabstract
[39m250║ [36m{
[39m251║     [39mid[36m: [35mLong [32mkey[36m;
[39m253║ [36m}
[39m265║ [35mmap [35mclass [39mWronglyJoinedSubClass [35mto [39mWRONGLY_JOINED_SUB_CLASS
[39m266║ [36m{
[39m267║     [35mjoin [39mWRONGLY_JOINED_SUB_CLASS[36m.[39mID [35m== [39mKEYED_SUPER_CLASS[36m.[39mCODE[36m;
[39m   ║ [31m                                                          ^^^^
[39m268║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:267:59[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m267[m
[36mCharacter: [m59
═════════════════════════════════════════════════════════════════════════════════════════════
```
