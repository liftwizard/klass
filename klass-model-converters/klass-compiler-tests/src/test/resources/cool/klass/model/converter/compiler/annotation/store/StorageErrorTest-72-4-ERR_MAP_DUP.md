```ansi
════════════════════════════════════════ [35mERR_MAP_DUP[m ════════════════════════════════════════
[31mError: Duplicate mapping of property 'Child.age'.[m

At (StorageErrorTest.klass:72:5)

[39m 1║ [35mpackage [39mexample
[39m67║ [35mmap [35mclass [39mChild [35mto [39mCHILD
[39m68║ [36m{
[39m72║     [39mage[36m: [39mYEARS[36m;
[39m  ║ [31m    ^^^
[39m73║     [39mage[36m: [39mKEY[36m;
[39m  ║ [31m    ^^^
[39m74║ [36m}
[m
[36mLocation:  [mStorageErrorTest.klass:72:5[m
[36mFile:      [mStorageErrorTest.klass[m
[36mLine:      [m72[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
