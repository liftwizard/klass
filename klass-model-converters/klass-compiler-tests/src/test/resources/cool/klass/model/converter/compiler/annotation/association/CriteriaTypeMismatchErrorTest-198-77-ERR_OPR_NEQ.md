```ansi
════════════════════════════════════════ [35mERR_OPR_NEQ[m ════════════════════════════════════════
[31mError: Operator '>' compares values of the same type, but property 'InequalityMismatch.name' has type String and literal '5' has type Integer.[m

At (CriteriaTypeMismatchErrorTest.klass:198:78)

[39m  1║ [35mpackage [39mdummy
[39m187║ [35mclass [39mInequalityMismatch
[39m   ║ [31m      [38;5;8m------------------
[39m188║ [36m{
[39m190║     [39mname[36m: [35mString[36m;
[39m   ║ [31m    [38;5;8m----  [31m^^^^^^
[39m191║ [36m}
[39m193║ [35massociation [39mInequalityMismatchOwnerHasInequalityMismatches
[39m194║ [36m{
[39m195║     [39mowner[36m: [39mInequalityMismatchOwner[36m[[34m0[36m..[34m1[36m][36m;
[39m196║     [39minequalityMismatches[36m: [39mInequalityMismatch[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                          [38;5;8m------------------
[39m198║     [35mrelationship [32mthis[36m.[39mid [35m== [39mInequalityMismatch[36m.[39mownerId [35m&& [39mInequalityMismatch[36m.[39mname [35m> [34m5
[39m   ║ [31m                                                                             [38;5;8m----   [31m^
[39m199║ [36m}
[m
[36mLocation:  [mCriteriaTypeMismatchErrorTest.klass:198:78[m
[36mFile:      [mCriteriaTypeMismatchErrorTest.klass[m
[36mLine:      [m198[m
[36mCharacter: [m78
═════════════════════════════════════════════════════════════════════════════════════════════
```
