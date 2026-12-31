```ansi
════════════════════════════════════════ [35mERR_AGG_PRI[m ════════════════════════════════════════
[31mError: Aggregate property 'PrivateQuestion.numberOfVotes' may not have modifier 'private'.[m

At (InvalidAggregationErrorTest.klass:108:25)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m105║ [35mclass [39mPrivateQuestion
[39m106║ [36m{
[39m108║     [39mnumberOfVotes[36m: [35mLong [32mprivate [36m{ [35mcount[36m([32mthis[36m.[39mvotes[36m) [36m}
[39m   ║ [31m                        ^^^^^^^ ^^^^^^^^^^^^^^^^^^^^^
[39m109║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:108:25[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m108[m
[36mCharacter: [m25
═════════════════════════════════════════════════════════════════════════════════════════════
```
