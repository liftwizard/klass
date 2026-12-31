```ansi
════════════════════════════════════════ [35mERR_AGG_TYP[m ════════════════════════════════════════
[31mError: Aggregation 'sum' of 'Score.bonus', which has type Integer, produces a Long, so property 'Scoreboard.sumOfInteger' must have type Long, but its type is Integer.[m

At (InvalidAggregationErrorTest.klass:139:19)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m128║ [35mclass [39mScoreboard
[39m129║ [36m{
[39m139║     [39msumOfInteger[36m: [35mInteger [36m{ [35msum[36m([32mthis[36m.[39mscores[36m.[39mbonus[36m) [36m}
[39m   ║ [31m                  ^^^^^^^   [38;5;8m---             -----
[39m145║ [36m}
[39m147║ [35mclass [39mScore
[39m148║ [36m{
[39m156║     [39mbonus[36m: [35mInteger[36m;
[39m   ║ [31m    [38;5;8m-----  [31m^^^^^^^
[39m157║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:139:19[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m139[m
[36mCharacter: [m19
═════════════════════════════════════════════════════════════════════════════════════════════
```
