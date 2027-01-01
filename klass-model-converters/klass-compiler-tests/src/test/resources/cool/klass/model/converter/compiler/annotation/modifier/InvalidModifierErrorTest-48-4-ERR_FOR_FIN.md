```ansi
════════════════════════════════════════ [35mERR_FOR_FIN[m ════════════════════════════════════════
[31mError: Association end 'Answer2.question' is not final but foreign key 'Answer2.question2Id' is final. The two properties must match.[m

At (InvalidModifierErrorTest.klass:48:5)

[39m 1║ [35mpackage [39mtest
[39m36║ [35mclass [39mAnswer2
[39m  ║ [31m      [38;5;8m-------
[39m37║     [32msystemTemporal
[39m38║     [32mversioned
[39m39║ [36m{
[39m41║     [39mquestion2Id[36m: [35mLong [32mprivate [32mfinal[36m;
[39m  ║ [31m    [38;5;8m-----------               [31m^^^^^
[39m44║ [36m}
[39m46║ [35massociation [39mQuestionHasAnswer2
[39m47║ [36m{
[39m48║     [39mquestion               [36m: [39mQuestion2[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m    ^^^^^^^^
[39m49║     [39manswers                [36m: [39mAnswer2[36m[[34m0[36m..[34m*[36m]
[39m  ║ [31m                             [38;5;8m-------
[39m50║         [35morderBy[36m: [32mthis[36m.[39mid [35mascending[36m;
[39m52║     [35mrelationship [32mthis[36m.[39mid [35m== [39mAnswer2[36m.[39mquestion2Id
[39m  ║ [31m                                    [38;5;8m-----------
[39m53║ [36m}
[m
[36mLocation:  [mInvalidModifierErrorTest.klass:48:5[m
[36mFile:      [mInvalidModifierErrorTest.klass[m
[36mLine:      [m48[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
