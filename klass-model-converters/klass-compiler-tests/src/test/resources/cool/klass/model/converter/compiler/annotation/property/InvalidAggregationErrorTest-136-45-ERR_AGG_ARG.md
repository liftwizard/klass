```ansi
════════════════════════════════════════ [35mERR_AGG_ARG[m ════════════════════════════════════════
[31mError: Aggregation 'max' needs an ordered type, one of [String, Integer, Long, Double, Float, Instant, LocalDate], but property 'Score.counted' has type Boolean.[m

At (InvalidAggregationErrorTest.klass:136:46)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m128║ [35mclass [39mScoreboard
[39m129║ [36m{
[39m136║     [39mmaxOfBoolean[36m: [35mBoolean[36m? [36m{ [35mmax[36m([32mthis[36m.[39mscores[36m.[39mcounted[36m) [36m}
[39m   ║ [31m                             ^^^             [38;5;8m-------
[39m145║ [36m}
[39m147║ [35mclass [39mScore
[39m148║ [36m{
[39m153║     [39mcounted[36m: [35mBoolean[36m;
[39m   ║ [31m    [38;5;8m-------  [31m^^^^^^^
[39m157║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:136:46[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m136[m
[36mCharacter: [m46
═════════════════════════════════════════════════════════════════════════════════════════════
```
