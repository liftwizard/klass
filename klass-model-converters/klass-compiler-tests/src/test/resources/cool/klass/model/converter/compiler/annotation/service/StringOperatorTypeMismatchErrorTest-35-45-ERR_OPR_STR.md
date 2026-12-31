```ansi
════════════════════════════════════════ [35mERR_OPR_STR[m ════════════════════════════════════════
[31mError: Operator 'endsWith' compares strings, but parameter 'minimumRank' has type Integer.[m

At (StringOperatorTypeMismatchErrorTest.klass:35:46)

[39m 1║ [35mpackage [39mdummy
[39m15║ [35mservice [39mRankedClassResource [35mon [39mRankedClass
[39m16║ [36m{
[39m31║     [36m/[39mrankedClass[36m/[39mranked[36m/[36m{[39mminimumRank[36m: [35mInteger[36m[[34m1[36m..[34m1[36m][36m}
[39m  ║ [31m                         [38;5;8m-----------  [31m^^^^^^^
[39m32║         [32mGET
[39m33║         [36m{
[39m35║             [35mcriteria    [36m: [32mthis[36m.[39mname [35mendsWith [39mminimumRank[36m;
[39m  ║ [31m                                             [38;5;8m-----------
[39m37║         [36m}
[39m45║ [36m}
[m
[36mLocation:  [mStringOperatorTypeMismatchErrorTest.klass:35:46[m
[36mFile:      [mStringOperatorTypeMismatchErrorTest.klass[m
[36mLine:      [m35[m
[36mCharacter: [m46
═════════════════════════════════════════════════════════════════════════════════════════════
```
