```ansi
════════════════════════════════════════ [35mERR_AGG_DRV[m ════════════════════════════════════════
[31mError: Aggregation 'sum' reads property 'Score.doubledPoints' in the database, but that property is derived, so application code computes it and the database never stores it.[m

At (InvalidAggregationErrorTest.klass:134:45)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m128║ [35mclass [39mScoreboard
[39m129║ [36m{
[39m134║     [39mderivedProperty[36m: [35mLong [36m{ [35msum[36m([32mthis[36m.[39mscores[36m.[39mdoubledPoints[36m) [36m}
[39m   ║ [31m                            ^^^             [38;5;8m-------------
[39m145║ [36m}
[39m147║ [35mclass [39mScore
[39m148║ [36m{
[39m154║     [39mdoubledPoints[36m: [35mLong [32mderived[36m;
[39m   ║ [31m    [38;5;8m-------------       [31m^^^^^^^
[39m157║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:134:45[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m134[m
[36mCharacter: [m45
═════════════════════════════════════════════════════════════════════════════════════════════
```
