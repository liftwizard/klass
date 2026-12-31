```ansi
════════════════════════════════════════ [35mERR_SRV_ARG[m ════════════════════════════════════════
[31mError: Service passes arguments to projection 'QuestionProjection'. Projections with parameters are not supported yet.[m

At (ServiceProjectionArgumentErrorTest.klass:29:43)

[39m 1║ [35mpackage [39mdummy
[39m14║ [35mservice [39mQuestionResource [35mon [39mQuestion
[39m15║ [36m{
[39m24║     [36m/[39mquestion[36m/[36m{[39mid[36m: [35mLong[36m[[34m1[36m..[34m1[36m][36m}[36m/[36m{[39msubstring[36m: [35mString[36m[[34m1[36m..[34m1[36m][36m}
[39m25║         [32mGET
[39m26║         [36m{
[39m29║             [35mprojection[36m: [39mQuestionProjection[36m([39msubstring[36m, [34m100[36m)[36m;
[39m  ║ [31m                                          ^^^^^^^^^^^^^^^^
[39m30║         [36m}
[39m31║ [36m}
[m
[36mLocation:  [mServiceProjectionArgumentErrorTest.klass:29:43[m
[36mFile:      [mServiceProjectionArgumentErrorTest.klass[m
[36mLine:      [m29[m
[36mCharacter: [m43
═════════════════════════════════════════════════════════════════════════════════════════════
```
