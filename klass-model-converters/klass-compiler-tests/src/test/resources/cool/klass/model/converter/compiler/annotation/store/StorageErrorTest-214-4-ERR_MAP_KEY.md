```ansi
════════════════════════════════════════ [35mERR_MAP_KEY[m ════════════════════════════════════════
[31mError: Property 'MismatchedColumns.second' is a key but column 'MISMATCHED_COLUMNS.SECOND' is not part of the key of its table: [MISMATCHED_COLUMNS.FIRST, MISMATCHED_COLUMNS.OPTIONAL_KEY, MISMATCHED_COLUMNS.REPEATED_KEY].[m

At (StorageErrorTest.klass:214:5)

[39m  1║ [35mpackage [39mexample
[39m211║ [35mclass [39mMismatchedColumns
[39m212║ [36m{
[39m214║     [39msecond[36m: [35mString [32mkey[36m;
[39m   ║ [31m    ^^^^^^
[39m216║ [36m}
[39m218║ [35mtable [39mMISMATCHED_COLUMNS
[39m219║ [36m{
[39m220║     [39mFIRST[36m: [35mString [32mkey[36m;
[39m   ║ [31m    ^^^^^
[39m221║     [39mSECOND[36m: [35mString[36m;
[39m223║     [39mOPTIONAL_KEY[36m: [35mLong[36m? [32mkey[36m;
[39m   ║ [31m    ^^^^^^^^^^^^
[39m224║     [39mREPEATED_KEY[36m: [35mLong [32mkey [32mkey[36m;
[39m   ║ [31m    ^^^^^^^^^^^^
[39m226║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:214:5[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m214[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
