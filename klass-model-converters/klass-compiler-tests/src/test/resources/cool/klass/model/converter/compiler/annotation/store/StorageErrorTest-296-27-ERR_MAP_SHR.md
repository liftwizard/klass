```ansi
════════════════════════════════════════ [35mERR_MAP_SHR[m ════════════════════════════════════════
[31mError: Table 'SHARED_LINK' stores the links of another association, so it can't also store the links of association 'SecondLinks'.[m

At (StorageErrorTest.klass:296:28)

[39m  1║ [35mpackage [39mexample
[39m276║ [35massociation [39mSecondLinks
[39m277║ [36m{
[39m280║ [36m}
[39m282║ [35mtable [39mSHARED_LINK
[39m   ║ [31m      [38;5;8m-----------
[39m283║ [36m{
[39m286║ [36m}
[39m294║ [35mmap [35massociation [39mSecondLinks
[39m295║ [36m{
[39m296║     [35mjoin [39mJOIN_SOURCE[36m.[39mID [35m== [39mSHARED_LINK[36m.[39mSOURCE_ID[36m;
[39m   ║ [31m                           ^^^^^^^^^^^
[39m298║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:296:28[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m296[m
[36mCharacter: [m28
═════════════════════════════════════════════════════════════════════════════════════════════
```
