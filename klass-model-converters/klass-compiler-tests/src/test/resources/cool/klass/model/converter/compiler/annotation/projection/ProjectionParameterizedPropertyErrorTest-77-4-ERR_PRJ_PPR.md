```ansi
════════════════════════════════════════ [35mERR_PRJ_PPR[m ════════════════════════════════════════
[31mError: Projection 'CustomerSurveyProjection' includes parameterized properties [Survey.surveyAnswers]. Projections with parameterized properties are not supported yet.[m

At (ProjectionParameterizedPropertyErrorTest.klass:77:5)

[39m 1║ [35mpackage [39mdummy
[39m56║ [35mclass [39mSurvey
[39m  ║ [31m      [38;5;8m------
[39m57║     [35mabstract
[39m58║ [36m{
[39m61║     [39msurveyAnswers[36m([36m)[36m: [39mAnswer[36m[[34m0[36m..[34m*[36m]
[39m62║     [36m{
[39m63║         [32mthis[36m.[39mid [35m== [39mAnswer[36m.[39mquestionId
[39m64║     [36m}
[39m65║ [36m}
[39m67║ [35mclass [39mCustomerSurvey
[39m  ║ [31m      [38;5;8m--------------
[39m68║     [35mextends [39mSurvey
[39m  ║ [31m            [38;5;8m------
[39m69║ [36m{
[39m72║ [36m}
[39m74║ [35mprojection [39mCustomerSurveyProjection [35mon [39mCustomerSurvey
[39m  ║ [31m                                       [38;5;8m--------------
[39m75║ [36m{
[39m77║     [39msurveyAnswers[36m: [39mAnswerProjection[36m,
[39m  ║ [31m    ^^^^^^^^^^^^^
[39m78║ [36m}
[m
[36mLocation:  [mProjectionParameterizedPropertyErrorTest.klass:77:5[m
[36mFile:      [mProjectionParameterizedPropertyErrorTest.klass[m
[36mLine:      [m77[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
