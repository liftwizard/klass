```ansi
════════════════════════════════════════ [35mERR_AGG_TYP[m ════════════════════════════════════════
[31mError: Aggregation 'count' produces a number, so property 'Scoreboard.countAsEnumeration' must have type Integer or Long, but its type is Grade.[m

At (InvalidAggregationErrorTest.klass:143:25)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m128║ [35mclass [39mScoreboard
[39m129║ [36m{
[39m143║     [39mcountAsEnumeration[36m: [39mGrade [36m{ [35mcount[36m([32mthis[36m.[39mscores[36m) [36m}
[39m   ║ [31m                        ^^^^^   ^^^^^
[39m145║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:143:25[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m143[m
[36mCharacter: [m25
═════════════════════════════════════════════════════════════════════════════════════════════
```
