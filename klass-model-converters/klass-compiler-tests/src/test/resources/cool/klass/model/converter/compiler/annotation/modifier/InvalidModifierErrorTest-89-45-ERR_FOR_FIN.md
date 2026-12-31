```ansi
════════════════════════════════════════ [35mERR_FOR_FIN[m ════════════════════════════════════════
[31mError: Association end 'CompoundAnswer.compoundQuestion' is final but foreign keys [CompoundAnswer.questionFirstId, CompoundAnswer.questionSecondId] are not final. The properties must match.[m

At (InvalidModifierErrorTest.klass:89:46)

[39m 1║ [35mpackage [39mtest
[39m79║ [35mclass [39mCompoundAnswer
[39m  ║ [31m      [38;5;8m--------------
[39m80║ [36m{
[39m82║     [39mquestionFirstId[36m: [35mLong [32mprivate[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^
[39m83║     [39mquestionSecondId[36m: [35mLong [32mprivate[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^
[39m84║ [36m}
[39m86║ [35massociation [39mCompoundQuestionHasAnswers
[39m87║ [36m{
[39m88║     [39mcompoundAnswers[36m: [39mCompoundAnswer[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m                     [38;5;8m--------------
[39m89║     [39mcompoundQuestion[36m: [39mCompoundQuestion[36m[[34m1[36m..[34m1[36m] [32mfinal[36m;
[39m  ║ [31m                                             ^^^^^
[39m91║     [35mrelationship [32mthis[36m.[39mquestionFirstId [35m== [39mCompoundQuestion[36m.[39mfirstId
[39m  ║ [31m                      [38;5;8m---------------
[39m92║             [35m&& [32mthis[36m.[39mquestionSecondId [35m== [39mCompoundQuestion[36m.[39msecondId
[39m  ║ [31m                    [38;5;8m----------------
[39m93║ [36m}
[m
[36mLocation:  [mInvalidModifierErrorTest.klass:89:46[m
[36mFile:      [mInvalidModifierErrorTest.klass[m
[36mLine:      [m89[m
[36mCharacter: [m46
═════════════════════════════════════════════════════════════════════════════════════════════
```
