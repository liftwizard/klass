```ansi
════════════════════════════════════════ [35mERR_TYP_MEM[m ════════════════════════════════════════
[31mError: Cannot find member 'QuestionDetail.questionId'.[m

At (InferredRelationshipMissingForeignKeyErrorTest.klass:24:1)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39massociation
[39m24║ [35massociation [39mQuestionHasDetail
[39m  ║ [31m            [32m^^^^^^^^^^^^^^^^^
[39m25║ [36m{
[39m26║     [39mquestion[36m: [39mQuestion[36m[[34m1[36m..[34m1[36m][36m;
[39m27║     [39mdetail[36m: [39mQuestionDetail[36m[[34m1[36m..[34m1[36m] [32mowned[36m;
[39m +║     [35mrelationship [32mthis[36m.[39mid [35m== [39mQuestionDetail[36m.[39mquestionId
[39m  ║ [31m                                           ++++++++++
[39m28║ [36m}
[m
[36mLocation:  [mInferredRelationshipMissingForeignKeyErrorTest.klass:24:1[m
[36mFile:      [mInferredRelationshipMissingForeignKeyErrorTest.klass[m
[36mLine:      [m24[m
[36mCharacter: [m1
═════════════════════════════════════════════════════════════════════════════════════════════
```
