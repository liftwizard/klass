```ansi
════════════════════════════════════════ [35mERR_AGG_INT[m ════════════════════════════════════════
[31mError: Aggregate property 'Countable.numberOfVotes' may not be declared on an interface. Declare it on each implementing class instead.[m

At (InvalidAggregationErrorTest.klass:179:25)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m177║ [35minterface [39mCountable
[39m   ║ [31m^^^^^^^^^
[39m178║ [36m{
[39m179║     [39mnumberOfVotes[36m: [35mLong [36m{ [35mcount[36m([32mthis[36m.[39mvotes[36m) [36m}
[39m   ║ [31m                        ^^^^^^^^^^^^^^^^^^^^^
[39m180║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:179:25[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m179[m
[36mCharacter: [m25
═════════════════════════════════════════════════════════════════════════════════════════════
```
