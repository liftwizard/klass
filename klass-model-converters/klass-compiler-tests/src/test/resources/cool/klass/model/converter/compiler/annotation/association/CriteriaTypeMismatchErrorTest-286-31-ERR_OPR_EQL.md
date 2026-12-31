```ansi
════════════════════════════════════════ [35mERR_OPR_EQL[m ════════════════════════════════════════
[31mError: Operator '==' compares values of the same type, but property 'Post.id' has type Long and parameter 'postId' has type String.[m

At (CriteriaTypeMismatchErrorTest.klass:286:32)

[39m  1║ [35mpackage [39mdummy
[39m246║ [35mclass [39mPost
[39m247║ [36m{
[39m248║     [39mid[36m: [35mLong [32mkey[36m;
[39m   ║ [31m    [38;5;8m--  [31m^^^^
[39m249║ [36m}
[39m280║ [35mservice [39mPostResource [35mon [39mPost
[39m281║ [36m{
[39m282║     [36m/[39mpost[36m/[36m{[39mpostId[36m: [35mString[36m[[34m1[36m..[34m1[36m][36m}
[39m   ║ [31m           [38;5;8m------  [31m^^^^^^
[39m283║         [32mGET
[39m284║         [36m{
[39m286║             [35mcriteria    [36m: [32mthis[36m.[39mid [35m== [39mpostId[36m;
[39m   ║ [31m                               [38;5;8m--    ------
[39m288║         [36m}
[39m289║ [36m}
[m
[36mLocation:  [mCriteriaTypeMismatchErrorTest.klass:286:32[m
[36mFile:      [mCriteriaTypeMismatchErrorTest.klass[m
[36mLine:      [m286[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
