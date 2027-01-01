```ansi
════════════════════════════════════════ [35mERR_MAP_PRP[m ════════════════════════════════════════
[31mError: Property 'DerivedColumn.derivedValue' is not stored in table 'DERIVED_COLUMN'.[m

At (StorageErrorTest.klass:349:5)

[39m  1║ [35mpackage [39mexample
[39m341║ [35mclass [39mDerivedColumn
[39m   ║ [31m      [38;5;8m-------------
[39m342║ [36m{
[39m344║     [39mderivedValue[36m: [35mLong [32mderived[36m;
[39m   ║ [31m    [38;5;8m------------
[39m345║ [36m}
[39m347║ [35mmap [35mclass [39mDerivedColumn [35mto [39mDERIVED_COLUMN
[39m   ║ [31m          [38;5;8m-------------
[39m348║ [36m{
[39m349║     [39mderivedValue[36m: [39mID[36m;
[39m   ║ [31m    ^^^^^^^^^^^^
[39m350║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:349:5[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m349[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
