```ansi
════════════════════════════════════════ [35mERR_COL_DUP[m ════════════════════════════════════════
[31mError: Duplicate column 'badTableName.DUPLICATE_COLUMN'.[m

At (StorageErrorTest.klass:39:5)

[39m 1║ [35mpackage [39mexample
[39m35║ [35mtable [39mbadTableName
[39m36║ [36m{
[39m39║     [39mDUPLICATE_COLUMN[36m: [35mString[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^
[39m40║     [39mDUPLICATE_COLUMN[36m: [35mInteger[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^
[39m41║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:39:5[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m39[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
