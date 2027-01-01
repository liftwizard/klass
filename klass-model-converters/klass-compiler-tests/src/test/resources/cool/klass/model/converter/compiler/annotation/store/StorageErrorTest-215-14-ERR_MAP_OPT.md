```ansi
════════════════════════════════════════ [35mERR_MAP_OPT[m ════════════════════════════════════════
[31mError: Property 'MismatchedColumns.required' is required but 'MISMATCHED_COLUMNS.REQUIRED' is optional.[m

At (StorageErrorTest.klass:215:15)

[39m  1║ [35mpackage [39mexample
[39m211║ [35mclass [39mMismatchedColumns
[39m212║ [36m{
[39m215║     [39mrequired[36m: [35mString[36m;
[39m   ║ [31m              ^^^^^^
[39m216║ [36m}
[39m218║ [35mtable [39mMISMATCHED_COLUMNS
[39m219║ [36m{
[39m222║     [39mREQUIRED[36m: [35mString[36m?[36m;
[39m   ║ [31m                    ^
[39m226║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:215:15[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m215[m
[36mCharacter: [m15
═════════════════════════════════════════════════════════════════════════════════════════════
```
