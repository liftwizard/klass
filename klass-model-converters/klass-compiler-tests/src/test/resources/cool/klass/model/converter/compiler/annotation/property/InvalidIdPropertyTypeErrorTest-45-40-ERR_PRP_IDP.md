```ansi
════════════════════════════════════════ [35mERR_PRP_IDP[m ════════════════════════════════════════
[31mError: Primitive properties with type TemporalInstant may not be auto-generated ids. Only types [Integer, Long, String] may be id properties.[m

At (InvalidIdPropertyTypeErrorTest.klass:45:41)

[39m 1║ [35mpackage [39mexample
[39m43║ [35mclass [39mTemporalInstantId
[39m44║ [36m{
[39m45║     [39mtemporalInstantId[36m: [35mTemporalInstant[36m? [32mid[36m;
[39m  ║ [31m                                        ^^
[39m46║ [36m}
[m
[36mLocation:  [mInvalidIdPropertyTypeErrorTest.klass:45:41[m
[36mFile:      [mInvalidIdPropertyTypeErrorTest.klass[m
[36mLine:      [m45[m
[36mCharacter: [m41
═════════════════════════════════════════════════════════════════════════════════════════════
```
