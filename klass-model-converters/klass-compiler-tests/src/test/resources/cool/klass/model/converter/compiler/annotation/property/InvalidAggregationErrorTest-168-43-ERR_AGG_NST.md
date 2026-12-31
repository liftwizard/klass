```ansi
════════════════════════════════════════ [35mERR_AGG_NST[m ════════════════════════════════════════
[31mError: Aggregation 'sum' reads property 'TeamOK.numberOfPlayers', but that property is an aggregate. Aggregations of aggregate properties are not supported yet.[m

At (InvalidAggregationErrorTest.klass:168:44)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m  8║ [35mclass [39mTeamOK
[39m  9║     [35mimplements [39mPlayerCountedOK
[39m 10║ [36m{
[39m 13║     [39mnumberOfPlayers[36m: [35mLong [36m{ [35mcount[36m([32mthis[36m.[39mplayers[36m) [36m}
[39m   ║ [31m    [38;5;8m---------------       [31m^^^^^^^^^^^^^^^^^^^^^^^
[39m 14║ [36m}
[39m165║ [35mclass [39mLeague
[39m166║ [36m{
[39m168║     [39mnumberOfPlayers[36m: [35mLong [36m{ [35msum[36m([32mthis[36m.[39mteams[36m.[39mnumberOfPlayers[36m) [36m}
[39m   ║ [31m                            ^^^            [38;5;8m---------------
[39m169║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:168:44[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m168[m
[36mCharacter: [m44
═════════════════════════════════════════════════════════════════════════════════════════════
```
