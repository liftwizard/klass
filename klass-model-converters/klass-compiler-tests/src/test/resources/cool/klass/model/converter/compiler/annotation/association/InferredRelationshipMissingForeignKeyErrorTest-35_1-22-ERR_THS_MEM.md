```ansi
════════════════════════════════════════ [35mERR_THS_MEM[m ════════════════════════════════════════
[31mError: Cannot find member 'AnswerNote.answerId'.[m

At (InferredRelationshipMissingForeignKeyErrorTest.klass:35:1)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39massociation
[39m35║ [35massociation [39mAnswerHasNote
[39m  ║ [31m            [32m^^^^^^^^^^^^^
[39m36║ [36m{
[39m37║     [39mnote[36m: [39mAnswerNote[36m[[34m0[36m..[34m1[36m] [32mowned[36m;
[39m38║     [39manswer[36m: [39mAnswer[36m[[34m0[36m..[34m1[36m][36m;
[39m +║     [35mrelationship [32mthis[36m.[39manswerId [35m== [39mAnswer[36m.[39mid
[39m  ║ [31m                      ++++++++
[39m39║ [36m}
[m
[36mLocation:  [mInferredRelationshipMissingForeignKeyErrorTest.klass:35:1[m
[36mFile:      [mInferredRelationshipMissingForeignKeyErrorTest.klass[m
[36mLine:      [m35[m
[36mCharacter: [m1
═════════════════════════════════════════════════════════════════════════════════════════════
```
