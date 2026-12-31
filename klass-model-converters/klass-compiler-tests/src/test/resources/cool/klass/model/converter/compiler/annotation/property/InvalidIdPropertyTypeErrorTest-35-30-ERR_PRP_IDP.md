```ansi
════════════════════════════════════════ [35mERR_PRP_IDP[m ════════════════════════════════════════
[31mError: Primitive properties with type Instant may not be auto-generated ids. Only types [Integer, Long, String] may be id properties.[m

At (InvalidIdPropertyTypeErrorTest.klass:35:31)

[39m 1║ [35mpackage [39mexample
[39m33║ [35mclass [39mInstantId
[39m34║ [36m{
[39m35║     [39minstantId       [36m: [35mInstant [32mid[36m;
[39m  ║ [31m                              ^^
[39m36║ [36m}
[m
[36mLocation:  [mInvalidIdPropertyTypeErrorTest.klass:35:31[m
[36mFile:      [mInvalidIdPropertyTypeErrorTest.klass[m
[36mLine:      [m35[m
[36mCharacter: [m31
═════════════════════════════════════════════════════════════════════════════════════════════
```
