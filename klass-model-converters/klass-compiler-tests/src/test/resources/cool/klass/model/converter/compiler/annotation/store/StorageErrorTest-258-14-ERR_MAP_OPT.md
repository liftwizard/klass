```ansi
════════════════════════════════════════ [35mERR_MAP_OPT[m ════════════════════════════════════════
[31mError: Property 'MismatchedColumns.required' is required but 'MISMATCHED_COLUMNS.REQUIRED' is optional.[m

At (StorageErrorTest.klass:258:15)

[39m  1║ [35mpackage [39mexample
[39m254║ [35mclass [39mMismatchedColumns
[39m255║ [36m{
[39m258║     [39mrequired[36m: [35mString[36m;
[39m   ║ [31m              ^^^^^^
[39m259║ [36m}
[39m261║ [35mtable [39mMISMATCHED_COLUMNS
[39m262║ [36m{
[39m265║     [39mREQUIRED[36m: [35mString[36m?[36m;
[39m   ║ [31m                    ^
[39m269║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:258:15[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m258[m
[36mCharacter: [m15
═════════════════════════════════════════════════════════════════════════════════════════════
```
