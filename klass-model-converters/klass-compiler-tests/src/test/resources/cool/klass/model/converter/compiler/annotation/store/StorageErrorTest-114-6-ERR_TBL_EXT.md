```ansi
════════════════════════════════════════ [35mERR_TBL_EXT[m ════════════════════════════════════════
[31mError: External table 'EXTERNAL_TABLE' has no column 'NAME' for property 'ExternalTable.name'.[m

At (StorageErrorTest.klass:114:7)

[39m  1║ [35mpackage [39mexample
[39m109║ [35mclass [39mExternalTable
[39m110║ [36m{
[39m111║     [39mname[36m: [35mString [32mkey[36m;
[39m112║ [36m}
[39m114║ [35mtable [39mEXTERNAL_TABLE [32mexternal
[39m   ║ [31m      ^^^^^^^^^^^^^^
[39m115║ [36m{
[39m116║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:114:7[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m114[m
[36mCharacter: [m7
═════════════════════════════════════════════════════════════════════════════════════════════
```
