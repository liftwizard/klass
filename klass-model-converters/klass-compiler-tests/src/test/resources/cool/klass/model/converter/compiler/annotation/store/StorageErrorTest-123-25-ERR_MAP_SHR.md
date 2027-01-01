```ansi
════════════════════════════════════════ [35mERR_MAP_SHR[m ════════════════════════════════════════
[31mError: Table 'EXTERNAL_TABLE' stores class 'ExternalTable', so it can't also store class 'SharedTable'.[m

At (StorageErrorTest.klass:123:26)

[39m  1║ [35mpackage [39mexample
[39m109║ [35mclass [39mExternalTable
[39m110║ [36m{
[39m112║ [36m}
[39m123║ [35mmap [35mclass [39mSharedTable [35mto [39mEXTERNAL_TABLE
[39m   ║ [31m                         ^^^^^^^^^^^^^^
[39m124║ [36m{
[39m125║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:123:26[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m123[m
[36mCharacter: [m26
═════════════════════════════════════════════════════════════════════════════════════════════
```
