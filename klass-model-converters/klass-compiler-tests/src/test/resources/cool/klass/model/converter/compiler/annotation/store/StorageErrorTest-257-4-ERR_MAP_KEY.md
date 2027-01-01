```ansi
════════════════════════════════════════ [35mERR_MAP_KEY[m ════════════════════════════════════════
[31mError: Property 'MismatchedColumns.second' is a key but column 'MISMATCHED_COLUMNS.SECOND' is not part of the key of its table: [MISMATCHED_COLUMNS.FIRST, MISMATCHED_COLUMNS.OPTIONAL_KEY, MISMATCHED_COLUMNS.REPEATED_KEY].[m

At (StorageErrorTest.klass:257:5)

[39m  1║ [35mpackage [39mexample
[39m254║ [35mclass [39mMismatchedColumns
[39m255║ [36m{
[39m257║     [39msecond[36m: [35mString [32mkey[36m;
[39m   ║ [31m    ^^^^^^
[39m259║ [36m}
[39m261║ [35mtable [39mMISMATCHED_COLUMNS
[39m262║ [36m{
[39m263║     [39mFIRST[36m: [35mString [32mkey[36m;
[39m   ║ [31m    ^^^^^
[39m264║     [39mSECOND[36m: [35mString[36m;
[39m266║     [39mOPTIONAL_KEY[36m: [35mLong[36m? [32mkey[36m;
[39m   ║ [31m    ^^^^^^^^^^^^
[39m267║     [39mREPEATED_KEY[36m: [35mLong [32mkey [32mkey[36m;
[39m   ║ [31m    ^^^^^^^^^^^^
[39m269║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:257:5[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m257[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
