```ansi
════════════════════════════════════════ [35mERR_PRP_IDP[m ════════════════════════════════════════
[31mError: Primitive properties with type Float may not be auto-generated ids. Only types [Integer, Long, String] may be id properties.[m

At (InvalidIdPropertyTypeErrorTest.klass:25:29)

[39m 1║ [35mpackage [39mexample
[39m23║ [35mclass [39mFloatId
[39m24║ [36m{
[39m25║     [39mfloatId         [36m: [35mFloat [32mid[36m;
[39m  ║ [31m                            ^^
[39m26║ [36m}
[m
[36mLocation:  [mInvalidIdPropertyTypeErrorTest.klass:25:29[m
[36mFile:      [mInvalidIdPropertyTypeErrorTest.klass[m
[36mLine:      [m25[m
[36mCharacter: [m29
═════════════════════════════════════════════════════════════════════════════════════════════
```
