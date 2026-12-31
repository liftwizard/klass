```ansi
════════════════════════════════════════ [35mERR_AGG_DRV[m ════════════════════════════════════════
[31mError: Aggregation 'sum' reads property 'Score.doubledPoints' in the database, but that property is derived, so application code computes it and the database never stores it.[m

At (InvalidAggregationAcrossFilesErrorTest.klass:6:43)

[39m1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m3║ [35mclass [39mScoreboard
[39m4║ [36m{
[39m6║     [39mdoubledPoints[36m: [35mLong [36m{ [35msum[36m([32mthis[36m.[39mscores[36m.[39mdoubledPoints[36m) [36m}
[39m ║ [31m                          ^^^             [38;5;8m-------------
[39m7║ [36m}
[m
And at (InvalidAggregationAcrossFilesErrorTestOther.klass:7:25)

[39m1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m3║ [35mclass [39mScore
[39m4║ [36m{
[39m7║     [39mdoubledPoints[36m: [35mLong [32mderived[36m;
[39m ║ [31m    [38;5;8m-------------       [31m^^^^^^^
[39m8║ [36m}
[m
[36mLocation:  [mInvalidAggregationAcrossFilesErrorTest.klass:6:43[m
[36mFile:      [mInvalidAggregationAcrossFilesErrorTest.klass[m
[36mLine:      [m6[m
[36mCharacter: [m43
═════════════════════════════════════════════════════════════════════════════════════════════
```
