```ansi
════════════════════════════════════════ [35mERR_AGG_ARG[m ════════════════════════════════════════
[31mError: Aggregation 'max' needs an ordered type, one of [String, Integer, Long, Double, Float, Instant, LocalDate], but property 'Score.grade' has type Grade.[m

At (InvalidAggregationErrorTest.klass:144:48)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m128║ [35mclass [39mScoreboard
[39m129║ [36m{
[39m144║     [39mmaxOfEnumeration[36m: [39mGrade[36m? [36m{ [35mmax[36m([32mthis[36m.[39mscores[36m.[39mgrade[36m) [36m}
[39m   ║ [31m                               ^^^             [38;5;8m-----
[39m145║ [36m}
[39m147║ [35mclass [39mScore
[39m148║ [36m{
[39m155║     [39mgrade[36m: [39mGrade[36m;
[39m   ║ [31m    [38;5;8m-----  [31m^^^^^
[39m157║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:144:48[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m144[m
[36mCharacter: [m48
═════════════════════════════════════════════════════════════════════════════════════════════
```
