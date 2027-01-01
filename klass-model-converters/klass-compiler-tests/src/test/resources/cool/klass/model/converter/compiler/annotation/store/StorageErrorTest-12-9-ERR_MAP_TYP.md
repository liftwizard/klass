```ansi
════════════════════════════════════════ [35mERR_MAP_TYP[m ════════════════════════════════════════
[31mError: Property 'Child.age' has type 'Integer' but column 'CHILD.YEARS' has type 'String'.[m

At (StorageErrorTest.klass:12:10)

[39m 1║ [35mpackage [39mexample
[39m 9║ [35mclass [39mChild
[39m10║ [36m{
[39m12║     [39mage[36m: [35mInteger[36m;
[39m  ║ [31m    [38;5;8m---  [31m^^^^^^^
[39m13║ [36m}
[39m60║ [35mtable [39mCHILD
[39m61║ [36m{
[39m63║     [39mYEARS[36m: [35mString[36m;
[39m  ║ [31m    [38;5;8m-----  [31m^^^^^^
[39m65║ [36m}
[39m67║ [35mmap [35mclass [39mChild [35mto [39mCHILD
[39m68║ [36m{
[39m72║     [39mage[36m: [39mYEARS[36m;
[39m  ║ [31m    [38;5;8m---  -----
[39m74║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:12:10[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m12[m
[36mCharacter: [m10
═════════════════════════════════════════════════════════════════════════════════════════════
```
