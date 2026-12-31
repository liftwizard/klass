```ansi
════════════════════════════════════════ [35mERR_AGG_ABS[m ════════════════════════════════════════
[31mError: Aggregate property 'AbstractQuestion.numberOfVotes' may not be declared on an abstract class. Declare it on each concrete subclass instead.[m

At (InvalidAggregationErrorTest.klass:91:25)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m88║ [35mclass [39mAbstractQuestion [35mabstract
[39m  ║ [31m                       ^^^^^^^^
[39m89║ [36m{
[39m91║     [39mnumberOfVotes[36m: [35mLong [36m{ [35mcount[36m([32mthis[36m.[39mvotes[36m) [36m}
[39m  ║ [31m                        ^^^^^^^^^^^^^^^^^^^^^
[39m92║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:91:25[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m91[m
[36mCharacter: [m25
═════════════════════════════════════════════════════════════════════════════════════════════
```
