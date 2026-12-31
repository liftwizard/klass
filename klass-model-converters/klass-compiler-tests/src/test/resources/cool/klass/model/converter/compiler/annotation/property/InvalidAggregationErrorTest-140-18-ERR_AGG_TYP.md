```ansi
════════════════════════════════════════ [35mERR_AGG_TYP[m ════════════════════════════════════════
[31mError: Aggregation 'max' produces the type of the property it reads, and 'Score.points' has type Long, so property 'Scoreboard.maxWrongType' must have type Long, but its type is Integer.[m

At (InvalidAggregationErrorTest.klass:140:19)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m128║ [35mclass [39mScoreboard
[39m129║ [36m{
[39m140║     [39mmaxWrongType[36m: [35mInteger[36m? [36m{ [35mmax[36m([32mthis[36m.[39mscores[36m.[39mpoints[36m) [36m}
[39m   ║ [31m                  ^^^^^^^    [38;5;8m---             ------
[39m145║ [36m}
[39m147║ [35mclass [39mScore
[39m148║ [36m{
[39m151║     [39mpoints[36m: [35mLong[36m;
[39m   ║ [31m    [38;5;8m------  [31m^^^^
[39m157║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:140:19[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m140[m
[36mCharacter: [m19
═════════════════════════════════════════════════════════════════════════════════════════════
```
