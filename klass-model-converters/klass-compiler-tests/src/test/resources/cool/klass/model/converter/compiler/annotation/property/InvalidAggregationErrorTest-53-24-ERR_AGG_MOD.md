```ansi
════════════════════════════════════════ [35mERR_AGG_MOD[m ════════════════════════════════════════
[31mError: Aggregate property 'Question.markedDerived' may not have modifier 'derived'. The database computes its value, and 'derived' marks a property computed in application code.[m

At (InvalidAggregationErrorTest.klass:53:25)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m50║ [35mclass [39mQuestion
[39m51║ [36m{
[39m53║     [39mmarkedDerived[36m: [35mLong [32mderived [36m{ [35mcount[36m([32mthis[36m.[39mvotes[36m) [36m}
[39m  ║ [31m                        ^^^^^^^ ^^^^^^^^^^^^^^^^^^^^^
[39m55║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:53:25[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m53[m
[36mCharacter: [m25
═════════════════════════════════════════════════════════════════════════════════════════════
```
