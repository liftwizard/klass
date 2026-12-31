```ansi
════════════════════════════════════════ [35mERR_DUP_PRP[m ════════════════════════════════════════
[31mError: Duplicate member: 'TemporalQuestion.createdOn'.[m

At (InferredAuditPropertyDuplicateNameErrorTest.klass:14:5)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39maudit
[39m 8║ [35mclass [39mTemporalQuestion
[39m 9║     [32msystemTemporal
[39m10║     [32mversioned
[39m11║     [32maudited
[39m  ║ [31m    [32m^^^^^^^
[39m12║ [36m{
[39m14║     [39mcreatedOn[36m: [35mString[36m;
[39m  ║ [31m    ^^^^^^^^^
[39m +║     [39mcreatedOn[36m: [35mInstant [32mcreatedOn [32mfinal[36m;
[39m  ║ [31m    +++++++++
[39m15║ [36m}
[m
[36mLocation:  [mInferredAuditPropertyDuplicateNameErrorTest.klass:14:5[m
[36mFile:      [mInferredAuditPropertyDuplicateNameErrorTest.klass[m
[36mLine:      [m14[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
