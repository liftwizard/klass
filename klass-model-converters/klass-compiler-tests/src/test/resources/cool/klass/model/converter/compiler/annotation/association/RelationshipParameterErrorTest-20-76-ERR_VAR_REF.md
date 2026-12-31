```ansi
════════════════════════════════════════ [35mERR_VAR_REF[m ════════════════════════════════════════
[31mError: Cannot find parameter 'chosen'.[m

At (RelationshipParameterErrorTest.klass:20:77)

[39m 1║ [35mpackage [39mdummy
[39m15║ [35massociation [39mSurveyHasChosenAnswers
[39m16║ [36m{
[39m17║     [39mchosenAnswerSurvey[36m: [39mSurvey[36m[[34m0[36m..[34m1[36m][36m;
[39m18║     [39mchosenAnswers[36m: [39mSurveyAnswer[36m[[34m0[36m..[34m*[36m][36m;
[39m20║     [35mrelationship [32mthis[36m.[39mid [35m== [39mSurveyAnswer[36m.[39msurveyId [35m&& [39mSurveyAnswer[36m.[39mchoice [35m== [39mchosen
[39m  ║ [31m                                                                            ^^^^^^
[39m21║ [36m}
[m
[36mLocation:  [mRelationshipParameterErrorTest.klass:20:77[m
[36mFile:      [mRelationshipParameterErrorTest.klass[m
[36mLine:      [m20[m
[36mCharacter: [m77
═════════════════════════════════════════════════════════════════════════════════════════════
```
