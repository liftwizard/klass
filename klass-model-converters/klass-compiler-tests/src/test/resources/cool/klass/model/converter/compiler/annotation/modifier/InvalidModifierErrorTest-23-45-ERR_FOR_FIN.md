```ansi
════════════════════════════════════════ [35mERR_FOR_FIN[m ════════════════════════════════════════
[31mError: Association end 'Answer1.question' is final but foreign key 'Answer1.question1Id' is not final. The two properties must match.[m

At (InvalidModifierErrorTest.klass:23:46)

[39m 1║ [35mpackage [39mtest
[39m11║ [35mclass [39mAnswer1
[39m  ║ [31m      [38;5;8m-------
[39m12║     [32msystemTemporal
[39m13║     [32mversioned
[39m14║ [36m{
[39m16║     [39mquestion1Id[36m: [35mLong [32mprivate[36m;
[39m  ║ [31m    ^^^^^^^^^^^
[39m19║ [36m}
[39m21║ [35massociation [39mQuestionHasAnswer1
[39m  ║ [31m            [32m^^^^^^^^^^^^^^^^^^
[39m22║ [36m{
[39m23║     [39mquestion               [36m: [39mQuestion1[36m[[34m1[36m..[34m1[36m] [32mfinal[36m;
[39m  ║ [31m                                             ^^^^^
[39m24║     [39manswers                [36m: [39mAnswer1[36m[[34m0[36m..[34m*[36m]
[39m  ║ [31m                             [38;5;8m-------
[39m25║         [35morderBy[36m: [32mthis[36m.[39mid [35mascending[36m;
[39m +║     [35mrelationship [32mthis[36m.[39mid [35m== [39mAnswer1[36m.[39mquestion1Id
[39m  ║ [31m                                    [38;5;8m+++++++++++
[39m26║ [36m}
[m
[36mLocation:  [mInvalidModifierErrorTest.klass:23:46[m
[36mFile:      [mInvalidModifierErrorTest.klass[m
[36mLine:      [m23[m
[36mCharacter: [m46
═════════════════════════════════════════════════════════════════════════════════════════════
```
