```ansi
════════════════════════════════════════ [35mERR_REL_INF[m ════════════════════════════════════════
[33mWarning: Relationship in association 'AnswerReviewHasSummary' is inferred and can be removed.[m

At (InferredRelationshipMissingForeignKeyErrorTest.klass:71:18)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39massociation
[39m66║ [35massociation [39mAnswerReviewHasSummary
[39m67║ [36m{
[39m68║     [39mreview[36m: [39mAnswerReview[36m[[34m0[36m..[34m1[36m][36m;
[39m69║     [39msummary[36m: [39mAnswerSummary[36m[[34m1[36m..[34m1[36m] [32mowned[36m;
[39m71║     [35mrelationship [32mthis[36m.[39manswerSummaryId [35m== [39mAnswerSummary[36m.[39mid
[39m  ║ [33m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m72║ [36m}
[m
[36mLocation:  [mInferredRelationshipMissingForeignKeyErrorTest.klass:71:18[m
[36mFile:      [mInferredRelationshipMissingForeignKeyErrorTest.klass[m
[36mLine:      [m71[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
