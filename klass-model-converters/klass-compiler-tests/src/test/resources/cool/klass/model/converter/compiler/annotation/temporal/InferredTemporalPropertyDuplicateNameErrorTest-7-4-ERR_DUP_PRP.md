```ansi
════════════════════════════════════════ [35mERR_DUP_PRP[m ════════════════════════════════════════
[31mError: Duplicate member: 'Question.validTo'.[m

At (InferredTemporalPropertyDuplicateNameErrorTest.klass:7:5)

[39m1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mtemporal
[39m3║ [35mclass [39mQuestion
[39m4║     [32mvalidTemporal
[39m ║ [31m    [32m^^^^^^^^^^^^^
[39m5║ [36m{
[39m7║     [39mvalidTo[36m: [35mString[36m;
[39m ║ [31m    ^^^^^^^
[39m+║     [39mvalidTo[36m: [35mTemporalInstant[36m? [32mvalid [32mto[36m;
[39m ║ [31m    +++++++
[39m8║ [36m}
[m
[36mLocation:  [mInferredTemporalPropertyDuplicateNameErrorTest.klass:7:5[m
[36mFile:      [mInferredTemporalPropertyDuplicateNameErrorTest.klass[m
[36mLine:      [m7[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
