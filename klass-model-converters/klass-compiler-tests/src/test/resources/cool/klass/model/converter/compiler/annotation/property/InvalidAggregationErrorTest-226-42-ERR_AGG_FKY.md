```ansi
════════════════════════════════════════ [35mERR_AGG_FKY[m ════════════════════════════════════════
[31mError: Aggregations on reference properties require simple joins, but association end 'Tally.laterMarks' is not joined by foreign key equality.[m

At (InvalidAggregationErrorTest.klass:226:43)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m223║ [35mclass [39mTally
[39m   ║ [31m      [38;5;8m-----
[39m224║ [36m{
[39m226║     [39mnumberOfLaterMarks[36m: [35mLong [36m{ [35mcount[36m([32mthis[36m.[39mlaterMarks[36m) [36m}
[39m   ║ [31m                               ^^^^^      [38;5;8m----------
[39m227║ [36m}
[39m235║ [35massociation [39mTallyHasLaterMarks
[39m236║ [36m{
[39m237║     [39mtally[36m: [39mTally[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m           [38;5;8m-----
[39m238║     [39mlaterMarks[36m: [39mMark[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    [38;5;8m----------
[39m240║     [35mrelationship [32mthis[36m.[39mid [35m< [39mMark[36m.[39mtallyId
[39m   ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^
[39m241║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:226:43[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m226[m
[36mCharacter: [m43
═════════════════════════════════════════════════════════════════════════════════════════════
```
