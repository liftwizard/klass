```ansi
════════════════════════════════════════ [35mERR_TYP_MEM[m ════════════════════════════════════════
[31mError: Cannot find member 'Answer.questionId'.[m

At (InferredRelationshipMissingForeignKeyErrorTest.klass:13:1)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39massociation
[39m13║ [35massociation [39mQuestionHasAnswers
[39m  ║ [31m            [32m^^^^^^^^^^^^^^^^^^
[39m14║ [36m{
[39m15║     [39mquestion[36m: [39mQuestion[36m[[34m1[36m..[34m1[36m][36m;
[39m16║     [39manswers[36m: [39mAnswer[36m[[34m0[36m..[34m*[36m][36m;
[39m +║     [35mrelationship [32mthis[36m.[39mid [35m== [39mAnswer[36m.[39mquestionId
[39m  ║ [31m                                   ++++++++++
[39m17║ [36m}
[m
[36mLocation:  [mInferredRelationshipMissingForeignKeyErrorTest.klass:13:1[m
[36mFile:      [mInferredRelationshipMissingForeignKeyErrorTest.klass[m
[36mLine:      [m13[m
[36mCharacter: [m1
═════════════════════════════════════════════════════════════════════════════════════════════
```
