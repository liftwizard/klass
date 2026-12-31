```ansi
════════════════════════════════════════ [35mERR_DUP_TOP[m ════════════════════════════════════════
[31mError: Duplicate top level item name: 'AmbiguousClass'.[m

At (AmbiguousTypesErrorTest.klass:12:7)

[39m 1║ [35mpackage [39mdummy
[39m12║ [35mclass [39mAmbiguousClass [36m{
[39m  ║ [31m      ^^^^^^^^^^^^^^
[39m14║ [36m}
[39m15║ [35mclass [39mAmbiguousClass [36m{
[39m  ║ [31m      ^^^^^^^^^^^^^^
[39m17║ [36m}
[m
[36mLocation:  [mAmbiguousTypesErrorTest.klass:12:7[m
[36mFile:      [mAmbiguousTypesErrorTest.klass[m
[36mLine:      [m12[m
[36mCharacter: [m7
═════════════════════════════════════════════════════════════════════════════════════════════
```
