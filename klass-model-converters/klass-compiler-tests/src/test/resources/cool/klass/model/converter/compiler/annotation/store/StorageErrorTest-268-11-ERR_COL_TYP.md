```ansi
════════════════════════════════════════ [35mERR_COL_TYP[m ════════════════════════════════════════
[31mError: Column 'MISMATCHED_COLUMNS.RANGE' has type 'TemporalRange', which no column can store.[m

At (StorageErrorTest.klass:268:12)

[39m  1║ [35mpackage [39mexample
[39m261║ [35mtable [39mMISMATCHED_COLUMNS
[39m262║ [36m{
[39m268║     [39mRANGE[36m: [35mTemporalRange[36m?[36m;
[39m   ║ [31m           ^^^^^^^^^^^^^
[39m269║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:268:12[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m268[m
[36mCharacter: [m12
═════════════════════════════════════════════════════════════════════════════════════════════
```
