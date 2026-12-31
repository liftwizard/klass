```ansi
════════════════════════════════════════ [35mERR_USR_LIT[m ════════════════════════════════════════
[31mError: 'user' literal requires one 'user' class in the domain model.[m

At (UserLiteralWithoutUserTest.klass:19:47)

[39m 1║ [35mpackage [39mcom[36m.[39mstackoverflow
[39m12║ [35mservice [39mQuestionResource [35mon [39mQuestion
[39m13║ [36m{
[39m14║     [36m/[39mquestion[36m/[36m{[39mid[36m: [35mLong[36m[[34m1[36m..[34m1[36m][36m}
[39m15║         [32mDELETE
[39m16║         [36m{
[39m19║             [35mauthorize   [36m: [32mthis[36m.[39mcreatedById [35m== [32muser[36m;
[39m  ║ [31m                                              ^^^^
[39m20║         [36m}
[39m21║ [36m}
[m
[36mLocation:  [mUserLiteralWithoutUserTest.klass:19:47[m
[36mFile:      [mUserLiteralWithoutUserTest.klass[m
[36mLine:      [m19[m
[36mCharacter: [m47
═════════════════════════════════════════════════════════════════════════════════════════════
```
