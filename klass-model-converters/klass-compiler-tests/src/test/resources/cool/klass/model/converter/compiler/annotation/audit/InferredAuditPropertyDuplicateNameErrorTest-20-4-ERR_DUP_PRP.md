```ansi
════════════════════════════════════════ [35mERR_DUP_PRP[m ════════════════════════════════════════
[31mError: Duplicate member: 'SingleMemberQuestion.createdOn'.[m

At (InferredAuditPropertyDuplicateNameErrorTest.klass:20:5)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39maudit
[39m17║ [35mclass [39mSingleMemberQuestion
[39m18║     [32maudited
[39m  ║ [31m    [32m^^^^^^^
[39m19║ [36m{
[39m20║     [39mcreatedOn[36m: [35mLong [32mkey[36m;
[39m  ║ [31m    ^^^^^^^^^
[39m +║     [39mcreatedOn[36m: [35mInstant [32mcreatedOn [32mfinal[36m;
[39m  ║ [31m    +++++++++
[39m21║ [36m}
[m
[36mLocation:  [mInferredAuditPropertyDuplicateNameErrorTest.klass:20:5[m
[36mFile:      [mInferredAuditPropertyDuplicateNameErrorTest.klass[m
[36mLine:      [m20[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
