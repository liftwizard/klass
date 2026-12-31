```ansi
════════════════════════════════════════ [35mERR_OPR_IN[m ════════════════════════════════════════
[31mError: Operator 'in' compares values of the same type, but property 'NamedClass.name' has type String and literal '(1, 2)' has type Integer.[m

At (CriteriaTypeMismatchErrorTest.klass:308:32)

[39m  1║ [35mpackage [39mdummy
[39m291║ [35mclass [39mNamedClass
[39m292║ [36m{
[39m294║     [39mname[36m: [35mString[36m;
[39m   ║ [31m    [38;5;8m----  [31m^^^^^^
[39m295║ [36m}
[39m302║ [35mservice [39mNamedClassResource [35mon [39mNamedClass
[39m303║ [36m{
[39m304║     [36m/[39mnamedClass
[39m305║         [32mGET
[39m306║         [36m{
[39m308║             [35mcriteria    [36m: [32mthis[36m.[39mname [35min [36m([34m1[36m, [34m2[36m)[36m;
[39m   ║ [31m                               [38;5;8m----     [31m^  ^
[39m310║         [36m}
[39m311║ [36m}
[m
[36mLocation:  [mCriteriaTypeMismatchErrorTest.klass:308:32[m
[36mFile:      [mCriteriaTypeMismatchErrorTest.klass[m
[36mLine:      [m308[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
