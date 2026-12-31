```ansi
════════════════════════════════════════ [35mERR_AGG_PTH[m ════════════════════════════════════════
[31mError: Aggregation 'sum' takes a primitive property of a reference property, like 'Scoreboard.scores.<property>'. Name it, as in 'sum(this.scores.<property>)'.[m

At (InvalidAggregationErrorTest.klass:132:41)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m128║ [35mclass [39mScoreboard
[39m   ║ [31m      [38;5;8m----------
[39m129║ [36m{
[39m132║     [39msumWithoutProperty[36m: [35mLong [36m{ [35msum[36m([32mthis[36m.[39mscores[36m) [36m}
[39m   ║ [31m                               ^^^      ^^^^^^
[39m145║ [36m}
[39m159║ [35massociation [39mScoreboardHasScores
[39m160║ [36m{
[39m161║     [39mscoreboard[36m: [39mScoreboard[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                [38;5;8m----------
[39m162║     [39mscores[36m: [39mScore[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    [38;5;8m------
[39m163║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:132:41[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m132[m
[36mCharacter: [m41
═════════════════════════════════════════════════════════════════════════════════════════════
```
