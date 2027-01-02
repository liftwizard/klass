```ansi
════════════════════════════════════════ [35mERR_PRJ_PPR[m ════════════════════════════════════════
[31mError: Projection 'QuestionProjection' includes parameterized properties [Question.answersByAuthor]. Projections with parameterized properties are not supported yet.[m

At (ProjectionParameterizedPropertyErrorTest.klass:37:5)

[39m 1║ [35mpackage [39mdummy
[39m17║ [35mclass [39mQuestion
[39m  ║ [31m      [38;5;8m--------
[39m18║ [36m{
[39m22║     [39manswersByAuthor[36m([39mauthorId[36m: [35mLong[36m[[34m1[36m..[34m1[36m][36m)[36m: [39mAnswer[36m[[34m0[36m..[34m*[36m]
[39m  ║ [31m    [38;5;8m---------------
[39m23║     [36m{
[39m24║         [32mthis[36m.[39mid [35m== [39mAnswer[36m.[39mquestionId [35m&& [39mAnswer[36m.[39mauthorId [35m== [39mauthorId
[39m25║     [36m}
[39m26║ [36m}
[39m34║ [35mprojection [39mQuestionProjection [35mon [39mQuestion
[39m  ║ [31m                                 [38;5;8m--------
[39m35║ [36m{
[39m37║     [39manswersByAuthor[36m([34m100[36m)[36m:
[39m  ║ [31m    ^^^^^^^^^^^^^^^
[39m38║     [36m{
[39m44║     [36m}[36m,
[39m49║ [36m}
[m
[36mLocation:  [mProjectionParameterizedPropertyErrorTest.klass:37:5[m
[36mFile:      [mProjectionParameterizedPropertyErrorTest.klass[m
[36mLine:      [m37[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
