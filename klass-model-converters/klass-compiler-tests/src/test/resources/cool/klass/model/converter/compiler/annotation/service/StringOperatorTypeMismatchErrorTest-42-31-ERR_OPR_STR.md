```ansi
════════════════════════════════════════ [35mERR_OPR_STR[m ════════════════════════════════════════
[31mError: Operator 'contains' compares strings, but property 'RankedClass.rank' has type Integer and literal '1' has type Integer.[m

At (StringOperatorTypeMismatchErrorTest.klass:42:32)

[39m 1║ [35mpackage [39mdummy
[39m 3║ [35mclass [39mRankedClass
[39m 4║ [36m{
[39m 6║     [39mrank[36m: [35mInteger[36m;
[39m  ║ [31m    [38;5;8m----  [31m^^^^^^^
[39m 8║ [36m}
[39m15║ [35mservice [39mRankedClassResource [35mon [39mRankedClass
[39m16║ [36m{
[39m38║     [36m/[39mrankedClass[36m/[39mboth
[39m39║         [32mGET
[39m40║         [36m{
[39m42║             [35mcriteria    [36m: [32mthis[36m.[39mrank [35mcontains [34m1[36m;
[39m  ║ [31m                               [38;5;8m----          [31m^
[39m44║         [36m}
[39m45║ [36m}
[m
[36mLocation:  [mStringOperatorTypeMismatchErrorTest.klass:42:32[m
[36mFile:      [mStringOperatorTypeMismatchErrorTest.klass[m
[36mLine:      [m42[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
