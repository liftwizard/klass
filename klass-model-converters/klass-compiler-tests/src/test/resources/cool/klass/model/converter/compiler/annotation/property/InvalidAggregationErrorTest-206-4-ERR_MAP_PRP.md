```ansi
════════════════════════════════════════ [35mERR_MAP_PRP[m ════════════════════════════════════════
[31mError: Relationship in association 'IdScoreboardHasScores' joins on property 'IdScoreboard.idCount', which is not stored.[m

At (InvalidAggregationErrorTest.klass:206:5)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m204║ [35mclass [39mIdScoreboard
[39m205║ [36m{
[39m206║     [39midCount[36m: [35mLong [32mid [36m{ [35mcount[36m([32mthis[36m.[39mscores[36m) [36m}
[39m   ║ [31m    ^^^^^^^
[39m207║ [36m}
[39m215║ [35massociation [39mIdScoreboardHasScores
[39m216║ [36m{
[39m221║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:206:5[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m206[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
