```ansi
════════════════════════════════════════ [35mERR_AGG_VLD[m ════════════════════════════════════════
[31mError: Aggregate property 'ModifiedScoreboard.minLengthName' may not have validation 'minLength'. The database computes its value, so there is no input to validate.[m

At (InvalidAggregationErrorTest.klass:186:28)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m182║ [35mclass [39mModifiedScoreboard
[39m183║ [36m{
[39m186║     [39mminLengthName[36m: [35mString[36m? [32mminLength[36m([34m1[36m) [36m{ [35mmax[36m([32mthis[36m.[39mscores[36m.[39mname[36m) [36m}
[39m   ║ [31m                           ^^^^^^^^^^^^ ^^^^^^^^^^^^^^^^^^^^^^^^^
[39m187║ [36m}
[m
[36mLocation:  [mInvalidAggregationErrorTest.klass:186:28[m
[36mFile:      [mInvalidAggregationErrorTest.klass[m
[36mLine:      [m186[m
[36mCharacter: [m28
═════════════════════════════════════════════════════════════════════════════════════════════
```
