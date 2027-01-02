```ansi
════════════════════════════════════════ [35mERR_AGG_ARG[m ════════════════════════════════════════
[31mError: Aggregation 'sum' needs a number, one of [Integer, Long, Double, Float], but property 'Score.label' has type String.[m

At (InvalidAggregationErrorTest.klass:135:43)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m128║ [35mclass [39mScoreboard
[39m129║ [36m{
[39m135║     [39msumOfString[36m: [35mString [36m{ [35msum[36m([32mthis[36m.[39mscores[36m.[39mlabel[36m) [36m}
[39m   ║ [31m                          ^^^             [38;5;8m-----
[39m145║ [36m}
[39m147║ [35mclass [39mScore
[39m148║ [36m{
[39m152║     [39mlabel[36m: [35mString[36m;
[39m   ║ [31m    [38;5;8m-----  [31m^^^^^^
[39m157║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:135:43[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m135[m
[36mCharacter: [m43
═════════════════════════════════════════════════════════════════════════════════════════════
```
