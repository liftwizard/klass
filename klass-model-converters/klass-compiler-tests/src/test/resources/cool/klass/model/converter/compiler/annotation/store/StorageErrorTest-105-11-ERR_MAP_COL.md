```ansi
════════════════════════════════════════ [35mERR_MAP_COL[m ════════════════════════════════════════
[31mError: Properties [SharedColumn.first, SharedColumn.second] are stored in the same column 'SHARED_COLUMN.VALUE'.[m

At (StorageErrorTest.klass:105:12)

[39m  1║ [35mpackage [39mexample
[39m 90║ [35mclass [39mSharedColumn
[39m 91║ [36m{
[39m 93║     [39mfirst[36m: [35mString[36m;
[39m 94║     [39msecond[36m: [35mString[36m;
[39m 95║ [36m}
[39m 97║ [35mtable [39mSHARED_COLUMN
[39m   ║ [31m      [38;5;8m-------------
[39m 98║ [36m{
[39m100║     [39mVALUE[36m: [35mString[36m;
[39m   ║ [31m    [38;5;8m-----
[39m101║ [36m}
[39m103║ [35mmap [35mclass [39mSharedColumn [35mto [39mSHARED_COLUMN
[39m   ║ [31m                          [38;5;8m-------------
[39m104║ [36m{
[39m105║     [39mfirst[36m: [39mVALUE[36m;
[39m   ║ [31m           ^^^^^
[39m106║     [39msecond[36m: [39mVALUE[36m;
[39m   ║ [31m            ^^^^^
[39m107║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:105:12[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m105[m
[36mCharacter: [m12
═════════════════════════════════════════════════════════════════════════════════════════════
```
