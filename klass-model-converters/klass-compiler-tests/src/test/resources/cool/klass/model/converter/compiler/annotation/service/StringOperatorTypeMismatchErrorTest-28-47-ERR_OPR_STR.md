```ansi
════════════════════════════════════════ [35mERR_OPR_STR[m ════════════════════════════════════════
[31mError: Operator 'startsWith' compares strings, but literal '1' has type Integer.[m

At (StringOperatorTypeMismatchErrorTest.klass:28:48)

[39m 1║ [35mpackage [39mdummy
[39m15║ [35mservice [39mRankedClassResource [35mon [39mRankedClass
[39m16║ [36m{
[39m24║     [36m/[39mrankedClass[36m/[39mnamed
[39m25║         [32mGET
[39m26║         [36m{
[39m28║             [35mcriteria    [36m: [32mthis[36m.[39mname [35mstartsWith [34m1[36m;
[39m  ║ [31m                                               ^
[39m30║         [36m}
[39m45║ [36m}
[m
[36mLocation:  [mStringOperatorTypeMismatchErrorTest.klass:28:48[m
[36mFile:      [mStringOperatorTypeMismatchErrorTest.klass[m
[36mLine:      [m28[m
[36mCharacter: [m48
═════════════════════════════════════════════════════════════════════════════════════════════
```
