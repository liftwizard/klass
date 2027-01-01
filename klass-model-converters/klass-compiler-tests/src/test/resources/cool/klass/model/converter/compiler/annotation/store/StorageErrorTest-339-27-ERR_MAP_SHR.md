```ansi
════════════════════════════════════════ [35mERR_MAP_SHR[m ════════════════════════════════════════
[31mError: Table 'SHARED_LINK' stores the links of another association, so it can't also store the links of association 'SecondLinks'.[m

At (StorageErrorTest.klass:339:28)

[39m  1║ [35mpackage [39mexample
[39m319║ [35massociation [39mSecondLinks
[39m320║ [36m{
[39m323║ [36m}
[39m325║ [35mtable [39mSHARED_LINK
[39m   ║ [31m      [38;5;8m-----------
[39m326║ [36m{
[39m329║ [36m}
[39m337║ [35mmap [35massociation [39mSecondLinks
[39m338║ [36m{
[39m339║     [35mjoin [39mJOIN_SOURCE[36m.[39mID [35m== [39mSHARED_LINK[36m.[39mSOURCE_ID[36m;
[39m   ║ [31m                           ^^^^^^^^^^^
[39m341║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:339:28[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m339[m
[36mCharacter: [m28
═════════════════════════════════════════════════════════════════════════════════════════════
```
