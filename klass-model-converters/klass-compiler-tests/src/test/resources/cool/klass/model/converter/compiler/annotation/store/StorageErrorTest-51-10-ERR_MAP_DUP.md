```ansi
════════════════════════════════════════ [35mERR_MAP_DUP[m ════════════════════════════════════════
[31mError: Duplicate mapping of class 'Parent'.[m

At (StorageErrorTest.klass:51:11)

[39m 1║ [35mpackage [39mexample
[39m51║ [35mmap [35mclass [39mParent [35mto [39mPARENT
[39m  ║ [31m          ^^^^^^
[39m52║ [36m{
[39m54║ [36m}
[39m56║ [35mmap [35mclass [39mParent [35mto [39mPARENT
[39m  ║ [31m          ^^^^^^
[39m57║ [36m{
[39m58║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:51:11[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m51[m
[36mCharacter: [m11
═════════════════════════════════════════════════════════════════════════════════════════════
```
