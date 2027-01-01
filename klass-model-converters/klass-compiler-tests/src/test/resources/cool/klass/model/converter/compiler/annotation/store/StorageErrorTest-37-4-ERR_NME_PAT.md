```ansi
════════════════════════════════════════ [35mERR_NME_PAT[m ════════════════════════════════════════
[31mError: Name must match pattern ^[A-Z][A-Z0-9]*(_[A-Z0-9]+)*$ but was 'badColumnName'.[m

At (StorageErrorTest.klass:37:5)

[39m 1║ [35mpackage [39mexample
[39m35║ [35mtable [39mbadTableName
[39m36║ [36m{
[39m37║     [39mbadColumnName[36m: [35mString[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^
[39m41║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:37:5[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m37[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
