```ansi
════════════════════════════════════════ [35mERR_MAP_KEY[m ════════════════════════════════════════
[31mError: The join of class 'WronglyJoinedSubClass' must match the key of superclass 'KeyedSuperClass': [KEYED_SUPER_CLASS.ID].[m

At (StorageErrorTest.klass:310:59)

[39m  1║ [35mpackage [39mexample
[39m291║ [35mclass [39mKeyedSuperClass
[39m292║     [35mabstract
[39m293║ [36m{
[39m294║     [39mid[36m: [35mLong [32mkey[36m;
[39m296║ [36m}
[39m308║ [35mmap [35mclass [39mWronglyJoinedSubClass [35mto [39mWRONGLY_JOINED_SUB_CLASS
[39m309║ [36m{
[39m310║     [35mjoin [39mWRONGLY_JOINED_SUB_CLASS[36m.[39mID [35m== [39mKEYED_SUPER_CLASS[36m.[39mCODE[36m;
[39m   ║ [31m                                                          ^^^^
[39m311║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:310:59[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m310[m
[36mCharacter: [m59
═════════════════════════════════════════════════════════════════════════════════════════════
```
