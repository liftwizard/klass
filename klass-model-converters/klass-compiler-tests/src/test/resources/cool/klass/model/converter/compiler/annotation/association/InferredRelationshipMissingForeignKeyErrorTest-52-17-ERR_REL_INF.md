```ansi
════════════════════════════════════════ [35mERR_REL_INF[m ════════════════════════════════════════
[33mWarning: Relationship in association 'QuestionHasSummary' is inferred and can be removed.[m

At (InferredRelationshipMissingForeignKeyErrorTest.klass:52:18)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39massociation
[39m47║ [35massociation [39mQuestionHasSummary
[39m48║ [36m{
[39m49║     [39mquestion[36m: [39mQuestion[36m[[34m1[36m..[34m1[36m][36m;
[39m50║     [39msummary[36m: [39mQuestionSummary[36m[[34m1[36m..[34m1[36m] [32mowned[36m;
[39m52║     [35mrelationship [32mthis[36m.[39mid [35m== [39mQuestionSummary[36m.[39mquestionId
[39m  ║ [33m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m53║ [36m}
[m
[36mLocation:  [mInferredRelationshipMissingForeignKeyErrorTest.klass:52:18[m
[36mFile:      [mInferredRelationshipMissingForeignKeyErrorTest.klass[m
[36mLine:      [m52[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
