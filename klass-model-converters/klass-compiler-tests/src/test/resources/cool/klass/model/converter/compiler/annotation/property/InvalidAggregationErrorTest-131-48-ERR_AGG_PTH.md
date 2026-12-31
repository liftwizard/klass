```ansi
════════════════════════════════════════ [35mERR_AGG_PTH[m ════════════════════════════════════════
[31mError: Aggregation 'count' takes a reference property, like 'Scoreboard.scores', not a data type property of it. Remove '.points', as in 'count(this.scores)'.[m

At (InvalidAggregationErrorTest.klass:131:49)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m128║ [35mclass [39mScoreboard
[39m129║ [36m{
[39m131║     [39mcountWithProperty[36m: [35mLong [36m{ [35mcount[36m([32mthis[36m.[39mscores[36m.[39mpoints[36m) [36m}
[39m   ║ [31m                              ^^^^^             ^^^^^^
[39m145║ [36m}
[39m147║ [35mclass [39mScore
[39m148║ [36m{
[39m151║     [39mpoints[36m: [35mLong[36m;
[39m   ║ [31m    [38;5;8m------
[39m157║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:131:49[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m131[m
[36mCharacter: [m49
═════════════════════════════════════════════════════════════════════════════════════════════
```
