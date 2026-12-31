```ansi
════════════════════════════════════════ [35mERR_AGG_TNS[m ════════════════════════════════════════
[31mError: Aggregate property 'TransientQuestion.numberOfVotes' may not be declared on a transient class, which has no table for the database to compute it from.[m

At (InvalidAggregationErrorTest.klass:73:25)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m69║ [35mclass [39mTransientQuestion
[39m70║     [32mtransient
[39m  ║ [31m    ^^^^^^^^^
[39m71║ [36m{
[39m73║     [39mnumberOfVotes[36m: [35mLong [36m{ [35mcount[36m([32mthis[36m.[39mvotes[36m) [36m}
[39m  ║ [31m                        ^^^^^^^^^^^^^^^^^^^^^
[39m74║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:73:25[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m73[m
[36mCharacter: [m25
═════════════════════════════════════════════════════════════════════════════════════════════
```
